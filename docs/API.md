# API 接口文档

基础路径：`/api/v1`。请求与响应均为 JSON（UTF-8）。生产环境前端与 API 同源，由 FastAPI 托管 `frontend/dist`；开发环境 Vite（5173）将 `/api` 代理到后端（8000）。

## 端点总览

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/v1/health` | 健康检查，如 `{"status":"ok","core":"ready"}` |
| GET | `/api/v1/meta` | 元信息：后端版本、核心版本、源码上限、超时、并发上限 |
| GET | `/api/v1/examples` | 内置示例列表：`[{id,title,source}]`（与 `examples/` 目录一致） |
| POST | `/api/v1/compilations` | 提交源码并同步返回编译结果（内部异步等待 Java 子进程） |
| GET | `/api/v1/compilations/{id}` | 按编译 ID 查询已保存结果；不存在返回 404 |
| GET | `/api/v1/compilations/{id}/artifacts/{name}` | 下载白名单产物 |
| GET | `/api/v1/compilations/{id}/artifacts.zip` | 下载全部产物 ZIP |


## 创建编译

`POST /api/v1/compilations`

请求：

```json
{
  "source": "int main(){ return 2+8; }",
  "sourceName": "source.txt",
  "options": { "includeTokens": true, "includeTree": true, "target": "riscv64" }
}
```

| 字段 | 必填 | 约束 |
|---|---|---|
| `source` | 是 | 非空字符串、UTF-8、不含空字符，字节数不超过服务端上限（`MAX_SOURCE_BYTES`，默认 65536） |
| `sourceName` | 否 | 仅允许 `[A-Za-z0-9_.-]{1,64}`，仅用于展示 |
| `options.includeTokens` | 否 | 默认 true；true 时返回 Token 列表 |
| `options.includeTree` | 否 | 默认 true；true 时返回括号式与缩进式语法树 |
| `options.target` | 否 | `riscv64`（默认，triple `riscv64-unknown-elf`）或 `riscv32`（`riscv32-unknown-elf`），features 固定 `+m` |

成功或源码错误均返回 HTTP 200 的 `CompilationResult`，用 `success` 与 `phase` 区分阶段结果：

```jsonc
{
  "id": "20261216-7f3a9c12ab34",
  "success": true,
  "phase": "done",              // done | lex | syntax | semantic | ir | target | system
  "durationMs": 842,
  "sourceName": "source.txt",
  "diagnostics": [
    // {severity:"error"|"warning", phase, code, message, line?, column?, endLine?, endColumn?}
  ],
  "tokens": [/* {type,text,channel,line,column}，行列 1 起始 */],
  "parseTree": "(prog (funcDef ...))",
  "parseTreeIndented": "prog\n  funcDef ...",
  "semantics": {
    "env": { "a": 3, "b": 9 },
    "logs": ["[函数定义] int main", "[赋值] a = 3"],
    "symbols": [/* {name,kind(param/variable/function),type,scope,line,column,signature?} */]
  },
  "ir": "; ModuleID = 'test'\ndefine i32 @main() { ... }",
  "assembly": "\t.text\n...",
  "callGraphDot": "digraph G { ... }",
  "functions": [{ "name": "main", "cfgDot": "digraph \"main\" { ... }" }],
  "artifacts": [{ "name": "out.ll", "kind": "ir", "size": 365 }]
}
```

编译失败时 `success=false`，`phase` 为失败阶段，`diagnostics` 至少有一条 `severity:"error"`；已完成阶段的产物可能部分返回（例如语法错误后仍有 Token 与语法树），IR 之后阶段不生成。

## 产物白名单

`GET /api/v1/compilations/{id}/artifacts/{name}` 仅允许：

| 产物 | kind | 内容 |
|---|---|---|
| `result.json` | `result` | Java 核心原始聚合结果 |
| `out.ll` | `ir` | LLVM IR（三地址码风格，已通过 `LLVMVerifyModule`） |
| `out.s` | `asm` | RISC-V 汇编 |
| `out.o` | `object` | RISC-V ELF 目标文件 |
| `callgraph.dot` | `callgraph` | 函数调用图 |
| `cfg/<函数名>.dot` | `cfg` | 逐函数控制流图 |
| `tokens.json` | `tokens` | Token 流 JSON |
| `tree.txt` | `tree` | 括号式 + 缩进式语法树 |

`../`、绝对路径、未登记文件名、不存在的 `cfg/*.dot` 均返回结构化 404。`artifacts.zip` 打包 `artifacts[]` 中实际存在的文件。

## 错误响应

HTTP 层错误统一为：

```json
{ "success": false, "error": { "code": "INVALID_INPUT", "message": "请求参数不合法", "detail": "..." } }
```

| code | HTTP | 触发条件 |
|---|---|---|
| `INVALID_INPUT` | 400/422 | 字段缺失/非法、`sourceName` 不合法、多余字段 |
| `SOURCE_TOO_LARGE` | 413 | 源码超过字节上限 |
| `BUSY` | 429 | 并发与等待队列已满 |
| `CORE_TIMEOUT` | 200（诊断） | Java 核心超过 `COMPILE_TIMEOUT_SEC` 被强杀 |
| `CORE_FAILED` | 200（诊断） | Java 无法启动、异常退出、`result.json` 缺失或非法 |
| `ARTIFACT_NOT_FOUND` | 404 | 产物不在白名单或不存在 |
| `NOT_FOUND` | 404 | 编译 ID 不存在/已过期、未知 `/api/*` 路径 |
| `INTERNAL_ERROR` | 500 | 未预期异常（不返回堆栈） |

除 `/api/*` 外的未知前端路径在生产托管时回退到 `index.html`（SPA 路由）；文件路径解析被限制在 `frontend/dist` 内。

## Java CLI 契约（离线复现）

```bash
java -cp "<ANTLR runtime>;<javacpp>;<llvm>;compiler-core/build/classes" antlr.CompileCli \
  --input <source.txt> --out-dir <dir> [--triple riscv64-unknown-elf] [--features +m]
# 或 --stdin 以标准输入读取源码
```

输出目录包含 `result.json`、`tokens.json`、`tree.txt`、`out.ll`、`out.s`、`out.o`、`callgraph.dot`、`cfg/*.dot`。标准输出仅一行摘要，日志走 stderr。退出码：`0` 成功，`2` 源码词法/语法/语义错误，`3` 系统或后端错误，`64` 参数错误。
