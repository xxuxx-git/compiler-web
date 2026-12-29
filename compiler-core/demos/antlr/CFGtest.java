package antlr;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.bytedeco.llvm.global.LLVM;

import java.nio.file.Files;
import java.nio.file.Paths;
public class CFGtest {

    public static void main(String[] args) throws Exception {
        String srcPath = args.length > 0 ? args[0] : "src/antlr/functioncall.txt";
        String llPath = args.length > 1 ? args[1] : "out.ll";
        String targetBase = args.length > 2 ? args[2] : "out";

        String src = Files.readString(Paths.get(srcPath));
        CharStream cs = CharStreams.fromString(src);

        CymbolSimpleLexer lexer = new CymbolSimpleLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CymbolSimpleParser parser = new CymbolSimpleParser(tokens);
        ParseTree tree = parser.prog();

        System.out.println("语法错误数 = " + parser.getNumberOfSyntaxErrors());
        if (parser.getNumberOfSyntaxErrors() > 0) {
            System.out.println("存在语法错误，停止生成中间代码");
            return;
        }
        MyCymbolVisitor sem = new MyCymbolVisitor();
        sem.visit(tree);
        System.out.println("符号表 = " + sem.getEnv());

        IRGenVisitor ir = new IRGenVisitor();
        ir.visit(tree);

        System.out.println("===== LLVM IR =====");
        LLVM.LLVMDumpModule(ir.getModule());

        boolean ok = ir.dumpToFile(llPath);
        System.out.println("写入 " + llPath + " -> " + ok);
        java.util.List<String> cfgFiles = CFGDotPrinter.emitAll(ir.getModule(), "cfg");
        System.out.println("CFG DOT 生成 -> " + cfgFiles);

        if (ok) {
            String triple   = args.length > 3 ? args[3] : TargetEmitter.DEFAULT_TRIPLE;
            String features = args.length > 4 ? args[4] : TargetEmitter.DEFAULT_FEATURES;
            boolean tok = TargetEmitter.emit(ir.getModule(), targetBase, triple, features);
            System.out.println("目标代码生成 -> " + tok
                    + "（" + targetBase + ".s / " + targetBase + ".o，" + triple + " " + features + "）");
        }
    }
}