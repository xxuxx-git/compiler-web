package antlr;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** 单独生成函数调用图：java antlr.Callgraph &lt;源文件&gt; &lt;输出.dot&gt;（路径均由参数传入）。 */
public class Callgraph {
    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("用法: antlr.Callgraph <input.txt> <output.dot>");
            System.exit(64);
        }
        String src = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
        CymbolSimpleLexer lexer = new CymbolSimpleLexer(CharStreams.fromString(src));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CymbolSimpleParser parser = new CymbolSimpleParser(tokens);
        ParseTree tree = parser.prog();
        CallGraphListener listener = new CallGraphListener();
        new ParseTreeWalker().walk(listener, tree);
        Files.writeString(Path.of(args[1]), listener.graph.toDot(), StandardCharsets.UTF_8);
    }
}
