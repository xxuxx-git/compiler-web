package antlr;

import java.util.HashMap;
import java.util.Map;

public class HandWriteLexer {
    public static final char EOF = (char) -1;
    private static final Map<String, String> KEYWORDS = new HashMap<>();
    static {
        KEYWORDS.put("int",    "INT_KW");
        KEYWORDS.put("void",   "VOID_KW");
        KEYWORDS.put("if",     "IF");
        KEYWORDS.put("else",   "ELSE");
        KEYWORDS.put("return", "RETURN");
    }

    String input;
    char pchar;
    int p;
    int line = 1, col = 0;
    int tokenLine = 1, tokenCol = 0;

    public HandWriteLexer(String input) {
        this.input = (input == null) ? "" : input;
        this.p = 0;
        this.pchar = this.input.isEmpty() ? EOF : this.input.charAt(0);
    }

    public MyToken nextToken() {
        tokenLine = line;
        tokenCol = col;

        if (pchar == EOF) {
            return new MyToken("EOF", "");
        } else if (Character.isWhitespace(pchar)) {
            return WS();
        } else if (Character.isLetter(pchar) || pchar == '_') {
            return ID();
        } else if (Character.isDigit(pchar)) {
            return INT();
        } else if (pchar == '/') {
            // '/' 可能是注释，也可能是除号，必须先判注释
            if (peek(1) == '/') return LINE_COMMENT();
            if (peek(1) == '*') return peek(2) == '*' ? DOC_COMMENT() : BLOCK_COMMENT();
            return SYMBOL("DIV", 1);
        } else {
            switch (pchar) {
                case '=': return SYMBOL("ASSIGN", 1);
                case '+': return SYMBOL("ADD", 1);
                case '-': return SYMBOL("SUB", 1);
                case '*': return SYMBOL("MUL", 1);
                case '(': return SYMBOL("LPAREN", 1);
                case ')': return SYMBOL("RPAREN", 1);
                case '{': return SYMBOL("LBRACE", 1);
                case '}': return SYMBOL("RBRACE", 1);
                case ';': return SYMBOL("SEMI", 1);
                case ',': return SYMBOL("COMMA", 1);
                default:
                    MyToken t = new MyToken("UNKNOWN", Character.toString(pchar));
                    advance();
                    return t;
            }
        }
    }

    private char peek(int k) {
        int i = p + k;
        return (i < input.length()) ? input.charAt(i) : EOF;
    }

    public void advance() {
        if (pchar == EOF) return;
        if (pchar == '\n') { line++; col = 0; } else { col++; }
        this.p++;
        this.pchar = (this.p >= this.input.length()) ? EOF : input.charAt(this.p);
    }

    public MyToken WS() {
        StringBuilder stb = new StringBuilder();
        while (pchar != EOF && Character.isWhitespace(pchar)) {
            stb.append(pchar);
            advance();
        }
        return new MyToken("WS", stb.toString());   // text 必须保留，位置计算要用
    }

    private MyToken ID() {
        StringBuilder stb = new StringBuilder();
        while (pchar != EOF && (Character.isLetterOrDigit(pchar) || pchar == '_')) {
            stb.append(pchar);
            advance();
        }
        String text = stb.toString();
        String kw = KEYWORDS.get(text);
        return new MyToken(kw == null ? "ID" : kw, text);
    }

    private MyToken INT() {
        StringBuilder stb = new StringBuilder();
        while (pchar != EOF && Character.isDigit(pchar)) {
            stb.append(pchar);
            advance();
        }
        return new MyToken("INT", stb.toString());
    }

    private MyToken LINE_COMMENT() {
        StringBuilder stb = new StringBuilder();
        stb.append(pchar); advance();          // '/'
        stb.append(pchar); advance();          // '/'
        while (pchar != EOF && pchar != '\n' && pchar != '\r') {
            stb.append(pchar);
            advance();
        }
        return new MyToken("LINE_COMMENT", stb.toString());
    }

    private MyToken DOC_COMMENT()    { return COMMENT("DOC_COMMENT", 3); }    // "/**"
    private MyToken BLOCK_COMMENT()  { return COMMENT("BLOCK_COMMENT", 2); }  // "/*"

    private MyToken COMMENT(String type, int prefixLen) {
        StringBuilder stb = new StringBuilder();
        for (int i = 0; i < prefixLen && pchar != EOF; i++) {
            stb.append(pchar);
            advance();
        }
        while (pchar != EOF) {
            if (pchar == '*' && peek(1) == '/') {     // 遇到 "*/" 收尾
                stb.append("*/");
                advance();
                advance();
                break;
            }
            stb.append(pchar);
            advance();
        }
        return new MyToken(type, stb.toString());
    }

    private MyToken SYMBOL(String type, int len) {
        StringBuilder stb = new StringBuilder();
        for (int i = 0; i < len && pchar != EOF; i++) {
            stb.append(pchar);
            advance();
        }
        return new MyToken(type, stb.toString());
    }

    public int getTokenLine() { return tokenLine; }
    public int getTokenCol()  { return tokenCol; }
}
