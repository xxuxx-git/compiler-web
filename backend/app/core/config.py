"""运行配置：全部来自环境变量，带默认值。"""
from __future__ import annotations

import os
from dataclasses import dataclass, field
from pathlib import Path

# backend/app/core/config.py -> 项目根目录 compiler-web/
ROOT = Path(__file__).resolve().parents[3]


def _int(name: str, default: int) -> int:
    try:
        return int(os.environ.get(name, default))
    except ValueError:
        return default


def _default_classpath() -> str:
    """本地开发默认值：编译产物 + 依赖 jar。生产镜像通过 COMPILER_CP 固定。"""
    sep = os.pathsep
    parts = [str(ROOT / "compiler-core" / "build" / "classes")]
    lib = ROOT / "compiler-core" / "lib"
    if lib.is_dir():
        parts.append(str(lib / "*"))
    return sep.join(parts)


@dataclass(frozen=True)
class Settings:
    data_dir: Path = field(default_factory=lambda: Path(os.environ.get("DATA_DIR", ROOT / "data")).resolve())
    compile_timeout_sec: int = field(default_factory=lambda: _int("COMPILE_TIMEOUT_SEC", 20))
    max_source_bytes: int = field(default_factory=lambda: _int("MAX_SOURCE_BYTES", 65536))
    max_concurrency: int = field(default_factory=lambda: _int("MAX_CONCURRENCY", 2))
    artifact_ttl_hours: int = field(default_factory=lambda: _int("ARTIFACT_TTL_HOURS", 24))
    max_tasks: int = field(default_factory=lambda: _int("MAX_TASKS", 200))
    compiler_cp: str = field(default_factory=lambda: os.environ.get("COMPILER_CP") or _default_classpath())
    java_bin: str = field(default_factory=lambda: os.environ.get("JAVA_BIN", "java"))
    frontend_dist: Path = field(
        default_factory=lambda: Path(os.environ.get("FRONTEND_DIST", ROOT / "frontend" / "dist")).resolve()
    )
    dev_cors_origins: tuple[str, ...] = ("http://localhost:5173", "http://127.0.0.1:5173")

    @property
    def work_dir(self) -> Path:
        return self.data_dir / "work"


def get_settings() -> Settings:
    return Settings()
