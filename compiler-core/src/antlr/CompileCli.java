package antlr;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.bytedeco.llvm.LLVM.LLVMModuleRef;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一命令行入口（供 FastAPI 以子进程方式调用，也可离线使用）。
 *
 * <pre>
 * java -cp ... antlr.CompileCli --input src.txt --out-dir out [--triple riscv64-unknown-elf] [--features +m]
 * java -cp ... antlr.CompileCli --stdin --out-dir out
 * </pre>
 *
 * 退出码：0 成功；2 源码存在词法/语法/语义错误；3 系统或后端（IR 校验、目标代码、原生库）错误；64 参数错误。
 * stdout 只输出一行摘要，调试信息写 stderr，完整结果见 out-dir/result.json。
 */
public class CompileCli {

    public static final int EXIT_OK = 0;
    public static final int EXIT_SOURCE_ERROR = 2;
    public static final int EXIT_SYSTEM_ERROR = 3;
    public static final int EXIT_USAGE = 64;

    private static final class Args {
        String input;
        boolean stdin;
        String outDir;
        String triple = TargetEmitter.DEFAULT_TRIPLE;
        String features = TargetEmitter.DEFAULT_FEATURES;
    }

    public static void main(String[] argv) {
        PrintStream stdout = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream stderr = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.setErr(stderr);

        Args a = parse(argv);
        if (a == null || a.outDir == null || (a.input == null && !a.stdin)) {
            stderr.println("用法: antlr.CompileCli (--input <file> | --stdin) --out-dir <dir> [--triple <t>] [--features <f>]");
            System.exit(EXIT_USAGE);
            return;
        }

        int code;
        try {
            code = run(a, stdout);
        } catch (Throwable t) {
            t.printStackTrace(stderr);
            code = EXIT_SYSTEM_ERROR;
        }
        stdout.flush();
        System.exit(code);
    }

    private static Args parse(String[] argv) {
        Args a = new Args();
        for (int i = 0; i < argv.length; i++) {
            switch (argv[i]) {
                case "--input" -> { if (++i >= argv.length) return null; a.input = argv[i]; }
                case "--out-dir" -> { if (++i >= argv.length) return null; a.outDir = argv[i]; }
                case "--triple" -> { if (++i >= argv.length) return null; a.triple = argv[i]; }
                case "--features" -> { if (++i >= argv.length) return null; a.features = argv[i]; }
                case "--stdin" -> a.stdin = true;
                default -> { return null; }
            }
        }
        return a;
    }

    // ------------------------------------------------------------------------------------------

    private static int run(Args a, PrintStream stdout) throws Exception {
        long t0 = System.nanoTime();
        Path out = Paths.get(a.outDir);
        Files.createDirectories(out);
        Files.createDirectories(out.resolve("cfg"));

        byte[] raw = a.stdin ? System.in.readAllBytes() : Files.readAllBytes(Paths.get(a.input));
        String src = new String(raw, StandardCharsets.UTF_8);
        if (src.startsWith("﻿")) src = src.substring(1);

        List<Diag> diags = new ArrayList<>();
        Map<String, Object> result = new LinkedHashMap<>();
        String failedPhase = null;

        // ---------- 1. 词法分析 ----------
        CymbolSimpleLexer lexer = new CymbolSimpleLexer(CharStreams.fromString(src));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new DiagListener(Diag.LEX, diags));
        CommonTokenStream stream = new CommonTokenStream(lexer);
        stream.fill();
        List<Token> toks = stream.getTokens();
        TokenDump.checkComments(src, diags);
        TokenDump.checkIntegers(toks, diags);

        List<Map<String, Object>> tokenList = TokenDump.tokens(toks, lexer.getVocabulary());
        Files.writeString(out.resolve("tokens.json"), Json.write(tokenList), StandardCharsets.UTF_8);
        result.put("tokens", tokenList);

        if (hasError(diags)) {
            failedPhase = Diag.LEX;
            return finish(out, result, diags, failedPhase, t0, stdout, EXIT_SOURCE_ERROR);
        }

        // ---------- 2. 语法分析（g4 内联动作的输出一并捕获，作为“属性文法”效果） ----------
        List<String> logs = new ArrayList<>();
        CymbolSimpleParser parser = new CymbolSimpleParser(stream);
        parser.removeErrorListeners();
        parser.addErrorListener(new DiagListener(Diag.SYNTAX, diags));

        ParseTree tree;
        PrintStream realOut = System.out;
        ByteArrayOutputStream cap = new ByteArrayOutputStream();
        System.setOut(new PrintStream(cap, true, StandardCharsets.UTF_8));
        try {
            tree = parser.prog();
        } finally {
            System.setOut(realOut);
        }
        collectLines(cap, logs);

        String lisp = tree.toStringTree(parser);
        String indented = TokenDump.pretty(tree, parser);
        result.put("parseTree", lisp);
        result.put("parseTreeIndented", indented);
        Files.writeString(out.resolve("tree.txt"),
                "# 括号式（LISP）\n" + lisp + "\n\n# 缩进式\n" + indented, StandardCharsets.UTF_8);

        if (hasError(diags) || parser.getNumberOfSyntaxErrors() > 0) {
            result.put("semantics", semantics(new LinkedHashMap<>(), logs, new ArrayList<>()));
            failedPhase = Diag.SYNTAX;
            return finish(out, result, diags, failedPhase, t0, stdout, EXIT_SOURCE_ERROR);
        }

        // ---------- 3. 语义分析 ----------
        SemanticChecker checker = new SemanticChecker(diags);
        checker.visit(tree);

        Map<String, Integer> env = new LinkedHashMap<>();
        if (!hasError(diags)) {
            MyCymbolVisitor sem = new MyCymbolVisitor();
            cap.reset();
            System.setOut(new PrintStream(cap, true, StandardCharsets.UTF_8));
            try {
                sem.visit(tree);
            } finally {
                System.setOut(realOut);
            }
            collectLines(cap, logs);
            env.putAll(sem.getEnv());
        }
        result.put("semantics", semantics(env, logs, checker.symbols()));

        if (hasError(diags)) {
            failedPhase = Diag.SEMANTIC;
            return finish(out, result, diags, failedPhase, t0, stdout, EXIT_SOURCE_ERROR);
        }

        // ---------- 4. 函数调用图 ----------
        CallGraphListener cg = new CallGraphListener();
        new ParseTreeWalker().walk(cg, tree);
        String callDot = cg.graph.toDot();
        Files.writeString(out.resolve("callgraph.dot"), callDot, StandardCharsets.UTF_8);
        result.put("callGraphDot", callDot);

        // ---------- 5. LLVM IR / CFG / 目标代码（依赖原生库，失败归为系统错误） ----------
        int exit = EXIT_OK;
        try {
            IRGenVisitor ir = new IRGenVisitor();
            ir.visit(tree);
            LLVMModuleRef module = ir.getModule();

            String irText = LlvmStage.printModule(module);
            Files.writeString(out.resolve("out.ll"), irText, StandardCharsets.UTF_8);
            result.put("ir", irText);

            String verifyMsg = LlvmStage.verify(module);
            List<Map<String, Object>> fns = new ArrayList<>();
            for (String p : CFGDotPrinter.emitAll(module, out.resolve("cfg").toString())) {
                Path f = Paths.get(p);
                String fname = f.getFileName().toString().replaceFirst("\\.dot$", "");
                Map<String, Object> fm = new LinkedHashMap<>();
                fm.put("name", fname);
                fm.put("cfgDot", Files.readString(f, StandardCharsets.UTF_8));
                fns.add(fm);
            }
            result.put("functions", fns);

            if (verifyMsg != null) {
                diags.add(Diag.error(Diag.IR, "IR_VERIFY_FAILED", "LLVM 校验未通过: " + verifyMsg));
                failedPhase = Diag.IR;
                exit = EXIT_SYSTEM_ERROR;
            } else {
                boolean ok = LlvmStage.emitTarget(module, out, a.triple, a.features);
                Path asm = out.resolve("out.s");
                if (Files.exists(asm)) {
                    result.put("assembly", Files.readString(asm, StandardCharsets.UTF_8).replace("\r\n", "\n"));
                }
                if (!ok) {
                    diags.add(Diag.error(Diag.TARGET, "TARGET_EMIT_FAILED",
                            "目标代码生成失败（" + a.triple + " " + a.features + "）"));
                    failedPhase = Diag.TARGET;
                    exit = EXIT_SYSTEM_ERROR;
                }
            }
        } catch (Throwable t) {
            t.printStackTrace(System.err);
            diags.add(Diag.error(Diag.SYSTEM, "CORE_INTERNAL",
                    "编译器核心异常（" + t.getClass().getSimpleName() + "）：LLVM 原生库未加载或内部错误"));
            failedPhase = Diag.SYSTEM;
            exit = EXIT_SYSTEM_ERROR;
        }

        return finish(out, result, diags, failedPhase, t0, stdout, exit);
    }

    // ------------------------------------------------------------------------------------------

    private static boolean hasError(List<Diag> diags) {
        for (Diag d : diags) if (d.isError()) return true;
        return false;
    }

    private static void collectLines(ByteArrayOutputStream cap, List<String> logs) {
        String s = cap.toString(StandardCharsets.UTF_8);
        for (String line : s.split("\\R")) {
            if (!line.isBlank()) logs.add(line);
        }
        cap.reset();
    }

    private static Map<String, Object> semantics(Map<String, Integer> env, List<String> logs,
                                                 List<Map<String, Object>> symbols) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("env", env);
        m.put("logs", logs);
        m.put("symbols", symbols);
        return m;
    }

    private static int finish(Path out, Map<String, Object> result, List<Diag> diags, String failedPhase,
                              long t0, PrintStream stdout, int exit) throws Exception {
        List<Map<String, Object>> dl = new ArrayList<>();
        for (Diag d : diags) dl.add(d.toMap());

        Map<String, Object> head = new LinkedHashMap<>();
        head.put("success", exit == EXIT_OK);
        head.put("phase", exit == EXIT_OK ? "done" : failedPhase);
        head.put("coreMs", (System.nanoTime() - t0) / 1_000_000);
        head.put("diagnostics", dl);
        head.putAll(result);

        Files.writeString(out.resolve("result.json"), Json.write(head), StandardCharsets.UTF_8);
        stdout.println(exit == EXIT_OK ? "OK" : "FAILED phase=" + failedPhase + " diagnostics=" + dl.size());
        return exit;
    }
}
