// Generated from CymbolSimple.g4 by ANTLR 4.13.2
package antlr;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link CymbolSimpleParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface CymbolSimpleVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#prog}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProg(CymbolSimpleParser.ProgContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#funcDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuncDef(CymbolSimpleParser.FuncDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#retType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRetType(CymbolSimpleParser.RetTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#params}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParams(CymbolSimpleParser.ParamsContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#param}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParam(CymbolSimpleParser.ParamContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#decl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDecl(CymbolSimpleParser.DeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlock(CymbolSimpleParser.BlockContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BlockStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlockStat(CymbolSimpleParser.BlockStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DeclStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclStat(CymbolSimpleParser.DeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code AssignStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignStat(CymbolSimpleParser.AssignStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code CallStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCallStat(CymbolSimpleParser.CallStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code IfStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfStat(CymbolSimpleParser.IfStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ReturnStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnStat(CymbolSimpleParser.ReturnStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ExprStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExprStat(CymbolSimpleParser.ExprStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EmptyStat}
	 * labeled alternative in {@link CymbolSimpleParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEmptyStat(CymbolSimpleParser.EmptyStatContext ctx);
	/**
	 * Visit a parse tree produced by {@link CymbolSimpleParser#args}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgs(CymbolSimpleParser.ArgsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code VarRef}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVarRef(CymbolSimpleParser.VarRefContext ctx);
	/**
	 * Visit a parse tree produced by the {@code AddSub}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAddSub(CymbolSimpleParser.AddSubContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MulDil}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMulDil(CymbolSimpleParser.MulDilContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ParenExpr}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParenExpr(CymbolSimpleParser.ParenExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code callExpr}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCallExpr(CymbolSimpleParser.CallExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code IntLit}
	 * labeled alternative in {@link CymbolSimpleParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIntLit(CymbolSimpleParser.IntLitContext ctx);
}