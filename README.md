# CymbolSimple 在线编译器

在浏览器里编写类 C 程序，逐步查看从源码到 RISC-V 目标文件的编译过程。Java 核心使用 ANTLR 4 解析源码、检查语义，通过 LLVM 生成中间表示和目标代码。FastAPI 提供编译接口，Vue 3 与 TypeScript 负责编辑器、错误定位和图形展示。

[语法定义](compiler-core/src/CymbolSimple.g4) · [编译入口](compiler-core/src/antlr/CompileCli.java) · [示例程序](examples/) · [API 文档](docs/API.md)

![用 if/else 示例查看 pick 函数的控制流图和 LLVM 基本块](docs/compiler-cfg.png)

## 快速启动

安装 Docker 和 Docker Compose，使用 Linux x86-64 容器。首次构建需要联网下载 Java、Python 和 Node.js 依赖。

```bash
git clone https://github.com/xxuxx-git/compiler-web.git
cd compiler-web
docker compose up -d --build
docker compose ps
```

服务就绪后打开 [本地编译器](http://127.0.0.1:8000/)。从下拉菜单选择 [示例 ⑥](examples/06-if.txt)，按 **Ctrl + Enter** 编译。在「控制流图 CFG」中选择 `pick`，可看到条件成立和不成立时的两条分支。在「调用图」中可看到 `main` 对 `pick` 的调用。切换到 [示例 ⑧](examples/08-error-syntax.txt) 再编译，点击诊断可定位缺少分号的位置。

用 `docker compose logs -f compiler-web` 查看日志，运行 `docker compose down` 停止服务。端口和资源限制可在启动前复制 [.env.example](.env.example) 为 `.env` 后调整。默认端口映射到宿主机的所有网络接口，请在可信网络中使用。

## 架构

| 层 | 技术 | 职责 |
|---|---|---|
| 编译器核心 | Java 21、ANTLR 4.13.2、JavaCPP LLVM 13 | 词法/语法（`CymbolSimple.g4`）、属性文法语义动作、`SemanticChecker`、`IRGenVisitor`、逐函数 CFG `.dot`、函数调用图、RISC-V `.s`/`.o`、结构化诊断 |
| 后端 | Python 3.11+、FastAPI、Pydantic v2、Uvicorn | 参数校验、独立任务目录、并发与超时控制、异步子进程调用 Java CLI、结果聚合、产物白名单下载、静态托管前端 |
| 前端 | TypeScript（strict）、Vue 3、Vite、CodeMirror 6、Graphviz WASM | 源码编辑与诊断定位、八个结果页签、DOT→SVG 渲染（失败降级为 DOT 原文）、产物下载 |

核心以命令行入口 `antlr.CompileCli` 暴露，Web 层不重写编译逻辑。后端只以参数数组启动固定的 Java 命令（无 `shell=True`），且不执行用户生成的 IR/目标文件。

## 目录结构

```text
compiler-web/
├─ backend/                 # FastAPI 后端与 pytest 测试
│  ├─ app/main.py           # 应用入口、统一错误、静态托管
│  ├─ app/api/v1/routes.py  # HTTP 路由
│  ├─ app/services/         # Java 子进程适配、示例加载
│  └─ tests/
├─ frontend/                # TypeScript SPA
│  ├─ src/api/client.ts     # 类型化 API 客户端
│  ├─ src/components/       # 编辑器、工具栏、结果页签、图查看器
│  └─ tests/                # Vitest 组件/客户端测试与浏览器冒烟脚本
├─ compiler-core/
│  ├─ src/CymbolSimple.g4   # 类 C 语言语法和属性文法动作
│  ├─ src/antlr/            # ANTLR 生成代码与手写核心（CompileCli 等）
│  └─ demos/antlr/          # 独立实验入口 Main、IRtest、CFGtest
├─ examples/                # 9 个示例程序（正常与错误各阶段）
├─ scripts/                 # 构建核心、开发环境、启动后端
├─ docker/Dockerfile.backend
├─ docker-compose.yml
└─ docs/API.md              # 接口契约
```

## 本地开发

使用 JDK 21、Python 3.11+、Node.js 20+、Bash 和 curl。以下命令均从项目根目录开始，支持 Windows x86-64 的 Git Bash 和 Linux x86-64。已提交生成的 Java 源文件，常规构建无需安装 ANTLR 生成器。

```bash
# 首次下载 ANTLR、JavaCPP 和 LLVM 的 JAR 到 compiler-core/lib
bash scripts/fetch-deps.sh
bash scripts/build-core.sh

# 创建 Python 虚拟环境
python -m venv backend/.venv
source backend/.venv/Scripts/activate   # Linux 使用 source backend/.venv/bin/activate
python -m pip install -r backend/requirements.txt

# 构建前端，由 FastAPI 在 http://127.0.0.1:8000/ 托管
(cd frontend && npm ci && npm run build)
bash scripts/run-backend.sh
```

修改前端时，在另一个终端运行 `cd frontend && npm run dev`，打开 [Vite 开发页面](http://127.0.0.1:5173/)。项目将 `/api` 请求代理到 8000 端口。修改 Java 后重新运行 `bash scripts/build-core.sh`。

依赖下载默认使用 Maven Central，LLVM 平台包较大，可设置 `MAVEN_REPO` 指定镜像。已有依赖也可以跳过下载，在构建和启动前设置 `ANTLR_JAR` 和 `LLVMJARS`。后者应包含 `javacpp/` 和 `llvm/` 子目录，分别存放 JavaCPP 1.5.7 与 LLVM 13.0.1-1.5.7 的通用及平台 JAR。Windows 下使用 `C:/...` 格式的绝对路径。

## 离线 CLI（不依赖 Web）

```bash
source scripts/dev-env.sh
java -Dfile.encoding=UTF-8 -cp "$COMPILER_CP" antlr.CompileCli \
  --input examples/06-if.txt --out-dir out-demo
```

一次生成：`result.json`、`tokens.json`、`tree.txt`、`out.ll`、`out.s`、`out.o`、`callgraph.dot`、`cfg/<函数名>.dot`。
退出码：`0` 成功；`2` 词法/语法/语义错误；`3` 系统或后端错误；`64` 参数错误。源码错误不会抛栈，诊断统一写回 `result.json.diagnostics`（含阶段、错误码、行列、中文消息）。

## API

基础路径 `/api/v1`：健康检查、元信息、示例列表、创建/查询编译、单个产物下载、全部产物 ZIP 下载。详见 [docs/API.md](docs/API.md)。

## 独立实验与测试

除 Web 使用的 `antlr.CompileCli` 外，[demos/antlr](compiler-core/demos/antlr/) 还保留了原 Java 工程中的三个实验入口。它们与线上编译器共用同一份语法和核心代码。以下命令以 `CFGtest` 为例。

```bash
source scripts/dev-env.sh
javac -encoding UTF-8 -d compiler-core/build/classes -cp "$COMPILER_CP" compiler-core/demos/antlr/*.java
(cd compiler-core && java -cp "$COMPILER_CP" antlr.CFGtest)
```

激活上文的 Python 虚拟环境后，在项目根目录运行以下测试。

```bash
source scripts/dev-env.sh
python -m pytest backend/tests -q
(cd frontend && npm test && npm run build)
```

浏览器测试需要先完成生产构建并启动后端。脚本默认使用 Windows 下的 Chrome，其他安装位置可通过 `CHROME_BIN` 指定。

```bash
cd frontend
npm install --no-save --package-lock=false puppeteer-core@23
node tests/e2e-smoke.mjs
node tests/visual-check.mjs
```

## 配置（环境变量）

| 变量 | 默认 | 说明 |
|---|---|---|
| `DATA_DIR` | `./data` | 任务目录根（`work/<编译ID>/`） |
| `COMPILE_TIMEOUT_SEC` | `20` | Java 核心超时秒数，超时强杀进程树 |
| `MAX_SOURCE_BYTES` | `65536` | 源码字节上限，超限返回 413 |
| `MAX_CONCURRENCY` | `2` | 并发编译数，队列满返回 429 `BUSY` |
| `ARTIFACT_TTL_HOURS` / `MAX_TASKS` | `24` / `200` | 产物保留时长与任务数量上限 |
| `COMPILER_CP` / `JAVA_BIN` | 由 `scripts/dev-env.sh` 或镜像固定 | Java 核心 classpath 与 JRE 路径 |
| `FRONTEND_DIST` | `frontend/dist` | 生产静态文件目录 |
| `JAVA_XMX` | `512m` | 每次编译的 JVM 最大堆 |

## 安全边界

- 不执行用户 IR、目标文件或目标程序，仅提供编译和产物下载。
- 子进程使用参数数组、独立工作目录、超时强杀、并发信号量，不拼 shell 字符串。
- 产物下载白名单：`result.json`、`out.ll`、`out.s`、`out.o`、`callgraph.dot`、`tokens.json`、`tree.txt`、`cfg/<函数名>.dot`，路径穿越与未知文件返回结构化 404。
- 错误响应统一为 `{success:false, error:{code,message,detail?}}`，不向前端泄漏堆栈与服务器路径。
- 前端以文本节点渲染源码/IR/DOT，DOT 图只挂载经清理的 Graphviz SVG，不注入用户 HTML。

## 已知限制

- 语言范围以现有 `CymbolSimple.g4` 为准：`int`/`void`、函数定义与调用、四则与括号表达式、变量定义/赋值/引用、`block`、`if/else`。暂不支持循环、数组或 `double`。
- 全局变量声明核心不生成 IR，语义层会给出警告/错误并提示改用局部变量；未声明变量赋值沿用核心行为并给出警告后隐式定义。
- 前端 Graphviz WASM 渲染超过 200 个节点/边时降级显示 DOT 原文；下载的 `.dot` 可在本地 Graphviz 中打开。
