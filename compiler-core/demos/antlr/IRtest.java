package antlr;


import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.bytedeco.llvm.global.LLVM;

import java.nio.file.Files;
import java.nio.file.Paths;

public class IRtest {

    public static void main(String[] args) throws Exception {
        String srcPath = args.length > 0 ? args[0] : "src/antlr/functioncall.txt";
        String llPath = args.length > 1 ? args[1] : "out.ll";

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
        LLVM.LLVMDumpModule(ir.getModule());

        boolean ok = ir.dumpToFile(llPath);
        System.out.println("写入 " + llPath + " -> " + ok);
    }
}
