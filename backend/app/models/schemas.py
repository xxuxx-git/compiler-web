"""请求/响应模型。字段与前端 frontend/src/types.ts 一一对应。"""
from __future__ import annotations

import re
from typing import Literal, Optional

from pydantic import BaseModel, ConfigDict, Field, field_validator

SOURCE_NAME_RE = re.compile(r"^[A-Za-z0-9_.-]{1,64}$")


class CompileOptions(BaseModel):
    model_config = ConfigDict(extra="forbid")

    includeTokens: bool = True
    includeTree: bool = True
    target: Literal["riscv64", "riscv32"] = "riscv64"


class CompileRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    source: str = Field(..., description="CymbolSimple 源码（UTF-8）")
    sourceName: str = "source.txt"
    options: CompileOptions = Field(default_factory=CompileOptions)

    @field_validator("source")
    @classmethod
    def _source_not_blank(cls, v: str) -> str:
        if not v.strip():
            raise ValueError("source 不能为空")
        if "\x00" in v:
            raise ValueError("source 不能包含空字符")
        return v

    @field_validator("sourceName")
    @classmethod
    def _source_name(cls, v: str) -> str:
        if not SOURCE_NAME_RE.fullmatch(v):
            raise ValueError("sourceName 只允许字母、数字、下划线、点和连字符，长度 1-64")
        return v


class Diagnostic(BaseModel):
    severity: Literal["error", "warning"]
    phase: str
    code: str
    message: str
    line: Optional[int] = None
    column: Optional[int] = None
    endLine: Optional[int] = None
    endColumn: Optional[int] = None


class TokenInfo(BaseModel):
    type: str
    text: str
    channel: int
    line: int
    column: int


class Semantics(BaseModel):
    env: dict[str, int] = Field(default_factory=dict)
    logs: list[str] = Field(default_factory=list)
    symbols: list[dict[str, object]] = Field(default_factory=list)


class FunctionArtifact(BaseModel):
    name: str
    cfgDot: str


class ArtifactInfo(BaseModel):
    name: str
    kind: str
    size: int


class CompilationResult(BaseModel):
    id: str
    success: bool
    phase: str
    durationMs: int
    sourceName: str = "source.txt"
    diagnostics: list[Diagnostic] = Field(default_factory=list)
    tokens: list[TokenInfo] = Field(default_factory=list)
    parseTree: Optional[str] = None
    parseTreeIndented: Optional[str] = None
    semantics: Optional[Semantics] = None
    ir: Optional[str] = None
    assembly: Optional[str] = None
    callGraphDot: Optional[str] = None
    functions: list[FunctionArtifact] = Field(default_factory=list)
    artifacts: list[ArtifactInfo] = Field(default_factory=list)


class ErrorBody(BaseModel):
    code: str
    message: str
    detail: Optional[str] = None


class ErrorResponse(BaseModel):
    success: Literal[False] = False
    error: ErrorBody


class ExampleItem(BaseModel):
    id: str
    title: str
    source: str


class MetaInfo(BaseModel):
    backendVersion: str
    core: str
    maxSourceBytes: int
    compileTimeoutSec: int
    maxConcurrency: int
