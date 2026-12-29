<h1 align="center">CymbolSimple · 在线编译器</h1>

<p align="center"><strong>在浏览器里写一段类 C 程序，看看它如何变成 LLVM IR 和 RISC-V 汇编。</strong></p>

<p align="center">
  简体中文 · <a href="docs/README.en.md">English</a> · <a href="docs/README.ja.md">日本語</a>
</p>

<p align="center">
  <a href="LICENSE"><img src="docs/license-mit.svg" alt="MIT License"></a>
  <img src="docs/toolchain.svg" alt="Java 21 · ANTLR 4.13.2 · LLVM 13 · RISC-V">
</p>

<p align="center">
  <a href="#快速启动">快速启动</a> ·
  <a href="#功能一览">功能一览</a> ·
  <a href="#编译示例">编译示例</a> ·
  <a href="#本地开发">本地开发</a> ·
  <a href="#运行配置">运行配置</a> ·
  <a href="docs/API.md">API 文档</a>
</p>

## 日常使用

- **编译代码**　从工具栏载入 [9 个示例](examples/) 中的一个，或直接输入源码，按 <kbd>Ctrl</kbd> + <kbd>Enter</kbd> 编译。
- **定位错误**　点击「诊断」中的一条消息，编辑器会跳到对应位置。可以先试试[缺少分号的程序](examples/08-error-syntax.txt)。
- **对照结果**　左侧保留源码，右侧切换语法树、符号表、控制流图和汇编。可单独下载所需文件，也可把本次产物打包为 ZIP。

编译在 FastAPI 服务所在的机器上完成。服务只生成编译产物，不运行提交的程序。

## 功能一览

| 结果页签 | 可以查看什么 |
| :--- | :--- |
| 诊断 | 按编译阶段查看错误和警告，点击行列位置回到源码。 |
| Token | 对照词法单元的类型、原文、行列和通道，查看注释如何进入隐藏通道。 |
| 语法树 | 从缩进层级观察表达式的嵌套与运算优先级。API 还提供括号式语法树。 |
| 语义 | 查看属性文法动作日志、变量求值结果，以及符号的类型、作用域和声明位置。 |
| LLVM IR | 查看函数定义、内存读写、算术运算和分支指令，下载 `out.ll`。 |
| 控制流图 CFG | 按函数查看基本块和条件分支，缩放图形或导出 DOT、SVG。 |
| 调用图 | 查看函数之间的调用关系，区分调用方和被调用方。 |
| RISC-V 汇编 | 阅读目标汇编，下载汇编文件 `out.s` 和可重定位目标文件 `out.o`。 |

## 快速启动

安装 Git、Docker 和 Docker Compose，使用 Linux x86-64 容器。首次构建需要联网下载依赖。

```bash
git clone https://github.com/xxuxx-git/compiler-web.git
cd compiler-web
docker compose up -d --build
docker compose ps
```

状态变为 `healthy` 后，打开 **[本地编译器](http://127.0.0.1:8000/)**。如果 8000 端口已被占用，先把 [.env.example](.env.example) 复制为 `.env`，修改 `APP_PORT` 后重新启动。

> 默认配置将端口映射到宿主机的所有网络接口。仅在本机使用时，可将 [docker-compose.yml](docker-compose.yml) 的端口映射改为 `127.0.0.1:${APP_PORT:-8000}:8000`。

查看日志用 `docker compose logs -f compiler-web`，停止服务用 `docker compose down`。

## 编译示例

载入 [⑥ if/else 分支](examples/06-if.txt)，编译后打开「控制流图 CFG」，选择函数 `pick`。右侧的两条分支来自左侧的一行代码 `if (a - b)`。

![示例 ⑥ 的源码与 pick 函数控制流图，入口基本块通过 T 和 F 两条边连接到两个返回分支](docs/compiler-cfg.png)

**为什么图里有两条边？** 切到「LLVM IR」，找到 `pick` 入口基本块末尾的三条指令。

```llvm
%subtmp = sub i32 %av, %bv
%ifcond = icmp ne i32 %subtmp, 0
br i1 %ifcond, label %then, label %else
```

`sub` 计算差值，`icmp ne` 判断差值是否非零，`br` 决定跳往哪个基本块。差值非零时沿 **T** 边进入 `then`，返回 `a`。差值为零时沿 **F** 边进入 `else`，返回 `b`。

再切到「调用图」，可以看到 `main → pick`。控制流图展示一个函数内部的执行路径，调用图展示函数之间的关系。

<details>
<summary><strong>再做两个实验</strong>　观察运算优先级和语义错误</summary>

- 打开 [④ 四则运算](examples/04-arith.txt)，比较 `(a + 2) * 3` 和 `a + 2 * 3` 的语法树。去掉括号后，乘法节点的位置发生了什么变化？
- 打开 [⑨ 语义错误](examples/09-error-semantic.txt)，依次修复用 `void` 返回值初始化变量、调用未定义的 `g`、调用 `h` 时缺少实参这三个问题。

</details>

## 语言范围

语法由 [CymbolSimple.g4](compiler-core/src/CymbolSimple.g4) 定义，适合用短程序观察各编译阶段。

| 类别 | 支持范围 |
| :--- | :--- |
| 函数 | `int` 或 `void` 返回类型、`int` 形参、函数调用、`return` |
| 表达式 | 十进制整数、变量引用、函数调用、四则运算、括号 |
| 语句 | 局部变量声明与赋值、嵌套语句块、`if` 和 `if/else` |
| 注释 | 行注释 `//`、块注释 `/* … */`、文档注释 `/** … */` |

目前不支持循环、数组或浮点数。全局变量声明不会生成 IR，请使用局部变量。给未声明的变量赋值时，编译器会发出警告并将它隐式声明为 `int`。

## 项目结构

| 模块 | 实现与入口 |
| :--- | :--- |
| [编译器核心](compiler-core/src/antlr/) | Java 21 和 ANTLR 4 负责解析，[SemanticChecker](compiler-core/src/antlr/SemanticChecker.java) 检查语义，[IRGenVisitor](compiler-core/src/antlr/IRGenVisitor.java) 通过 JavaCPP 调用 LLVM 13 生成 IR。 |
| [后端](backend/app/) | Python、FastAPI 和 Pydantic 校验请求。[JavaRunner](backend/app/services/java_runner.py) 在独立任务目录中启动 [CompileCli](compiler-core/src/antlr/CompileCli.java)，汇总结果并限制并发及超时。 |
| [前端](frontend/src/) | Vue 3、TypeScript 和 CodeMirror 6 提供编辑与诊断定位。[DotViewer](frontend/src/components/DotViewer.vue) 用 Graphviz WASM 绘制控制流图和调用图。 |
| [构建与部署](scripts/) | 本地脚本负责下载依赖、编译和启动。[Dockerfile](docker/Dockerfile.backend) 将前端、Java 核心和 FastAPI 打包到同一镜像。 |

## 接口调用

启动服务后，可以直接向 `/api/v1/compilations` 提交源码。默认目标是 `riscv64`，在 `options.target` 中也可以指定 `riscv32`。

```bash
curl -sS http://127.0.0.1:8000/api/v1/compilations \
  -H 'Content-Type: application/json' \
  -d '{"source":"int main(){ return 2+8; }"}'
```

源程序有误时，接口也会返回 HTTP 200。请读取 `success` 判断编译是否成功，从 `phase` 和 `diagnostics` 查看失败阶段与原因。示例列表、结果查询和下载接口见 [API 文档](docs/API.md)。

## 本地开发

准备 JDK 21、Python 3.11+、Node.js 20+、Bash 和 curl。在 Windows x86-64 的 Git Bash 或 Linux x86-64 终端中，进入项目根目录。仓库已包含 ANTLR 生成的 Java 源文件，常规构建无需另装生成器。

```bash
# 首次下载 ANTLR、JavaCPP 和 LLVM 的 JAR 到 compiler-core/lib
bash scripts/fetch-deps.sh
bash scripts/build-core.sh

# 创建 Python 虚拟环境
python -m venv backend/.venv
if [ -f backend/.venv/Scripts/activate ]; then
  source backend/.venv/Scripts/activate
else
  source backend/.venv/bin/activate
fi
python -m pip install -r backend/requirements.txt

# 构建前端，由 FastAPI 在 http://127.0.0.1:8000/ 托管
(cd frontend && npm ci && npm run build)
bash scripts/run-backend.sh
```

修改前端时，在另一个终端运行 `cd frontend && npm run dev`，打开 [Vite 开发页面](http://127.0.0.1:5173/)。项目将 `/api` 请求代理到 8000 端口。修改 Java 后重新运行 `bash scripts/build-core.sh`。

<details>
<summary>使用 Maven 镜像或已有的 Java 依赖</summary>

下载脚本默认使用 Maven Central。LLVM 平台包较大，可设置 `MAVEN_REPO` 指定镜像。若本机已有依赖，可跳过下载，在构建和启动前设置以下变量。

- `ANTLR_JAR` 指向 `antlr4-runtime-4.13.2.jar`。
- `LLVMJARS` 指向包含 `javacpp/` 和 `llvm/` 的目录。两个子目录分别存放 JavaCPP 1.5.7 与 LLVM 13.0.1-1.5.7 的通用及平台 JAR。

Windows 下使用 `C:/...` 格式的绝对路径。

</details>

### 离线编译

```bash
source scripts/dev-env.sh
java -Dfile.encoding=UTF-8 -cp "$COMPILER_CP" antlr.CompileCli \
  --input examples/06-if.txt --out-dir out-demo
```

编译成功后，`out-demo/` 目录包含 `result.json`、`tokens.json`、`tree.txt`、`out.ll`、`out.s`、`out.o`、`callgraph.dot`、`cfg/<函数名>.dot`。

退出码 `0` 表示成功，`2` 表示源码错误，`3` 表示系统或后端错误，`64` 表示命令参数错误。诊断信息写入 `result.json` 的 `diagnostics` 字段。

### 独立实验与测试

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

## 运行配置

Docker Compose 从 `.env` 读取配置。本地脚本使用当前终端的环境变量。

| 变量 | 默认 | 说明 |
|---|---|---|
| `APP_PORT` | `8000` | Docker Compose 对外提供服务的端口 |
| `DATA_DIR` | `./data`（容器内为 `/data`） | 任务目录根（`work/<编译ID>/`） |
| `COMPILE_TIMEOUT_SEC` | `20` | 单次编译时限，单位为秒。超时后终止进程树 |
| `MAX_SOURCE_BYTES` | `65536` | 源码字节上限，超限返回 413 |
| `MAX_CONCURRENCY` | `2` | 并发编译数，队列满返回 429 `BUSY` |
| `ARTIFACT_TTL_HOURS` / `MAX_TASKS` | `24` / `200` | 产物保留时长与任务数量上限 |
| `COMPILER_CP` / `JAVA_BIN` | 由 `scripts/dev-env.sh` 或镜像固定 | Java 核心 classpath 与 JRE 路径 |
| `FRONTEND_DIST` | `frontend/dist` | 生产静态文件目录 |
| `JAVA_XMX` | `512m` | 每次编译的 JVM 最大堆 |

下载接口只允许访问本次编译生成的指定产物。Token 表最多展示 2,000 行，完整数据可下载 `tokens.json`。图形过大或渲染失败时，页面会显示 DOT 原文，可下载后用 Graphviz 查看。

## 许可证

本项目的原创代码采用 [MIT 许可证](LICENSE)。第三方组件仍适用各自的许可证。

<p align="center"><a href="#日常使用">返回使用说明</a> · <a href="docs/API.md">API 文档</a> · <a href="https://github.com/xxuxx-git/compiler-web/issues">反馈问题</a></p>
