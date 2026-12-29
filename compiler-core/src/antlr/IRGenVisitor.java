package antlr;

import org.antlr.v4.runtime.tree.ParseTree;
import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.javacpp.PointerPointer;
import org.bytedeco.llvm.LLVM.*;
import static org.bytedeco.llvm.global.LLVM.*;

import java.util.*;

public class IRGenVisitor extends CymbolSimpleBaseVisitor<LLVMValueRef> {

    private LLVMModuleRef module;
    private LLVMBuilderRef builder;

    private final LLVMTypeRef intType = LLVMInt32Type();
    private final Map<String, LLVMValueRef> locals = new LinkedHashMap<>();

    private LLVMValueRef curFunction;
    private LLVMBasicBlockRef curBlock;
    private String curRetType;
    private LLVMValueRef lastValue;


    public LLVMModuleRef getModule() {
        return module;
    }

    public boolean dumpToFile(String path) {
        BytePointer err = new BytePointer();
        int rc = LLVMPrintModuleToFile(module, path, err);
        if (rc != 0) {
            System.err.println("[IR] 写文件失败: " + err.getString());
        }
        return rc == 0;
    }

    @Override
    public LLVMValueRef visitProg(CymbolSimpleParser.ProgContext ctx) {
        if (module == null) {
            module = LLVMModuleCreateWithName("test");
            builder = LLVMCreateBuilder();
        }

        for (ParseTree child : ctx.children) {
            if (child instanceof CymbolSimpleParser.FuncDefContext) {
                declareFunction((CymbolSimpleParser.FuncDefContext) child);
            }
        }

        for (ParseTree child : ctx.children) {
            if (child instanceof CymbolSimpleParser.FuncDefContext) {
                visit(child);
            } else if (child instanceof CymbolSimpleParser.DeclContext) {
                System.err.println("[IR 警告] 忽略全局变量声明: " + child.getText());
            }
        }
        return null;
    }
    private boolean isVoid(String typeText) {
        return "void".equals(typeText);
    }

    private LLVMValueRef declareFunction(CymbolSimpleParser.FuncDefContext ctx) {
        String name = ctx.ID().getText();
        LLVMValueRef existing = LLVMGetNamedFunction(module, name);
        if (existing != null) return existing;

        LLVMTypeRef retType = isVoid(ctx.retType().getText()) ? LLVMVoidType() : intType;

        List<CymbolSimpleParser.ParamContext> ps =
                ctx.params() == null ? Collections.emptyList() : ctx.params().param();
        PointerPointer<LLVMTypeRef> paramTypes = new PointerPointer<>(Math.max(ps.size(), 0));
        for (int i = 0; i < ps.size(); i++) {
            paramTypes.put(i, intType);          // 参数只有 int
        }

        LLVMTypeRef fnType = LLVMFunctionType(retType, paramTypes, ps.size(), 0);
        return LLVMAddFunction(module, name, fnType);
    }

    @Override
    public LLVMValueRef visitFuncDef(CymbolSimpleParser.FuncDefContext ctx) {
        String name = ctx.ID().getText();
        LLVMValueRef fn = LLVMGetNamedFunction(module, name);
        if (fn == null) fn = declareFunction(ctx);

        curFunction = fn;
        curRetType = ctx.retType().getText();
        locals.clear();                           // 进入新函数：清空局部变量表
        lastValue = null;

        curBlock = LLVMAppendBasicBlock(fn, "entry");
        LLVMPositionBuilderAtEnd(builder, curBlock);

        if (ctx.params() != null) {
            int idx = 0;
            for (CymbolSimpleParser.ParamContext p : ctx.params().param()) {
                String pname = p.ID().getText();
                LLVMValueRef arg = LLVMGetParam(fn, idx++);
                LLVMValueRef slot = LLVMBuildAlloca(builder, intType, pname);
                LLVMBuildStore(builder, arg, slot);
                locals.put(pname, slot);
            }
        }

        visit(ctx.block());

        if (LLVMGetBasicBlockTerminator(curBlock) == null) {
            if (isVoid(curRetType)) {
                LLVMBuildRetVoid(builder);
            } else if (lastValue != null) {
                LLVMBuildRet(builder, lastValue);
            } else {
                LLVMBuildRet(builder, LLVMConstInt(intType, 0, 0));
            }
        }

        curFunction = null;
        return fn;
    }

    private boolean blockTerminated() {
        return curBlock != null && LLVMGetBasicBlockTerminator(curBlock) != null;
    }

    @Override
    public LLVMValueRef visitBlock(CymbolSimpleParser.BlockContext ctx) {
        for (CymbolSimpleParser.StatContext s : ctx.stat()) {
            if (blockTerminated()) break;
            visit(s);
        }
        return null;
    }

    @Override
    public LLVMValueRef visitBlockStat(CymbolSimpleParser.BlockStatContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public LLVMValueRef visitDeclStat(CymbolSimpleParser.DeclStatContext ctx) {
        return visit(ctx.decl());
    }

    @Override
    public LLVMValueRef visitEmptyStat(CymbolSimpleParser.EmptyStatContext ctx) {
        return null;
    }

    @Override
    public LLVMValueRef visitDecl(CymbolSimpleParser.DeclContext ctx) {
        if (blockTerminated()) return null;
        String name = ctx.ID().getText();
        LLVMValueRef slot = LLVMBuildAlloca(builder, intType, name);
        locals.put(name, slot);
        if (ctx.expr() != null) {
            LLVMValueRef v = visit(ctx.expr());
            if (v != null) LLVMBuildStore(builder, v, slot);
        } else {
            LLVMBuildStore(builder, LLVMConstInt(intType, 0, 0), slot);
        }
        return slot;
    }

    @Override
    public LLVMValueRef visitAssignStat(CymbolSimpleParser.AssignStatContext ctx) {
        if (blockTerminated()) return null;
        String name = ctx.ID().getText();
        LLVMValueRef v = visit(ctx.expr());

        LLVMValueRef slot = locals.get(name);
        if (slot == null) {
            slot = LLVMBuildAlloca(builder, intType, name);
            locals.put(name, slot);
        }
        LLVMBuildStore(builder, v, slot);
        return v;
    }

    @Override
    public LLVMValueRef visitReturnStat(CymbolSimpleParser.ReturnStatContext ctx) {
        if (blockTerminated()) return null;
        if (ctx.expr() != null) {
            LLVMValueRef v = visit(ctx.expr());
            if (isVoid(curRetType)) {
                LLVMBuildRetVoid(builder);
            } else {
                LLVMBuildRet(builder, v);
            }
        } else {
            if (isVoid(curRetType)) {
                LLVMBuildRetVoid(builder);
            } else {
                LLVMBuildRet(builder, LLVMConstInt(intType, 0, 0));
            }
        }
        return null;
    }

    @Override
    public LLVMValueRef visitIfStat(CymbolSimpleParser.IfStatContext ctx) {
        if (blockTerminated()) return null;

        LLVMValueRef cond = visit(ctx.expr());
        LLVMValueRef cmp = LLVMBuildICmp(builder, LLVMIntNE, cond,
                LLVMConstInt(intType, 0, 0), "ifcond");

        LLVMBasicBlockRef thenBB = LLVMAppendBasicBlock(curFunction, "then");
        LLVMBasicBlockRef elseBB = LLVMAppendBasicBlock(curFunction, "else");
        LLVMBasicBlockRef mergeBB = LLVMAppendBasicBlock(curFunction, "ifmerge");

        LLVMBuildCondBr(builder, cmp, thenBB, elseBB);

        LLVMPositionBuilderAtEnd(builder, thenBB);
        curBlock = thenBB;
        visit(ctx.stat(0));
        if (!blockTerminated()) LLVMBuildBr(builder, mergeBB);

        LLVMPositionBuilderAtEnd(builder, elseBB);
        curBlock = elseBB;
        if (ctx.stat().size() > 1) {
            visit(ctx.stat(1));
        }
        if (!blockTerminated()) LLVMBuildBr(builder, mergeBB);
        LLVMPositionBuilderAtEnd(builder, mergeBB);
        curBlock = mergeBB;
        return null;
    }

    @Override
    public LLVMValueRef visitCallStat(CymbolSimpleParser.CallStatContext ctx) {
        if (blockTerminated()) return null;
        buildCall(ctx.ID().getText(), ctx.args());
        return null;
    }
    @Override
    public LLVMValueRef visitExprStat(CymbolSimpleParser.ExprStatContext ctx) {
        if (blockTerminated()) return null;
        lastValue = visit(ctx.expr());
        return lastValue;
    }


    @Override
    public LLVMValueRef visitIntLit(CymbolSimpleParser.IntLitContext ctx) {
        long v = Long.parseLong(ctx.INT().getText());
        return LLVMConstInt(intType, v, 0);
    }

    @Override
    public LLVMValueRef visitVarRef(CymbolSimpleParser.VarRefContext ctx) {
        String name = ctx.ID().getText();
        LLVMValueRef slot = locals.get(name);
        if (slot == null) {
            System.err.println("[IR 警告] 使用未声明变量 " + name + "，按 0 处理");
            return LLVMConstInt(intType, 0, 0);
        }
        return LLVMBuildLoad(builder, slot, name + "v");
    }

    @Override
    public LLVMValueRef visitAddSub(CymbolSimpleParser.AddSubContext ctx) {
        LLVMValueRef l = visit(ctx.expr(0));
        LLVMValueRef r = visit(ctx.expr(1));
        if (ctx.ADD() != null) {
            return LLVMBuildAdd(builder, l, r, "addtmp");
        }
        return LLVMBuildSub(builder, l, r, "subtmp");
    }

    @Override
    public LLVMValueRef visitMulDil(CymbolSimpleParser.MulDilContext ctx) {
        LLVMValueRef l = visit(ctx.expr(0));
        LLVMValueRef r = visit(ctx.expr(1));
        if (ctx.MUL() != null) {
            return LLVMBuildMul(builder, l, r, "multmp");
        }
        return LLVMBuildSDiv(builder, l, r, "divtmp");
    }

    @Override
    public LLVMValueRef visitParenExpr(CymbolSimpleParser.ParenExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public LLVMValueRef visitCallExpr(CymbolSimpleParser.CallExprContext ctx) {
        LLVMValueRef v = buildCall(ctx.ID().getText(), ctx.args());
        return v == null ? LLVMConstInt(intType, 0, 0) : v;
    }

    private LLVMValueRef buildCall(String name, CymbolSimpleParser.ArgsContext args) {
        LLVMValueRef fn = LLVMGetNamedFunction(module, name);
        if (fn == null) {
            System.err.println("[IR 警告] 调用未定义的函数 " + name + "，忽略");
            return null;
        }
        List<LLVMValueRef> vals = new ArrayList<>();
        if (args != null) {
            for (CymbolSimpleParser.ExprContext e : args.expr()) {
                vals.add(visit(e));
            }
        }
        PointerPointer<LLVMValueRef> argv = new PointerPointer<>(Math.max(vals.size(), 1));
        for (int i = 0; i < vals.size(); i++) argv.put(i, vals.get(i));
        return LLVMBuildCall(builder, fn, argv, vals.size(), "");
    }
}