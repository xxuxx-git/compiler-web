<h1 align="center">CymbolSimple · Web Compiler</h1>

<p align="center"><strong>Write a C-like program in your browser and follow it from source code to LLVM IR and RISC-V assembly.</strong></p>

<p align="center"><a href="../README.md">简体中文</a> · English · <a href="README.ja.md">日本語</a></p>

<p align="center">
  <a href="../LICENSE"><img src="license-mit.svg" alt="MIT License"></a>
  <img src="toolchain.svg" alt="Java 21 · ANTLR 4.13.2 · LLVM 13 · RISC-V">
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> ·
  <a href="#results">Results</a> ·
  <a href="#follow-a-branch">Follow a branch</a> ·
  <a href="#command-line">Command line</a> ·
  <a href="#http-api">HTTP API</a>
</p>

## Using the editor

- **Compile** one of the [nine examples](../examples/) or type your own program. Press <kbd>Ctrl</kbd> + <kbd>Enter</kbd>.
- **Find an error** by selecting a message in 诊断. Try the [missing semicolon](../examples/08-error-syntax.txt) and insert `;` after `9`.
- **Compare results** side by side with your source. Download individual files or choose 下载全部产物 to save a ZIP archive.

The editor and diagnostics are in Chinese. FastAPI sends your source to a Java compiler on the server. The service does not run the compiled program.

## Results

| Editor tab | What to look for |
| :--- | :--- |
| 诊断 · Diagnostics | The stage, message and source position of each warning or error. |
| Token | Token types, text, channels and positions. Comments appear on the hidden channel. |
| 语法树 · Parse tree | How parentheses and operator precedence affect nesting. |
| 语义 · Semantics | Grammar actions, symbol scopes, declaration sites and variable values. |
| LLVM IR | Instructions for arithmetic, loads, stores, calls and branches in `out.ll`. |
| 控制流图 CFG | Basic blocks and branches within a function. Export the graph as DOT or SVG. |
| 调用图 · Call graph | Which functions call one another. |
| RISC-V 汇编 · Assembly | Target assembly in `out.s` and the object file in `out.o`. |

## Quick start

Use Git, Docker and Docker Compose with Linux x86-64 containers. The first build downloads dependencies.

```bash
git clone https://github.com/xxuxx-git/compiler-web.git
cd compiler-web
docker compose up -d --build
docker compose ps
```

When the service is healthy, open [the editor](http://127.0.0.1:8000/). The default port is published on all host interfaces. To change the port or compilation limits, copy [`.env.example`](../.env.example) to `.env` before starting. Run `docker compose down` to stop the service.

## Follow a branch

Compile [example ⑥](../examples/06-if.txt). Open 控制流图 CFG and select `pick`. The two outgoing edges correspond to the condition `if (a - b)`.

![The pick function beside its control-flow graph with true and false edges](compiler-cfg.png)

Open LLVM IR and find the last three instructions in the entry block.

```llvm
%subtmp = sub i32 %av, %bv
%ifcond = icmp ne i32 %subtmp, 0
br i1 %ifcond, label %then, label %else
```

The subtraction produces the difference. The comparison tests whether it is nonzero. The branch takes the **T** edge to return `a` if the values differ, or the **F** edge to return `b` if they match. Switch to 调用图 to see the call from `main` to `pick`.

## Language

The [grammar](../compiler-core/src/CymbolSimple.g4) supports functions returning `int` or `void`, integer parameters, local variables, arithmetic, calls, blocks, `if/else` and `return`. Loops, arrays and floating-point types are unsupported. Global declarations produce no IR. Assigning to an undeclared variable implicitly declares an integer and emits a warning.

## Command line

Use JDK 21, Bash and curl on Linux x86-64 or Windows x86-64 with Git Bash. From the repository root, run the [Java compiler](../compiler-core/src/antlr/CompileCli.java) independently of the web app.

```bash
bash scripts/fetch-deps.sh
bash scripts/build-core.sh
source scripts/dev-env.sh
java -Dfile.encoding=UTF-8 -cp "$COMPILER_CP" antlr.CompileCli \
  --input examples/06-if.txt --out-dir out-demo
```

Check `out-demo/result.json` for diagnostics. Exit codes are `0` for success, `2` for source errors, `3` for system or backend errors and `64` for invalid arguments.

## HTTP API

With the server running, submit a program to the compilation endpoint.

```bash
curl -sS http://127.0.0.1:8000/api/v1/compilations \
  -H 'Content-Type: application/json' \
  -d '{"source":"int main(){ return 2+8; }"}'
```

Check `success`, `phase` and `diagnostics` even when the response is HTTP 200. The default target is `riscv64`. Set `options.target` to `riscv32` for 32-bit output.

## License

The original code in this project is available under the [MIT License](../LICENSE). Third-party components retain their own licenses.

[API reference in Chinese](API.md) · [Local development and tests in Chinese](../README.md#本地开发) · [Report an issue](https://github.com/xxuxx-git/compiler-web/issues)
