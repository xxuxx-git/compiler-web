package antlr;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.Set;

/**
 * 语义检查（符号表 + 作用域链 + 函数签名 + 返回值检查）。
 *
 * 为什么需要它：IRGenVisitor 对非法程序（实参个数不符、void 函数当值用等）会让 LLVM 原生库
 * 构造出非法指令，轻则 verifier 报错，重则本地崩溃。这里在生成 IR 前把这些问题变成带行列的诊断。
 *
 * 返回值约定：表达式返回 "int" / "void"；返回 null 表示类型未知（已报过错，抑制级联错误）。
 */
public class SemanticChecker extends CymbolSimpleBaseVisitor<String> {

    private static final String INT = "int";
    private static final String VOID = "void";

    private static final class Sig {
        final String name;
        final String ret;
        final List<String> params;
        final Token idTok;

        Sig(String name, String ret, List<String> params, Token idTok) {
            this.name = name;
            this.ret = ret;
            this.params = params;
            this.idTok = idTok;
        }

        int arity() {
            return params.size();
        }

        String signature() {
            StringBuilder sb = new StringBuilder(ret).append(' ').append(name).append('(');
            for (int i = 0; i < params.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append("int ").append(params.get(i));
            }
            return sb.append(')').toString();
        }
    }

    private final List<Diag> diags;
    private final Map<String, Sig> funcs = new LinkedHashMap<>();
    private final Set<String> ignoredGlobals = new HashSet<>();
    private final Deque<Set<String>> scopes = new ArrayDeque<>();
    private final Set<String> reportedUndeclared = new HashSet<>();
    private final List<Map<String, Object>> symbols = new ArrayList<>();

    private String curFn = null;
    private String curRet = null;

    public SemanticChecker(List<Diag> diags) {
        this.diags = diags;
    }

    /** 供“语义”页展示的符号表（函数、参数、变量，按声明顺序）。 */
    public List<Map<String, Object>> symbols() {
        return symbols;
    }

    // ------------------------------------------------------------------ 位置与诊断

    private static int col(Token t) {
        return t.getCharPositionInLine() + 1;
    }

    private static int endCol(Token t) {
        String text = t.getText();
        return col(t) + (text == null ? 1 : Math.max(1, text.length()));
    }

    private void err(String code, String msg, Token t) {
        diags.add(Diag.error(Diag.SEMANTIC, code, msg, t.getLine(), col(t), t.getLine(), endCol(t)));
    }

    private void warn(String code, String msg, Token t) {
        diags.add(Diag.warning(Diag.SEMANTIC, code, msg, t.getLine(), col(t), t.getLine(), endCol(t)));
    }

    private static Token startOf(ParserRuleContext c) {
        return c.getStart();
    }

    // ------------------------------------------------------------------ 作用域

    private boolean isDeclared(String name) {
        for (Set<String> s : scopes) {
            if (s.contains(name)) return true;
        }
        return false;
    }

    private void declare(String name, Token tok, String kind) {
        Set<String> cur = scopes.peek();
        if (cur == null) return;
        if (!cur.add(name)) {
            err("SEM_DUP_VAR", "变量 '" + name + "' 在同一作用域内重复定义", tok);
            return;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("kind", kind);
        m.put("type", INT);
        m.put("scope", curFn == null ? "global" : curFn);
        m.put("line", tok.getLine());
        m.put("column", col(tok));
        symbols.add(m);
    }

    // ------------------------------------------------------------------ 程序与函数

    @Override
    public String visitProg(CymbolSimpleParser.ProgContext ctx) {
        for (CymbolSimpleParser.FuncDefContext f : ctx.funcDef()) {
            declareFunction(f);
        }
        for (ParseTree c : ctx.children) {
            if (c instanceof CymbolSimpleParser.DeclContext d) {
                globalDecl(d);
            } else if (c instanceof CymbolSimpleParser.FuncDefContext f) {
                checkFunction(f);
            }
        }
        return null;
    }

    private static List<String> paramNames(CymbolSimpleParser.FuncDefContext ctx) {
        List<String> r = new ArrayList<>();
        if (ctx.params() != null) {
            for (CymbolSimpleParser.ParamContext p : ctx.params().param()) {
                r.add(p.ID() == null ? "?" : p.ID().getText());
            }
        }
        return r;
    }

    private void declareFunction(CymbolSimpleParser.FuncDefContext ctx) {
        if (ctx.ID() == null || ctx.retType() == null) return;
        String name = ctx.ID().getText();
        Token tok = ctx.ID().getSymbol();
        Sig prev = funcs.get(name);
        if (prev != null) {
            err("SEM_DUP_FUNC", "函数 '" + name + "' 重复定义（首次定义在第 " + prev.idTok.getLine() + " 行）", tok);
            return;
        }
        Sig sig = new Sig(name, ctx.retType().getText(), paramNames(ctx), tok);
        funcs.put(name, sig);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("kind", "function");
        m.put("type", sig.ret);
        m.put("scope", "global");
        m.put("line", tok.getLine());
        m.put("column", col(tok));
        m.put("signature", sig.signature());
        symbols.add(m);
    }

    private void globalDecl(CymbolSimpleParser.DeclContext d) {
        if (d.ID() == null) return;
        String name = d.ID().getText();
        ignoredGlobals.add(name);
        warn("SEM_GLOBAL_IGNORED",
                "全局变量 '" + name + "' 不会生成 IR；函数内引用它会报“未声明”，请改用局部变量",
                d.ID().getSymbol());
    }

    private void checkFunction(CymbolSimpleParser.FuncDefContext ctx) {
        if (ctx.ID() == null || ctx.retType() == null || ctx.block() == null) return;
        String name = ctx.ID().getText();
        curFn = name;
        curRet = ctx.retType().getText();
        reportedUndeclared.clear();
        scopes.push(new HashSet<>());

        if (ctx.params() != null) {
            for (CymbolSimpleParser.ParamContext p : ctx.params().param()) {
                if (p.ID() != null) declare(p.ID().getText(), p.ID().getSymbol(), "param");
            }
        }
        // 函数体与参数同处最外层作用域，因此不再额外压栈
        for (CymbolSimpleParser.StatContext s : ctx.block().stat()) {
            visit(s);
        }
        scopes.pop();

        if (INT.equals(curRet) && !blockAlwaysReturns(ctx.block())) {
            warn("SEM_MISSING_RETURN",
                    "int 函数 '" + name + "' 并非所有路径都有 return，缺失时隐式返回最后一个表达式语句的值（没有则为 0）",
                    ctx.ID().getSymbol());
        }
        curFn = null;
        curRet = null;
    }

    private boolean blockAlwaysReturns(CymbolSimpleParser.BlockContext b) {
        for (CymbolSimpleParser.StatContext s : b.stat()) {
            if (alwaysReturns(s)) return true;
        }
        return false;
    }

    private boolean alwaysReturns(CymbolSimpleParser.StatContext s) {
        if (s instanceof CymbolSimpleParser.ReturnStatContext) return true;
        if (s instanceof CymbolSimpleParser.BlockStatContext b) return blockAlwaysReturns(b.block());
        if (s instanceof CymbolSimpleParser.IfStatContext i) {
            return i.stat().size() == 2 && alwaysReturns(i.stat(0)) && alwaysReturns(i.stat(1));
        }
        return false;
    }

    // ------------------------------------------------------------------ 语句

    @Override
    public String visitBlock(CymbolSimpleParser.BlockContext ctx) {
        scopes.push(new HashSet<>());
        for (CymbolSimpleParser.StatContext s : ctx.stat()) {
            visit(s);
        }
        scopes.pop();
        return null;
    }

    @Override
    public String visitBlockStat(CymbolSimpleParser.BlockStatContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public String visitDeclStat(CymbolSimpleParser.DeclStatContext ctx) {
        return visit(ctx.decl());
    }

    @Override
    public String visitDecl(CymbolSimpleParser.DeclContext ctx) {
        if (ctx.ID() == null) return null;
        if (ctx.expr() != null) {
            requireValue(visit(ctx.expr()), ctx.expr());
        }
        declare(ctx.ID().getText(), ctx.ID().getSymbol(), "variable");
        return null;
    }

    @Override
    public String visitAssignStat(CymbolSimpleParser.AssignStatContext ctx) {
        if (ctx.ID() == null || ctx.expr() == null) return null;
        requireValue(visit(ctx.expr()), ctx.expr());
        String name = ctx.ID().getText();
        if (!isDeclared(name)) {
            if (ignoredGlobals.contains(name)) {
                err("SEM_UNDECLARED_VAR", globalHint(name), ctx.ID().getSymbol());
                return null;
            }
            warn("SEM_IMPLICIT_DECL", "变量 '" + name + "' 未声明，赋值时被隐式定义为 int",
                    ctx.ID().getSymbol());
            declare(name, ctx.ID().getSymbol(), "variable");
        }
        return null;
    }

    @Override
    public String visitCallStat(CymbolSimpleParser.CallStatContext ctx) {
        if (ctx.ID() != null) checkCall(ctx.ID().getSymbol(), ctx.args());
        return null;
    }

    @Override
    public String visitIfStat(CymbolSimpleParser.IfStatContext ctx) {
        if (ctx.expr() != null) requireValue(visit(ctx.expr()), ctx.expr());
        // 分支体若不是 block 则不新开作用域（与 IRGenVisitor 保持一致）
        for (CymbolSimpleParser.StatContext s : ctx.stat()) {
            visit(s);
        }
        return null;
    }

    @Override
    public String visitReturnStat(CymbolSimpleParser.ReturnStatContext ctx) {
        if (curRet == null) return null;
        Token retTok = ctx.getStart();
        if (ctx.expr() != null) {
            String t = visit(ctx.expr());
            if (VOID.equals(curRet)) {
                err("SEM_VOID_RETURN_VALUE", "void 函数 '" + curFn + "' 不能返回值", retTok);
            } else {
                requireValue(t, ctx.expr());
            }
        } else if (INT.equals(curRet)) {
            warn("SEM_RETURN_NO_VALUE", "int 函数 '" + curFn + "' 的 return 没有返回值，将返回 0", retTok);
        }
        return null;
    }

    @Override
    public String visitExprStat(CymbolSimpleParser.ExprStatContext ctx) {
        if (ctx.expr() != null) visit(ctx.expr());
        return null;
    }

    // ------------------------------------------------------------------ 表达式

    @Override
    public String visitIntLit(CymbolSimpleParser.IntLitContext ctx) {
        return INT;
    }

    @Override
    public String visitParenExpr(CymbolSimpleParser.ParenExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public String visitVarRef(CymbolSimpleParser.VarRefContext ctx) {
        String name = ctx.ID().getText();
        if (isDeclared(name)) return INT;
        if (reportedUndeclared.add(name)) {
            Token t = ctx.ID().getSymbol();
            err("SEM_UNDECLARED_VAR", ignoredGlobals.contains(name) ? globalHint(name)
                    : "未声明的变量 '" + name + "'", t);
        }
        return null;
    }

    private static String globalHint(String name) {
        return "变量 '" + name + "' 是全局变量，当前编译器不为全局变量生成 IR，请改为局部变量";
    }

    @Override
    public String visitAddSub(CymbolSimpleParser.AddSubContext ctx) {
        requireValue(visit(ctx.expr(0)), ctx.expr(0));
        requireValue(visit(ctx.expr(1)), ctx.expr(1));
        return INT;
    }

    @Override
    public String visitMulDil(CymbolSimpleParser.MulDilContext ctx) {
        requireValue(visit(ctx.expr(0)), ctx.expr(0));
        requireValue(visit(ctx.expr(1)), ctx.expr(1));
        if (ctx.DIV() != null && isLiteralZero(ctx.expr(1))) {
            warn("SEM_DIV_BY_ZERO", "除数为字面量 0", startOf(ctx.expr(1)));
        }
        return INT;
    }

    private static boolean isLiteralZero(CymbolSimpleParser.ExprContext e) {
        while (e instanceof CymbolSimpleParser.ParenExprContext p) e = p.expr();
        return e instanceof CymbolSimpleParser.IntLitContext lit && lit.INT().getText().matches("0+");
    }

    @Override
    public String visitCallExpr(CymbolSimpleParser.CallExprContext ctx) {
        return ctx.ID() == null ? null : checkCall(ctx.ID().getSymbol(), ctx.args());
    }

    /** 作为“值”使用的表达式不能是 void。 */
    private void requireValue(String type, ParserRuleContext at) {
        if (VOID.equals(type)) {
            err("SEM_VOID_VALUE", "void 函数的调用不产生值，不能参与运算、赋值或作为实参", startOf(at));
        }
    }

    private String checkCall(Token idTok, CymbolSimpleParser.ArgsContext args) {
        String name = idTok.getText();
        List<CymbolSimpleParser.ExprContext> argList =
                args == null ? List.of() : args.expr();

        List<String> types = new ArrayList<>();
        for (CymbolSimpleParser.ExprContext e : argList) {
            String t = visit(e);
            requireValue(t, e);
            types.add(t);
        }

        Sig sig = funcs.get(name);
        if (sig == null) {
            err("SEM_UNDEFINED_FUNC", "未定义的函数 '" + name + "'", idTok);
            return null;
        }
        if (sig.arity() != argList.size()) {
            err("SEM_ARG_COUNT", "函数 '" + name + "' 需要 " + sig.arity() + " 个参数，实际传入 "
                    + argList.size() + " 个（" + sig.signature() + "）", idTok);
        }
        return sig.ret;
    }
}
