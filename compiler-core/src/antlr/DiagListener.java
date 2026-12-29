package antlr;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 替换 ANTLR 默认的 ConsoleErrorListener：把词法/语法错误收集成结构化诊断，
 * 并把 ANTLR 的英文消息翻译成中文。
 */
public class DiagListener extends BaseErrorListener {

    public static final int MAX_ERRORS = 50;

    private final String phase;
    private final List<Diag> sink;
    private int count = 0;

    public DiagListener(String phase, List<Diag> sink) {
        this.phase = phase;
        this.sink = sink;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg, RecognitionException e) {
        count++;
        if (count > MAX_ERRORS) {
            if (count == MAX_ERRORS + 1) {
                sink.add(Diag.warning(phase, "TOO_MANY_ERRORS",
                        "错误数量过多，仅显示前 " + MAX_ERRORS + " 条", 0, 0, 0, 0));
            }
            return;
        }

        int column = charPositionInLine + 1;
        int endLine = line;
        int endColumn = column;

        if (Diag.LEX.equals(phase)) {
            String text = lexerErrorText(msg);
            int len = Math.max(1, text.codePointCount(0, text.length()));
            endColumn = column + len;
            String shown = text.length() > 20 ? text.substring(0, 20) + "…" : text;
            sink.add(Diag.error(phase, "LEX_ILLEGAL_CHAR", "非法字符 '" + escape(shown) + "'，词法规约无法识别",
                    line, column, endLine, endColumn));
            return;
        }

        if (offendingSymbol instanceof Token t) {
            String text = t.getText();
            if (t.getType() != Token.EOF && text != null && text.indexOf('\n') < 0) {
                endColumn = column + text.length();
            }
        }
        String vocabMsg = translate(msg);
        sink.add(Diag.error(phase, "SYNTAX_ERROR", vocabMsg, line, column, endLine, endColumn));
    }

    private static final Pattern LEX_ERR = Pattern.compile("^token recognition error at: '(.*)'$", Pattern.DOTALL);
    private static final Pattern MISSING = Pattern.compile("^missing (.+?) at (.+)$", Pattern.DOTALL);
    private static final Pattern EXTRANEOUS = Pattern.compile("^extraneous input (.+?) expecting (.+)$", Pattern.DOTALL);
    private static final Pattern MISMATCHED = Pattern.compile("^mismatched input (.+?) expecting (.+)$", Pattern.DOTALL);
    private static final Pattern NO_VIABLE = Pattern.compile("^no viable alternative at input (.+)$", Pattern.DOTALL);

    private static String lexerErrorText(String msg) {
        Matcher m = LEX_ERR.matcher(msg);
        return m.matches() ? m.group(1) : msg;
    }

    static String translate(String msg) {
        Matcher m;
        if ((m = MISSING.matcher(msg)).matches()) {
            return "缺少 " + names(m.group(1)) + "，出现在 " + names(m.group(2)) + " 附近";
        }
        if ((m = EXTRANEOUS.matcher(msg)).matches()) {
            return "多余的输入 " + names(m.group(1)) + "，此处期望 " + names(m.group(2));
        }
        if ((m = MISMATCHED.matcher(msg)).matches()) {
            return "遇到意外的 " + names(m.group(1)) + "，此处期望 " + names(m.group(2));
        }
        if ((m = NO_VIABLE.matcher(msg)).matches()) {
            return "无法按语法规约解析这段输入：" + names(m.group(1));
        }
        return msg;
    }

    /** 把 ANTLR 的符号名换成读者能懂的词。 */
    private static String names(String s) {
        return s.replace("<EOF>", "文件结尾")
                .replaceAll("(?<!')\\bID\\b(?!')", "标识符")
                .replaceAll("(?<!')\\bINT\\b(?!')", "整数");
    }

    private static String escape(String s) {
        return s.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
