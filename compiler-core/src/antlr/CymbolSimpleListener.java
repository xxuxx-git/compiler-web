// Generated from CymbolSimple.g4 by ANTLR 4.13.2
package antlr;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link CymbolSimpleParser}.
 */
public interface CymbolSimpleListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#prog}.
	 * @param ctx the parse tree
	 */
	void enterProg(CymbolSimpleParser.ProgContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#prog}.
	 * @param ctx the parse tree
	 */
	void exitProg(CymbolSimpleParser.ProgContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#funcDef}.
	 * @param ctx the parse tree
	 */
	void enterFuncDef(CymbolSimpleParser.FuncDefContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#funcDef}.
	 * @param ctx the parse tree
	 */
	void exitFuncDef(CymbolSimpleParser.FuncDefContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#retType}.
	 * @param ctx the parse tree
	 */
	void enterRetType(CymbolSimpleParser.RetTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#retType}.
	 * @param ctx the parse tree
	 */
	void exitRetType(CymbolSimpleParser.RetTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#params}.
	 * @param ctx the parse tree
	 */
	void enterParams(CymbolSimpleParser.ParamsContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#params}.
	 * @param ctx the parse tree
	 */
	void exitParams(CymbolSimpleParser.ParamsContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#param}.
	 * @param ctx the parse tree
	 */
	void enterParam(CymbolSimpleParser.ParamContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#param}.
	 * @param ctx the parse tree
	 */
	void exitParam(CymbolSimpleParser.ParamContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#decl}.
	 * @param ctx the parse tree
	 */
	void enterDecl(CymbolSimpleParser.DeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#decl}.
	 * @param ctx the parse tree
	 */
	void exitDecl(CymbolSimpleParser.DeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#block}.
	 * @param ctx the parse tree
	 */
	void enterBlock(CymbolSimpleParser.BlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#block}.
	 * @param ctx the parse tree
	 */
	void exitBlock(CymbolSimpleParser.BlockContext ctx);
	/**
	 * Enter a parse tree produced by the {@code BlockStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterBlockStat(CymbolSimpleParser.BlockStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code BlockStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitBlockStat(CymbolSimpleParser.BlockStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code DeclStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterDeclStat(CymbolSimpleParser.DeclStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code DeclStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitDeclStat(CymbolSimpleParser.DeclStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code AssignStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterAssignStat(CymbolSimpleParser.AssignStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code AssignStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitAssignStat(CymbolSimpleParser.AssignStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code CallStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterCallStat(CymbolSimpleParser.CallStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code CallStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitCallStat(CymbolSimpleParser.CallStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code IfStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterIfStat(CymbolSimpleParser.IfStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code IfStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitIfStat(CymbolSimpleParser.IfStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ReturnStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterReturnStat(CymbolSimpleParser.ReturnStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ReturnStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitReturnStat(CymbolSimpleParser.ReturnStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ExprStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterExprStat(CymbolSimpleParser.ExprStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ExprStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitExprStat(CymbolSimpleParser.ExprStatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code EmptyStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void enterEmptyStat(CymbolSimpleParser.EmptyStatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code EmptyStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 */
	void exitEmptyStat(CymbolSimpleParser.EmptyStatContext ctx);
	/**
	 * Enter a parse tree produced by {@link CymbolSimpleParser#args}.
	 * @param ctx the parse tree
	 */
	void enterArgs(CymbolSimpleParser.ArgsContext ctx);
	/**
	 * Exit a parse tree produced by {@link CymbolSimpleParser#args}.
	 * @param ctx the parse tree
	 */
	void exitArgs(CymbolSimpleParser.ArgsContext ctx);
	/**
	 * Enter a parse tree produced by the {@code VarRef}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterVarRef(CymbolSimpleParser.VarRefContext ctx);
	/**
	 * Exit a parse tree produced by the {@code VarRef}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitVarRef(CymbolSimpleParser.VarRefContext ctx);
	/**
	 * Enter a parse tree produced by the {@code AddSub}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterAddSub(CymbolSimpleParser.AddSubContext ctx);
	/**
	 * Exit a parse tree produced by the {@code AddSub}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitAddSub(CymbolSimpleParser.AddSubContext ctx);
	/**
	 * Enter a parse tree produced by the {@code MulDil}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterMulDil(CymbolSimpleParser.MulDilContext ctx);
	/**
	 * Exit a parse tree produced by the {@code MulDil}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitMulDil(CymbolSimpleParser.MulDilContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ParenExpr}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterParenExpr(CymbolSimpleParser.ParenExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ParenExpr}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitParenExpr(CymbolSimpleParser.ParenExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code callExpr}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterCallExpr(CymbolSimpleParser.CallExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code callExpr}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitCallExpr(CymbolSimpleParser.CallExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code IntLit}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterIntLit(CymbolSimpleParser.IntLitContext ctx);
	/**
	 * Exit a parse tree produced by the {@code IntLit}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitIntLit(CymbolSimpleParser.IntLitContext ctx);
}