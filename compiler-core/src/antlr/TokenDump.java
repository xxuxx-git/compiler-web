package antlr;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.antlr.v4.runtime.tree.Trees;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Token 流导出、词法补充检查（整数溢出、未闭合注释）与缩进语法树。 */
public final class TokenDump {

    private TokenDump() {}

    public static List<Map<String, Object>> tokens(List<Token> toks, Vocabulary vocab) {
        List<Map<String, Object>> r = new ArrayList<>();
        for (Token t : toks) {
            if (t.getType() == Token.EOF) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            String text = t.getText();
            m.put("type", vocab.getSymbolicName(t.getType()));
            m.put("text", text);
            m.put("channel", t.getChannel());
            m.put("line", t.getLine());
            m.put("column", t.getCharPositionInLine() + 1);
            r.add(m);
        }
        return r;
    }

    /** 整数字面量必须落在 int 范围内（解析动作里用 Integer.parseInt，溢出会抛异常）。 */
    public static void checkIntegers(List<Token> toks, List<Diag> diags) {
        for (Token t : toks) {
            if (t.getType() != CymbolSimpleLexer.INT) continue;
            String s = t.getText();
            boolean bad;
            try {
                Integer.parseInt(s);
                bad = false;
            } catch (NumberFormatException e) {
                bad = true;
            }
            if (bad) {
                int c = t.getCharPositionInLine() + 1;
                diags.add(Diag.error(Diag.LEX, "LEX_INT_OVERFLOW",
                        "整数字面量 " + s + " 超出 int 范围（最大 2147483647）",
                        t.getLine(), c, t.getLine(), c + s.length()));
            }
        }
    }

    /** ANTLR 的 '/*' .*? '*&#47;' 在注释未闭合时不报词法错误，这里补一遍检查并定位到起点。 */
    public static void checkComments(String s, List<Diag> out) {
        int line = 1, col = 1, i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            boolean next = i + 1 < n;
            if (c == '/' && next && s.charAt(i + 1) == '/') {
                while (i < n && s.charAt(i) != '\n') i++;
                continue;
            }
            if (c == '/' && next && s.charAt(i + 1) == '*') {
                int end = s.indexOf("*/", i + 2);
                if (end < 0) {
                    out.add(Diag.error(Diag.LEX, "LEX_UNCLOSED_COMMENT",
                            "多行注释未闭合，缺少 */", line, col, line, col + 2));
                    return;
                }
                for (int k = i; k < end + 2; k++) {
                    if (s.charAt(k) == '\n') { line++; col = 1; } else col++;
                }
                i = end + 2;
                continue;
            }
            if (c == '\n') { line++; col = 1; } else col++;
            i++;
        }
    }

    /** 缩进式语法树：规则节点显示规则名（带标签的显示标签名），叶子显示 TOKEN 'text'。 */
    public static String pretty(ParseTree tree, Parser parser) {
        StringBuilder sb = new StringBuilder();
        walk(tree, parser, 0, sb);
        return sb.toString();
    }

    private static void walk(ParseTree t, Parser p, int depth, StringBuilder sb) {
        sb.append("  ".repeat(depth));
        if (t instanceof TerminalNode tn) {
            Token tok = tn.getSymbol();
            String name = tok.getType() == Token.EOF ? "EOF"
                    : p.getVocabulary().getSymbolicName(tok.getType());
            sb.append(name).append(" '").append(tok.getText().replace("\n", "\\n")).append("'\n");
            return;
        }
        sb.append(Trees.getNodeText(t, p)).append('\n');
        for (int i = 0; i < t.getChildCount(); i++) walk(t.getChild(i), p, depth + 1, sb);
    }
}
