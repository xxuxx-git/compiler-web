"""API v1 路由：编译、查询、产物下载、示例、元信息、健康检查。"""
from __future__ import annotations

import io
import logging
import zipfile
from pathlib import Path

from fastapi import APIRouter, Request
from fastapi.responses import FileResponse, Response

from app.models.schemas import CompilationResult, CompileRequest, ExampleItem, MetaInfo
from app.services.examples import load_examples
from app.services.java_runner import JavaRunner, artifact_kind

log = logging.getLogger("compiler.api")

router = APIRouter(prefix="/api/v1")

BACKEND_VERSION = "1.0.0"

MEDIA_TYPES = {
    "result": "application/json",
    "tokens": "application/json",
    "ir": "text/plain; charset=utf-8",
    "asm": "text/plain; charset=utf-8",
    "tree": "text/plain; charset=utf-8",
    "callgraph": "text/vnd.graphviz; charset=utf-8",
    "cfg": "text/vnd.graphviz; charset=utf-8",
    "object": "application/octet-stream",
}


def _runner(request: Request) -> JavaRunner:
    return request.app.state.runner


@router.get("/health")
async def health(request: Request) -> dict[str, str]:
    ready = _runner(request).core_ready()
    return {"status": "ok" if ready else "degraded", "core": "ready" if ready else "missing"}


@router.get("/meta", response_model=MetaInfo)
async def meta(request: Request) -> MetaInfo:
    s = request.app.state.settings
    return MetaInfo(
        backendVersion=BACKEND_VERSION,
        core="Java + ANTLR 4.13.2 + LLVM 13",
        maxSourceBytes=s.max_source_bytes,
        compileTimeoutSec=s.compile_timeout_sec,
        maxConcurrency=s.max_concurrency,
    )


@router.get("/examples", response_model=list[ExampleItem])
async def examples() -> list[ExampleItem]:
    return load_examples()


@router.post("/compilations", response_model=CompilationResult)
async def create_compilation(body: CompileRequest, request: Request) -> CompilationResult:
    return await _runner(request).compile(body, request.state.request_id)


@router.get("/compilations/{task_id}", response_model=CompilationResult)
async def get_compilation(task_id: str, request: Request) -> CompilationResult:
    return _runner(request).load_result(task_id)


@router.get("/compilations/{task_id}/artifacts.zip")
async def download_all(task_id: str, request: Request) -> Response:
    runner = _runner(request)
    result = runner.load_result(task_id)
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED) as zf:
        for a in result.artifacts:
            zf.write(runner.artifact_path(task_id, a.name), a.name)
    return Response(
        buf.getvalue(),
        media_type="application/zip",
        headers={"Content-Disposition": f'attachment; filename="{task_id}.zip"'},
    )


@router.get("/compilations/{task_id}/artifacts/{name:path}")
async def download_artifact(task_id: str, name: str, request: Request) -> FileResponse:
    path: Path = _runner(request).artifact_path(task_id, name)
    kind = artifact_kind(name) or "object"
    return FileResponse(
        path,
        media_type=MEDIA_TYPES.get(kind, "application/octet-stream"),
        filename=name.replace("/", "_"),
    )
