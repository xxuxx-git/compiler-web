"""调用 Java 编译器核心的服务层：任务目录、并发信号量、超时强杀、结果聚合、产物白名单、TTL 清理。

不写任何编译逻辑；所有词法/语法/语义/IR 工作都在 Java 子进程（antlr.CompileCli）内完成。
"""
from __future__ import annotations

import asyncio
import hashlib
import json
import logging
import os
import re
import secrets
import shutil
import signal
import sys
import time
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Optional

from app.core.config import Settings
from app.models.schemas import (
    ArtifactInfo,
    CompilationResult,
    CompileRequest,
    Diagnostic,
    FunctionArtifact,
    Semantics,
    TokenInfo,
)

log = logging.getLogger("compiler.runner")

TASK_ID_RE = re.compile(r"^\d{8}-[0-9a-f]{12}$")
_FN_NAME = r"[A-Za-z_][A-Za-z0-9_]{0,127}"
_CFG_RE = re.compile(rf"^cfg/{_FN_NAME}\.dot$")

# 产物白名单：名称 -> kind。cfg/<fn>.dot 单独用正则判断。
FIXED_ARTIFACTS: dict[str, str] = {
    "result.json": "result",
    "out.ll": "ir",
    "out.s": "asm",
    "out.o": "object",
    "callgraph.dot": "callgraph",
    "tokens.json": "tokens",
    "tree.txt": "tree",
}

TARGET_TRIPLES = {"riscv64": "riscv64-unknown-elf", "riscv32": "riscv32-unknown-elf"}

MAX_STDERR_BYTES = 8192


class AppError(Exception):
    """带 HTTP 状态与错误码的业务异常，由 main.py 统一转成 {success:false,error:{...}}。"""

    def __init__(self, status: int, code: str, message: str, detail: Optional[str] = None):
        super().__init__(message)
        self.status = status
        self.code = code
        self.message = message
        self.detail = detail


def artifact_kind(name: str) -> Optional[str]:
    if name in FIXED_ARTIFACTS:
        return FIXED_ARTIFACTS[name]
    if _CFG_RE.fullmatch(name):
        return "cfg"
    return None


def new_task_id() -> str:
    return f"{datetime.now(timezone.utc):%Y%m%d}-{secrets.token_hex(6)}"


@dataclass
class CoreRun:
    exit_code: Optional[int]
    timed_out: bool
    stderr: str


class JavaRunner:
    def __init__(self, settings: Settings):
        self.settings = settings
        self._sem = asyncio.Semaphore(settings.max_concurrency)
        self._waiting = 0
        self._max_waiting = max(4, settings.max_concurrency * 4)
        settings.work_dir.mkdir(parents=True, exist_ok=True)

    # ------------------------------------------------------------------ 对外接口

    async def compile(self, req: CompileRequest, request_id: str = "-") -> CompilationResult:
        raw = req.source.encode("utf-8")
        if len(raw) > self.settings.max_source_bytes:
            raise AppError(413, "SOURCE_TOO_LARGE",
                           f"源码 {len(raw)} 字节，超过上限 {self.settings.max_source_bytes} 字节")

        if self._waiting >= self._max_waiting:
            raise AppError(429, "BUSY", "编译队列已满，请稍后重试")

        task_id = new_task_id()
        work = self.settings.work_dir / task_id
        out = work / "out"
        out.mkdir(parents=True, exist_ok=True)
        (work / "source.txt").write_bytes(raw)

        self._waiting += 1
        try:
            await self._sem.acquire()
        finally:
            self._waiting -= 1  # 无论拿到信号量还是排队时被取消，都要归还计数
        try:
            started = time.perf_counter()
            run = await self._run_core(work, out, req)
            ms = int((time.perf_counter() - started) * 1000)
        finally:
            self._sem.release()

        result = self._build_result(task_id, req, out, run, ms)
        (work / "meta.json").write_text(result.model_dump_json(), encoding="utf-8")

        log.info(
            "compile request_id=%s id=%s src_len=%d src_sha=%s exit=%s timeout=%s success=%s phase=%s ms=%d",
            request_id, task_id, len(raw), hashlib.sha256(raw).hexdigest()[:10],
            run.exit_code, run.timed_out, result.success, result.phase, ms,
        )
        await asyncio.to_thread(self.cleanup)
        return result

    def load_result(self, task_id: str) -> CompilationResult:
        work = self._task_dir(task_id)
        meta = work / "meta.json"
        if not meta.is_file():
            raise AppError(404, "NOT_FOUND", "编译记录不存在或已过期")
        try:
            return CompilationResult.model_validate_json(meta.read_text(encoding="utf-8"))
        except ValueError:
            raise AppError(404, "NOT_FOUND", "编译记录不存在或已损坏")

    def artifact_path(self, task_id: str, name: str) -> Path:
        work = self._task_dir(task_id)
        if artifact_kind(name) is None:
            raise AppError(404, "ARTIFACT_NOT_FOUND", "产物不存在")
        out_root = (work / "out").resolve()
        path = (out_root / name).resolve()
        if out_root not in path.parents or not path.is_file():
            raise AppError(404, "ARTIFACT_NOT_FOUND", "产物不存在")
        return path

    def core_ready(self) -> bool:
        """核心 classpath 里至少能找到 CompileCli.class（不启动 JVM，健康检查要快）。"""
        sep = os.pathsep
        for entry in self.settings.compiler_cp.split(sep):
            entry = entry.strip()
            if not entry or entry.endswith("*"):
                continue
            p = Path(entry)
            if p.is_dir() and (p / "antlr" / "CompileCli.class").is_file():
                return True
            if p.is_file() and p.suffix == ".jar":
                return True
        return False

    def cleanup(self) -> None:
        """按 TTL 与数量上限清理任务目录。"""
        root = self.settings.work_dir
        if not root.is_dir():
            return
        dirs = [d for d in root.iterdir() if d.is_dir() and TASK_ID_RE.fullmatch(d.name)]
        now = time.time()
        ttl = self.settings.artifact_ttl_hours * 3600
        alive: list[tuple[float, Path]] = []
        for d in dirs:
            try:
                mtime = d.stat().st_mtime
            except OSError:
                continue
            if now - mtime > ttl:
                shutil.rmtree(d, ignore_errors=True)
            else:
                alive.append((mtime, d))
        alive.sort()
        for _, d in alive[: max(0, len(alive) - self.settings.max_tasks)]:
            shutil.rmtree(d, ignore_errors=True)

    # ------------------------------------------------------------------ 内部

    def _task_dir(self, task_id: str) -> Path:
        if not TASK_ID_RE.fullmatch(task_id):
            raise AppError(404, "NOT_FOUND", "编译记录不存在或已过期")
        work = (self.settings.work_dir / task_id).resolve()
        if not work.is_dir() or self.settings.work_dir.resolve() not in work.parents:
            raise AppError(404, "NOT_FOUND", "编译记录不存在或已过期")
        return work

    def _command(self, work: Path, out: Path, req: CompileRequest) -> list[str]:
        s = self.settings
        return [
            s.java_bin,
            "-Dfile.encoding=UTF-8",
            "-Dstdout.encoding=UTF-8",
            "-Dstderr.encoding=UTF-8",
            f"-Xmx{os.environ.get('JAVA_XMX', '512m')}",
            "-XX:+UseSerialGC",
            "-XX:TieredStopAtLevel=1",
            "-cp", s.compiler_cp,
            "antlr.CompileCli",
            "--input", str(work / "source.txt"),
            "--out-dir", str(out),
            "--triple", TARGET_TRIPLES[req.options.target],
            "--features", "+m",
        ]

    async def _run_core(self, work: Path, out: Path, req: CompileRequest) -> CoreRun:
        cmd = self._command(work, out, req)
        kwargs: dict = {}
        if sys.platform != "win32":
            kwargs["start_new_session"] = True  # 便于按进程组整体强杀
        try:
            proc = await asyncio.create_subprocess_exec(  # 参数数组，绝不使用 shell
                *cmd,
                stdin=asyncio.subprocess.DEVNULL,
                stdout=asyncio.subprocess.PIPE,
                stderr=asyncio.subprocess.PIPE,
                cwd=str(work),
                **kwargs,
            )
        except (FileNotFoundError, PermissionError, OSError) as e:
            return CoreRun(None, False, f"无法启动 Java（{self.settings.java_bin}）：{e}")

        try:
            _, err = await asyncio.wait_for(proc.communicate(), timeout=self.settings.compile_timeout_sec)
            return CoreRun(proc.returncode, False, err.decode("utf-8", "replace")[:MAX_STDERR_BYTES])
        except asyncio.TimeoutError:
            await self._kill_tree(proc)
            return CoreRun(None, True, "")
        except asyncio.CancelledError:
            await self._kill_tree(proc)
            raise

    @staticmethod
    async def _kill_tree(proc: asyncio.subprocess.Process) -> None:
        if proc.returncode is not None:
            return
        try:
            if sys.platform == "win32":
                killer = await asyncio.create_subprocess_exec(
                    "taskkill", "/PID", str(proc.pid), "/T", "/F",
                    stdout=asyncio.subprocess.DEVNULL, stderr=asyncio.subprocess.DEVNULL,
                )
                await killer.wait()
            else:
                os.killpg(os.getpgid(proc.pid), signal.SIGKILL)
        except (ProcessLookupError, PermissionError, OSError):
            pass
        try:
            proc.kill()
        except ProcessLookupError:
            pass
        try:
            await asyncio.wait_for(proc.wait(), timeout=5)
        except asyncio.TimeoutError:
            log.error("Java 子进程强杀后仍未退出 pid=%s", proc.pid)

    # ------------------------------------------------------------------ 结果聚合

    def _build_result(self, task_id: str, req: CompileRequest, out: Path, run: CoreRun, ms: int) -> CompilationResult:
        base = dict(id=task_id, durationMs=ms, sourceName=req.sourceName)

        if run.timed_out:
            return self._failure(base, "CORE_TIMEOUT",
                                 f"编译超过 {self.settings.compile_timeout_sec} 秒，已被终止")

        data = self._read_result_json(out)
        if data is None:
            detail = run.stderr.strip().splitlines()[-1] if run.stderr.strip() else ""
            if run.exit_code is None:
                return self._failure(base, "CORE_FAILED", detail or "无法启动编译器核心")
            log.error("核心未产出有效 result.json id=%s exit=%s stderr=%s", task_id, run.exit_code, run.stderr[-500:])
            return self._failure(base, "CORE_FAILED",
                                 f"编译器核心异常退出（退出码 {run.exit_code}），未生成有效结果")

        try:
            result = self._from_core_json(base, data, req, out)
        except (ValueError, TypeError, KeyError) as e:
            log.error("result.json 结构非法 id=%s err=%s", task_id, e)
            return self._failure(base, "CORE_FAILED", "编译器核心返回了无法解析的结果")

        # 退出码与 result.success 不一致，以退出码为准（防止核心崩溃留下旧文件）
        if run.exit_code not in (0, 2, 3):
            return self._failure(base, "CORE_FAILED", f"编译器核心异常退出（退出码 {run.exit_code}）")
        return result

    @staticmethod
    def _read_result_json(out: Path) -> Optional[dict]:
        p = out / "result.json"
        if not p.is_file():
            return None
        try:
            data = json.loads(p.read_text(encoding="utf-8"))
        except (ValueError, OSError):
            return None
        return data if isinstance(data, dict) else None

    def _from_core_json(self, base: dict, data: dict, req: CompileRequest, out: Path) -> CompilationResult:
        success = bool(data.get("success"))
        tokens = [TokenInfo(**t) for t in data.get("tokens", [])] if req.options.includeTokens else []
        sem = data.get("semantics")
        return CompilationResult(
            **base,
            success=success,
            phase=str(data.get("phase") or ("done" if success else "failed")),
            diagnostics=[Diagnostic(**d) for d in data.get("diagnostics", [])],
            tokens=tokens,
            parseTree=data.get("parseTree") if req.options.includeTree else None,
            parseTreeIndented=data.get("parseTreeIndented") if req.options.includeTree else None,
            semantics=Semantics(**sem) if isinstance(sem, dict) else None,
            ir=data.get("ir"),
            assembly=data.get("assembly"),
            callGraphDot=data.get("callGraphDot"),
            functions=[FunctionArtifact(**f) for f in data.get("functions", [])],
            artifacts=self._list_artifacts(out),
        )

    @staticmethod
    def _failure(base: dict, code: str, message: str) -> CompilationResult:
        return CompilationResult(
            **base,
            success=False,
            phase="system",
            diagnostics=[Diagnostic(severity="error", phase="system", code=code, message=message)],
        )

    @staticmethod
    def _list_artifacts(out: Path) -> list[ArtifactInfo]:
        items: list[ArtifactInfo] = []
        names = list(FIXED_ARTIFACTS)
        cfg = out / "cfg"
        if cfg.is_dir():
            names += sorted(f"cfg/{p.name}" for p in cfg.iterdir() if p.is_file())
        for name in names:
            kind = artifact_kind(name)
            p = out / name
            if kind and p.is_file():
                items.append(ArtifactInfo(name=name, kind=kind, size=p.stat().st_size))
        return items
