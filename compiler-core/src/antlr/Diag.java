package antlr;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一诊断模型（词法 / 语法 / 语义 / IR / 目标代码 / 系统）。
 * 行列均为 1 起始，和编辑器（Monaco）保持一致；未知位置用 0 表示，序列化时省略。
 */
public final class Diag {

    public static final String ERROR = "error";
    public static final String WARNING = "warning";

    public static final String LEX = "lex";
    public static final String SYNTAX = "syntax";
    public static final String SEMANTIC = "semantic";
    public static final String IR = "ir";
    public static final String TARGET = "target";
    public static final String SYSTEM = "system";

    public final String severity;
    public final String phase;
    public final String code;
    public final String message;
    public final int line;
    public final int column;
    public final int endLine;
    public final int endColumn;

    public Diag(String severity, String phase, String code, String message,
                int line, int column, int endLine, int endColumn) {
        this.severity = severity;
        this.phase = phase;
        this.code = code;
        this.message = message;
        this.line = line;
        this.column = column;
        this.endLine = endLine;
        this.endColumn = endColumn;
    }

    public static Diag error(String phase, String code, String message, int line, int column, int endLine, int endColumn) {
        return new Diag(ERROR, phase, code, message, line, column, endLine, endColumn);
    }

    public static Diag warning(String phase, String code, String message, int line, int column, int endLine, int endColumn) {
        return new Diag(WARNING, phase, code, message, line, column, endLine, endColumn);
    }

    /** 无位置信息的诊断（系统错误、IR 校验失败等）。 */
    public static Diag error(String phase, String code, String message) {
        return new Diag(ERROR, phase, code, message, 0, 0, 0, 0);
    }

    public boolean isError() {
        return ERROR.equals(severity);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("severity", severity);
        m.put("phase", phase);
        m.put("code", code);
        if (line > 0) {
            m.put("line", line);
            m.put("column", column);
            if (endLine > 0) {
                m.put("endLine", endLine);
                m.put("endColumn", endColumn);
            }
        }
        m.put("message", message);
        return m;
    }
}
