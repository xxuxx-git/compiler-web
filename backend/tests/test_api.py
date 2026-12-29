"""FastAPI 后端集成测试。

默认通过真实 Java 子进程调用 antlr.CompileCli（classpath 由 COMPILER_CP 或
compiler-core/lib 提供）；超时与核心缺失则用受控替身覆盖服务层的结构化失败路径。
"""
from __future__ import annotations

import asyncio
import io
import os
import sys
import zipfile
from dataclasses import replace
from pathlib import Path

import pytest
from fastapi.testclient import TestClient

ROOT = Path(__file__).resolve().parents[2]
BACKEND = ROOT / "backend"
if str(BACKEND) not in sys.path:
    sys.path.insert(0, str(BACKEND))

from app.core.config import Settings  # noqa: E402
from app.main import create_app  # noqa: E402
from app.models.schemas import CompileRequest  # noqa: E402
from app.services.java_runner import CoreRun, JavaRunner  # noqa: E402

IF_SOURCE = """
int pick(int a, int b) {
    if (a - b) { return a; } else { return b; }
}
int main() { int r = pick(5, 2); return r; }
"""

SEMANTIC_ERROR_SOURCE = """
void log() { }
int h(int x) { return x; }
int main() {
    int a = log();
    return g(1) + h();
}
"""


def _classpath() -> str:
    env = os.environ.get("COMPILER_CP")
    if env:
        return env
    parts = [str(ROOT / "compiler-core" / "build" / "classes")]
    lib = ROOT / "compiler-core" / "lib"
    if lib.is_dir():
        parts.append(str(lib / "*"))
    return os.pathsep.join(parts)


def _settings(tmp_path: Path, **overrides: object) -> Settings:
    base = Settings()
    values = {
        "data_dir": tmp_path / "data",
        "frontend_dist": tmp_path / "missing-dist",
        "compiler_cp": _classpath(),
        "java_bin": base.java_bin,
        "max_source_bytes": 4096,
        "compile_timeout_sec": 20,
        "max_concurrency": 2,
    }
    values.update(overrides)
    return replace(base, **values)  # type: ignore[arg-type]


@pytest.fixture()
def client(tmp_path: Path):
    app = create_app(_settings(tmp_path))
    with TestClient(app, raise_server_exceptions=False) as c:
        yield c


def _compile(client: TestClient, source: str, **kwargs: object):
    return client.post("/api/v1/compilations", json={"source": source, **kwargs})


def test_health_meta_and_examples(client: TestClient) -> None:
    health = client.get("/api/v1/health")
    assert health.status_code == 200
    assert health.json() == {"status": "ok", "core": "ready"}

    meta = client.get("/api/v1/meta")
    assert meta.status_code == 200
    assert meta.json()["maxSourceBytes"] == 4096
    assert meta.json()["compileTimeoutSec"] == 20
    assert "ANTLR" in meta.json()["core"]

    examples = client.get("/api/v1/examples")
    assert examples.status_code == 200
    items = examples.json()
    assert [item["id"] for item in items][:3] == ["01-constant", "02-addsub", "03-undeclared-assign"]
    by_id = {item["id"]: item for item in items}
    assert "int pick" in by_id["06-if"]["source"]
    assert "a -> b" in by_id["07-callgraph"]["source"] or "b();" in by_id["07-callgraph"]["source"]


def test_compile_if_program_returns_complete_result(client: TestClient) -> None:
    response = _compile(client, IF_SOURCE)
    assert response.status_code == 200, response.text
    data = response.json()

    assert data["success"] is True
    assert data["phase"] == "done"
    assert data["id"]
    assert data["ir"] and "define i32 @pick" in data["ir"]
    assert data["assembly"] and ".attribute" in data["assembly"]
    assert data["tokens"], "应返回 Token 流"
    assert data["parseTree"] and "funcDef" in data["parseTree"]
    assert data["parseTreeIndented"] and "pick" in data["parseTreeIndented"]
    assert data["semantics"]["symbols"], "应返回符号表"
    assert [fn["name"] for fn in data["functions"]] == ["pick", "main"]
    assert "digraph" in data["functions"][0]["cfgDot"]
    assert "pick ->" not in data["callGraphDot"]  # pick 不调用其他函数；main -> pick 是真边
    assert "main -> pick" in data["callGraphDot"]

    artifact_names = {item["name"] for item in data["artifacts"]}
    assert {
        "result.json", "out.ll", "out.s", "out.o", "callgraph.dot",
        "tokens.json", "tree.txt", "cfg/pick.dot", "cfg/main.dot",
    } <= artifact_names


def test_compile_result_can_be_fetched_and_artifacts_downloaded(client: TestClient) -> None:
    created = _compile(client, IF_SOURCE)
    assert created.status_code == 200, created.text
    task_id = created.json()["id"]

    fetched = client.get(f"/api/v1/compilations/{task_id}")
    assert fetched.status_code == 200
    assert fetched.json()["id"] == task_id
    assert fetched.json()["ir"] == created.json()["ir"]

    ir = client.get(f"/api/v1/compilations/{task_id}/artifacts/out.ll")
    assert ir.status_code == 200
    assert ir.text == created.json()["ir"]
    assert "attachment" in ir.headers.get("content-disposition", "")

    cfg = client.get(f"/api/v1/compilations/{task_id}/artifacts/cfg/pick.dot")
    assert cfg.status_code == 200
    assert cfg.text == created.json()["functions"][0]["cfgDot"]

    archive = client.get(f"/api/v1/compilations/{task_id}/artifacts.zip")
    assert archive.status_code == 200
    assert archive.headers["content-type"].startswith("application/zip")
    with zipfile.ZipFile(io.BytesIO(archive.content)) as zf:
        assert {"out.ll", "cfg/pick.dot", "callgraph.dot"} <= set(zf.namelist())
        assert zf.read("out.ll").decode("utf-8") == created.json()["ir"]


def test_syntax_error_is_structured_with_position(client: TestClient) -> None:
    response = _compile(client, "int main(){ 9 }\n")
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is False
    assert data["phase"] == "syntax"
    assert data["ir"] is None
    diagnostic = data["diagnostics"][0]
    assert diagnostic["severity"] == "error"
    assert diagnostic["phase"] == "syntax"
    assert diagnostic["line"] == 1
    assert diagnostic["column"] == 15
    assert "';'" in diagnostic["message"]


def test_semantic_error_reports_undefined_function_and_arity(client: TestClient) -> None:
    response = _compile(client, SEMANTIC_ERROR_SOURCE)
    assert response.status_code == 200, response.text
    data = response.json()
    assert data["success"] is False
    assert data["phase"] == "semantic"
    codes = {d["code"] for d in data["diagnostics"]}
    assert {"SEM_VOID_VALUE", "SEM_UNDEFINED_FUNC", "SEM_ARG_COUNT"} <= codes
    messages = " ".join(d["message"] for d in data["diagnostics"])
    assert "未定义的函数 'g'" in messages
    assert "需要 1 个参数" in messages


def test_invalid_requests_return_structured_errors(client: TestClient) -> None:
    empty = _compile(client, "   \n")
    assert empty.status_code == 422
    assert empty.json()["error"]["code"] == "INVALID_INPUT"

    bad_name = _compile(client, "int main(){ return 0; }", sourceName="../escape.txt")
    assert bad_name.status_code == 422
    assert bad_name.json()["error"]["code"] == "INVALID_INPUT"

    extra = client.post(
        "/api/v1/compilations",
        json={"source": "int main(){ return 0; }", "unexpected": True},
    )
    assert extra.status_code == 422
    assert extra.json()["error"]["code"] == "INVALID_INPUT"


def test_source_too_large_returns_413(client: TestClient) -> None:
    response = _compile(client, "//" + "x" * 5000)
    assert response.status_code == 413
    assert response.json()["error"]["code"] == "SOURCE_TOO_LARGE"


def test_artifact_whitelist_blocks_traversal_and_unknown_files(client: TestClient) -> None:
    created = _compile(client, IF_SOURCE)
    assert created.status_code == 200, created.text
    task_id = created.json()["id"]

    blocked = [
        "source.txt",
        "meta.json",
        "cfg/nope.dot",
        "..%2fmeta.json",
        "%2e%2e%2fmeta.json",
        "cfg/%2e%2e%2fmeta.json",
        "../meta.json",
    ]
    for name in blocked:
        response = client.get(f"/api/v1/compilations/{task_id}/artifacts/{name}")
        assert response.status_code == 404, (name, response.status_code, response.text)
        assert response.json()["success"] is False
        assert "Traceback" not in response.text


def test_unknown_compilation_id_returns_404(client: TestClient) -> None:
    for task_id in ["20200101-000000000000", "bad-id", "../etc"]:
        response = client.get(f"/api/v1/compilations/{task_id}")
        assert response.status_code == 404, task_id
        assert response.json()["error"]["code"] == "NOT_FOUND"


def test_unknown_api_route_returns_structured_404(client: TestClient) -> None:
    response = client.get("/api/v1/does-not-exist")
    assert response.status_code == 404
    assert response.json() == {
        "success": False,
        "error": {"code": "NOT_FOUND", "message": "资源不存在"},
    }


def test_missing_java_binary_becomes_core_failed(tmp_path: Path) -> None:
    runner = JavaRunner(_settings(tmp_path, java_bin="definitely-missing-java-cymbol"))
    result = asyncio.run(runner.compile(CompileRequest(source="int main(){ return 0; }")))
    assert result.success is False
    assert result.phase == "system"
    assert result.diagnostics[0].code == "CORE_FAILED"


def test_core_timeout_becomes_structured_diagnostic(tmp_path: Path) -> None:
    runner = JavaRunner(_settings(tmp_path))

    async def fake_run(work: Path, out: Path, req: CompileRequest) -> CoreRun:
        return CoreRun(exit_code=None, timed_out=True, stderr="")

    runner._run_core = fake_run  # type: ignore[method-assign]
    result = asyncio.run(runner.compile(CompileRequest(source="int main(){ return 0; }")))
    assert result.success is False
    assert result.phase == "system"
    assert result.diagnostics[0].code == "CORE_TIMEOUT"
    assert "20" in result.diagnostics[0].message


def test_spa_fallback_and_api_priority(tmp_path: Path) -> None:
    dist = ROOT / "frontend" / "dist"
    if not (dist / "index.html").is_file():
        pytest.skip("frontend/dist 尚未构建，先运行 npm run build")
    app = create_app(_settings(tmp_path, frontend_dist=dist))
    with TestClient(app, raise_server_exceptions=False) as spa_client:
        home = spa_client.get("/")
        assert home.status_code == 200
        assert "text/html" in home.headers["content-type"]

        route = spa_client.get("/some/client/route")
        assert route.status_code == 200
        assert "text/html" in route.headers["content-type"]

        api_404 = spa_client.get("/api/v1/nope")
        assert api_404.status_code == 404
        assert api_404.json()["error"]["code"] == "NOT_FOUND"
