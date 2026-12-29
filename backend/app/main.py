"""FastAPI 应用入口：路由、统一错误响应、请求 ID、开发期 CORS、生产期静态托管。"""
from __future__ import annotations

import logging
import secrets
import time
from contextlib import asynccontextmanager
from pathlib import Path

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse, JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.api.v1.routes import router
from app.core.config import Settings, get_settings
from app.services.java_runner import AppError, JavaRunner

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")
log = logging.getLogger("compiler.app")


def _err(status: int, code: str, message: str, detail: str | None = None) -> JSONResponse:
    body: dict = {"code": code, "message": message}
    if detail:
        body["detail"] = detail
    return JSONResponse({"success": False, "error": body}, status_code=status)


def create_app(settings: Settings | None = None) -> FastAPI:
    settings = settings or get_settings()

    @asynccontextmanager
    async def lifespan(app: FastAPI):
        app.state.runner.cleanup()
        log.info("启动完成 data_dir=%s core_ready=%s", settings.data_dir, app.state.runner.core_ready())
        yield

    app = FastAPI(title="CymbolSimple 在线编译器", version="1.0.0", lifespan=lifespan,
                  docs_url="/api/docs", openapi_url="/api/openapi.json", redoc_url=None)
    app.state.settings = settings
    app.state.runner = JavaRunner(settings)

    # 生产环境同源，不开 CORS；开发期仅放行本地前端源
    if settings.dev_cors_origins and not settings.frontend_dist.is_dir():
        app.add_middleware(CORSMiddleware, allow_origins=list(settings.dev_cors_origins),
                           allow_methods=["GET", "POST"], allow_headers=["Content-Type"])

    @app.middleware("http")
    async def request_context(request: Request, call_next):
        request.state.request_id = secrets.token_hex(4)
        t0 = time.perf_counter()
        response = await call_next(request)
        response.headers["X-Request-ID"] = request.state.request_id
        if request.url.path.startswith("/api/"):
            log.info("request_id=%s %s %s -> %d %dms", request.state.request_id, request.method,
                     request.url.path, response.status_code, (time.perf_counter() - t0) * 1000)
        return response

    @app.exception_handler(AppError)
    async def _app_error(_: Request, exc: AppError):
        return _err(exc.status, exc.code, exc.message, exc.detail)

    @app.exception_handler(RequestValidationError)
    async def _validation(_: Request, exc: RequestValidationError):
        errs = exc.errors()
        # 源码过长在模型层不校验，统一由服务层给 413；这里只汇总字段错误
        detail = "; ".join(f"{'.'.join(str(p) for p in e['loc'][1:])}: {e['msg']}" for e in errs[:5])
        return _err(422, "INVALID_INPUT", "请求参数不合法", detail)

    @app.exception_handler(StarletteHTTPException)
    async def _http(_: Request, exc: StarletteHTTPException):
        code = "NOT_FOUND" if exc.status_code == 404 else "INVALID_INPUT" if exc.status_code < 500 else "INTERNAL_ERROR"
        return _err(exc.status_code, code, "资源不存在" if exc.status_code == 404 else "请求不被接受")

    @app.exception_handler(Exception)
    async def _unhandled(request: Request, exc: Exception):
        log.exception("未处理异常 request_id=%s", getattr(request.state, "request_id", "-"))
        return _err(500, "INTERNAL_ERROR", "服务器内部错误")  # 不向前端泄漏堆栈

    app.include_router(router)
    _mount_frontend(app, settings.frontend_dist)
    return app


def _mount_frontend(app: FastAPI, dist: Path) -> None:
    index = dist / "index.html"
    if not index.is_file():
        return

    @app.get("/{path:path}", include_in_schema=False)
    async def spa(path: str):
        if path.startswith("api/"):
            return _err(404, "NOT_FOUND", "资源不存在")
        target = (dist / path).resolve()
        if path and dist in target.parents and target.is_file():
            return FileResponse(target)
        return FileResponse(index)  # SPA 回退


app = create_app()
