package antlr;

import java.util.*;

public class MyCymbolVisitor extends CymbolSimpleBaseVisitor<Integer> {

    final Map<String, Integer> env = new LinkedHashMap<>();

    public Map<String, Integer> getEnv() {
        return env;
    }

    @Override
    public Integer visitDecl(CymbolSimpleParser.DeclContext ctx) {
        String name = ctx.ID().getText();
        int v = (ctx.expr() != null) ? visit(ctx.expr()) : 0;
        env.put(name, v);
        System.out.println("定义 " + name + " = " + v);
        return v;
    }

    @Override
    public Integer visitDeclStat(CymbolSimpleParser.DeclStatContext ctx) {
        return visit(ctx.decl());
    }

    @Override
    public Integer visitAssignStat(CymbolSimpleParser.AssignStatContext ctx) {
        String name = ctx.ID().getText();
        int v = visit(ctx.expr());
        if (!env.containsKey(name)) System.out.println("未声明的变量 " + name);
        env.put(name, v);
        System.out.println("赋值 " + name + " = " + v);
        return v;
    }

    @Override
    public Integer visitIntLit(CymbolSimpleParser.IntLitContext ctx) {
        return Integer.parseInt(ctx.INT().getText());
    }

    @Override
    public Integer visitVarRef(CymbolSimpleParser.VarRefContext ctx) {
        String name = ctx.ID().getText();
        if (!env.containsKey(name)) {
            System.out.println("未声明的变量 " + name);
            return 0;
        }
        return env.get(name);
    }

    @Override
    public Integer visitMulDil(CymbolSimpleParser.MulDilContext ctx) {
        int l = visit(ctx.expr(0));
        int r = visit(ctx.expr(1));
        String op = ctx.getChild(1).getText();
        if (op.equals("/") && r == 0) {
            System.out.println("除数为 0");
            return 0;
        }
        return op.equals("*") ? l * r : l / r;
    }

    @Override
    public Integer visitAddSub(CymbolSimpleParser.AddSubContext ctx) {
        int l = visit(ctx.expr(0));
        int r = visit(ctx.expr(1));
        return ctx.getChild(1).getText().equals("+") ? l + r : l - r;
    }

    @Override
    public Integer visitParenExpr(CymbolSimpleParser.ParenExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Integer visitCallExpr(CymbolSimpleParser.CallExprContext ctx) {
        visitChildren(ctx);
        return 0;
    }

    @Override
    public Integer visitBlock(CymbolSimpleParser.BlockContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Integer visitFuncDef(CymbolSimpleParser.FuncDefContext ctx) {
        System.out.println(ctx.ID().getText());
        return visitChildren(ctx);
    }
}
