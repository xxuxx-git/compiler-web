package antlr;

import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.llvm.LLVM.LLVMBasicBlockRef;
import org.bytedeco.llvm.LLVM.LLVMModuleRef;
import org.bytedeco.llvm.LLVM.LLVMValueRef;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.bytedeco.llvm.global.LLVM.*;

/**
 * 为 LLVM 模块中的每个函数生成控制流图（CFG）的 Graphviz DOT 文件。
 * 每个函数一个文件：<outDir>/<函数名>.dot
 *
 * 遍历方式：函数 -> 基本块（BasicBlock）-> 终结指令（br / condbr / ret）的后继块 -> 画有向边。
 * 节点标签里带上该基本块的所有 LLVM 指令。
 */
public class CFGDotPrinter {

    /** 生成模块里所有函数的 CFG dot，返回写出的文件路径列表 */
    public static List<String> emitAll(LLVMModuleRef module, String outDir) {
        List<String> written = new ArrayList<>();
        Path dir = Paths.get(outDir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            System.err.println("[CFG] 创建目录失败: " + outDir + " " + e.getMessage());
            return written;
        }

        for (LLVMValueRef fn = LLVMGetFirstFunction(module);
             fn != null && !fn.isNull();
             fn = LLVMGetNextFunction(fn)) {

            // 只处理有函数体的函数（没有基本块的是 declare 声明）
            if (LLVMCountBasicBlocks(fn) == 0) continue;

            String fname = LLVMGetValueName(fn).getString();
            String dot = buildFunctionDot(fn, fname);
            Path out = dir.resolve(fname + ".dot");
            try {
                Files.writeString(out, dot, StandardCharsets.UTF_8);
                written.add(out.toString());
            } catch (IOException e) {
                System.err.println("[CFG] 写入失败: " + out + " " + e.getMessage());
            }
        }
        return written;
    }

    /** 生成单个函数的 CFG dot 文本 */
    private static String buildFunctionDot(LLVMValueRef fn, String fname) {
        List<LLVMBasicBlockRef> blocks = new ArrayList<>();
        for (LLVMBasicBlockRef bb = LLVMGetFirstBasicBlock(fn);
             bb != null && !bb.isNull();
             bb = LLVMGetNextBasicBlock(bb)) {
            blocks.add(bb);
        }

        // 用地址做 key，把基本块映射到 dot 节点 id：bb0、bb1、...
        Map<Long, String> idOf = new HashMap<>();
        for (int i = 0; i < blocks.size(); i++) {
            idOf.put(blocks.get(i).address(), "bb" + i);
        }

        LLVMBasicBlockRef entry = LLVMGetEntryBasicBlock(fn);

        StringBuilder sb = new StringBuilder();
        sb.append("digraph \"").append(esc(fname)).append("\" {\n");
        sb.append("  rankdir=TB;\n");
        sb.append("  node [shape=box, style=filled, fontname=\"Consolas\", fontsize=10];\n");
        sb.append("  edge [fontname=\"Consolas\", fontsize=9];\n\n");

        // 1) 节点：每个基本块一个节点，label 里列出块名 + 全部指令
        for (int i = 0; i < blocks.size(); i++) {
            LLVMBasicBlockRef bb = blocks.get(i);
            String bname = LLVMGetBasicBlockName(bb).getString();
            if (bname == null || bname.isEmpty()) bname = "bb" + i;

            StringBuilder text = new StringBuilder();
            text.append(bname).append(":");

            for (LLVMValueRef inst = LLVMGetFirstInstruction(bb);
                 inst != null && !inst.isNull();
                 inst = LLVMGetNextInstruction(inst)) {
                BytePointer s = LLVMPrintValueToString(inst);
                String line = s.getString().trim().replace("\r", "");
                LLVMDisposeMessage(s);
                text.append("\n  ").append(line);
            }

            boolean isEntry = entry != null && !entry.isNull() && bb.address() == entry.address();
            String fill = isEntry ? "#DCE9FF" : "#FFFFFF";
            sb.append("  ").append(idOf.get(bb.address()))
              .append(" [label=\"").append(escLabel(text.toString())).append("\", fillcolor=\"").append(fill).append("\"];\n");
        }

        // 2) 边：看每个基本块终结指令的后继（无条件 br 1 个，条件 br 2 个，ret 0 个）
        sb.append("\n");
        for (LLVMBasicBlockRef bb : blocks) {
            String from = idOf.get(bb.address());
            LLVMValueRef term = LLVMGetBasicBlockTerminator(bb);
            if (term == null || term.isNull()) continue;

            int n = LLVMGetNumSuccessors(term);
            for (int j = 0; j < n; j++) {
                LLVMBasicBlockRef succ = LLVMGetSuccessor(term, j);
                String to = idOf.get(succ.address());
                if (to == null) continue;
                sb.append("  ").append(from).append(" -> ").append(to);
                if (n == 2) {
                    // 条件分支：第一条边是条件为真，第二条为假
                    sb.append(j == 0 ? " [label=\"T\"]" : " [label=\"F\"]");
                }
                sb.append(";\n");
            }
        }

        sb.append("}\n");
        return sb.toString();
    }

    /** 文本做普通转义（用于 digraph 名字） */
    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /** DOT label 转义：反斜杠、引号要转义，换行用 \l（左对齐换行） */
    private static String escLabel(String s) {
        StringBuilder r = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') r.append("\\\\");
            else if (c == '"') r.append("\\\"");
            else if (c == '\n') r.append("\\l");
            else if (c == '{' || c == '}' || c == '<' || c == '>' || c == '|') r.append(c);
            else r.append(c);
        }
        r.append("\\l");
        return r.toString();
    }
}