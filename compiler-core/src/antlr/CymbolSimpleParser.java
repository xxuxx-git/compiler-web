// Generated from CymbolSimple.g4 by ANTLR 4.13.2
package antlr;

import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class CymbolSimpleParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		INT_KW=1, VOID_KW=2, IF=3, ELSE=4, RETURN=5, ASSIGN=6, ADD=7, SUB=8, MUL=9,
		DIV=10, LPAREN=11, RPAREN=12, LBRACE=13, RBRACE=14, SEMI=15, COMMA=16,
		ID=17, INT=18, DOC_COMMENT=19, BLOCK_COMMENT=20, LINE_COMMENT=21, WS=22;
	public static final int
		RULE_prog = 0, RULE_funcDef = 1, RULE_retType = 2, RULE_params = 3, RULE_param = 4,
		RULE_decl = 5, RULE_block = 6, RULE_stat = 7, RULE_args = 8, RULE_expr = 9;
	private static String[] makeRuleNames() {
		return new String[] {
			"prog", "funcDef", "retType", "params", "param", "decl", "block", "stat",
			"args", "expr"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'int'", "'void'", "'if'", "'else'", "'return'", "'='", "'+'",
			"'-'", "'*'", "'/'", "'('", "')'", "'{'", "'}'", "';'", "','"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "INT_KW", "VOID_KW", "IF", "ELSE", "RETURN", "ASSIGN", "ADD", "SUB",
			"MUL", "DIV", "LPAREN", "RPAREN", "LBRACE", "RBRACE", "SEMI", "COMMA",
			"ID", "INT", "DOC_COMMENT", "BLOCK_COMMENT", "LINE_COMMENT", "WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "CymbolSimple.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public CymbolSimpleParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProgContext extends ParserRuleContext {
		public TerminalNode EOF() { return getToken(CymbolSimpleParser.EOF, 0); }
		public List<FuncDefContext> funcDef() {
			return getRuleContexts(FuncDefContext.class);
		}
		public FuncDefContext funcDef(int i) {
			return getRuleContext(FuncDefContext.class,i);
		}
		public List<DeclContext> decl() {
			return getRuleContexts(DeclContext.class);
		}
		public DeclContext decl(int i) {
			return getRuleContext(DeclContext.class,i);
		}
		public ProgContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_prog; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterProg(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitProg(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitProg(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ProgContext prog() throws RecognitionException {
		ProgContext _localctx = new ProgContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_prog);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(24);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==INT_KW || _la==VOID_KW) {
				{
				setState(22);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,0,_ctx) ) {
				case 1:
					{
					setState(20);
					funcDef();
					}
					break;
				case 2:
					{
					setState(21);
					decl();
					}
					break;
				}
				}
				setState(26);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(27);
			match(EOF);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FuncDefContext extends ParserRuleContext {
		public RetTypeContext t;
		public Token ID;
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public TerminalNode LPAREN() { return getToken(CymbolSimpleParser.LPAREN, 0); }
		public TerminalNode RPAREN() { return getToken(CymbolSimpleParser.RPAREN, 0); }
		public BlockContext block() {
			return getRuleContext(BlockContext.class,0);
		}
		public RetTypeContext retType() {
			return getRuleContext(RetTypeContext.class,0);
		}
		public ParamsContext params() {
			return getRuleContext(ParamsContext.class,0);
		}
		public FuncDefContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_funcDef; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterFuncDef(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitFuncDef(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitFuncDef(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FuncDefContext funcDef() throws RecognitionException {
		FuncDefContext _localctx = new FuncDefContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_funcDef);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(29);
			((FuncDefContext)_localctx).t = retType();
			setState(30);
			((FuncDefContext)_localctx).ID = match(ID);
			setState(31);
			match(LPAREN);
			setState(33);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==INT_KW) {
				{
				setState(32);
				params();
				}
			}

			setState(35);
			match(RPAREN);
			 System.out.println("[函数定义] " + (((FuncDefContext)_localctx).t!=null?_input.getText(((FuncDefContext)_localctx).t.start,((FuncDefContext)_localctx).t.stop):null) + " " + (((FuncDefContext)_localctx).ID!=null?((FuncDefContext)_localctx).ID.getText():null));
			setState(37);
			block();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RetTypeContext extends ParserRuleContext {
		public TerminalNode INT_KW() { return getToken(CymbolSimpleParser.INT_KW, 0); }
		public TerminalNode VOID_KW() { return getToken(CymbolSimpleParser.VOID_KW, 0); }
		public RetTypeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_retType; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterRetType(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitRetType(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitRetType(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RetTypeContext retType() throws RecognitionException {
		RetTypeContext _localctx = new RetTypeContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_retType);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(39);
			_la = _input.LA(1);
			if ( !(_la==INT_KW || _la==VOID_KW) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ParamsContext extends ParserRuleContext {
		public List<ParamContext> param() {
			return getRuleContexts(ParamContext.class);
		}
		public ParamContext param(int i) {
			return getRuleContext(ParamContext.class,i);
		}
		public List<TerminalNode> COMMA() { return getTokens(CymbolSimpleParser.COMMA); }
		public TerminalNode COMMA(int i) {
			return getToken(CymbolSimpleParser.COMMA, i);
		}
		public ParamsContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_params; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterParams(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitParams(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitParams(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ParamsContext params() throws RecognitionException {
		ParamsContext _localctx = new ParamsContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_params);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(41);
			param();
			setState(46);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==COMMA) {
				{
				{
				setState(42);
				match(COMMA);
				setState(43);
				param();
				}
				}
				setState(48);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ParamContext extends ParserRuleContext {
		public TerminalNode INT_KW() { return getToken(CymbolSimpleParser.INT_KW, 0); }
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public ParamContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_param; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterParam(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitParam(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitParam(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ParamContext param() throws RecognitionException {
		ParamContext _localctx = new ParamContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_param);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(49);
			match(INT_KW);
			setState(50);
			match(ID);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DeclContext extends ParserRuleContext {
		public Token ID;
		public ExprContext e;
		public TerminalNode INT_KW() { return getToken(CymbolSimpleParser.INT_KW, 0); }
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public TerminalNode ASSIGN() { return getToken(CymbolSimpleParser.ASSIGN, 0); }
		public TerminalNode SEMI() { return getToken(CymbolSimpleParser.SEMI, 0); }
		public ExprContext expr() {
			return getRuleContext(ExprContext.class,0);
		}
		public DeclContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_decl; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterDecl(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitDecl(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitDecl(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DeclContext decl() throws RecognitionException {
		DeclContext _localctx = new DeclContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_decl);
		try {
			setState(63);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,4,_ctx) ) {
			case 1:
				enterOuterAlt(_localctx, 1);
				{
				setState(52);
				match(INT_KW);
				setState(53);
				((DeclContext)_localctx).ID = match(ID);
				setState(54);
				match(ASSIGN);
				setState(55);
				((DeclContext)_localctx).e = expr(0);
				setState(56);
				match(SEMI);
				 System.out.println("[变量定义] int " + (((DeclContext)_localctx).ID!=null?((DeclContext)_localctx).ID.getText():null) + " = " + ((DeclContext)_localctx).e.value);
				}
				break;
			case 2:
				enterOuterAlt(_localctx, 2);
				{
				setState(59);
				match(INT_KW);
				setState(60);
				((DeclContext)_localctx).ID = match(ID);
				setState(61);
				match(SEMI);
				 System.out.println("[变量定义] int " + (((DeclContext)_localctx).ID!=null?((DeclContext)_localctx).ID.getText():null));
				}
				break;
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class BlockContext extends ParserRuleContext {
		public TerminalNode LBRACE() { return getToken(CymbolSimpleParser.LBRACE, 0); }
		public TerminalNode RBRACE() { return getToken(CymbolSimpleParser.RBRACE, 0); }
		public List<StatContext> stat() {
			return getRuleContexts(StatContext.class);
		}
		public StatContext stat(int i) {
			return getRuleContext(StatContext.class,i);
		}
		public BlockContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_block; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterBlock(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitBlock(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitBlock(this);
			else return visitor.visitChildren(this);
		}
	}

	public final BlockContext block() throws RecognitionException {
		BlockContext _localctx = new BlockContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_block);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(65);
			match(LBRACE);
			 System.out.println("[语句块] 进入");
			setState(70);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 436266L) != 0)) {
				{
				{
				setState(67);
				stat();
				}
				}
				setState(72);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(73);
			match(RBRACE);
			 System.out.println("[语句块] 离开");
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class StatContext extends ParserRuleContext {
		public StatContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_stat; }

		public StatContext() { }
		public void copyFrom(StatContext ctx) {
			super.copyFrom(ctx);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class DeclStatContext extends StatContext {
		public DeclContext decl() {
			return getRuleContext(DeclContext.class,0);
		}
		public DeclStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterDeclStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitDeclStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitDeclStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ExprStatContext extends StatContext {
		public ExprContext expr() {
			return getRuleContext(ExprContext.class,0);
		}
		public TerminalNode SEMI() { return getToken(CymbolSimpleParser.SEMI, 0); }
		public ExprStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterExprStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitExprStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitExprStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ReturnStatContext extends StatContext {
		public TerminalNode RETURN() { return getToken(CymbolSimpleParser.RETURN, 0); }
		public TerminalNode SEMI() { return getToken(CymbolSimpleParser.SEMI, 0); }
		public ExprContext expr() {
			return getRuleContext(ExprContext.class,0);
		}
		public ReturnStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterReturnStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitReturnStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitReturnStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class AssignStatContext extends StatContext {
		public Token ID;
		public ExprContext e;
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public TerminalNode ASSIGN() { return getToken(CymbolSimpleParser.ASSIGN, 0); }
		public TerminalNode SEMI() { return getToken(CymbolSimpleParser.SEMI, 0); }
		public ExprContext expr() {
			return getRuleContext(ExprContext.class,0);
		}
		public AssignStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterAssignStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitAssignStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitAssignStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class BlockStatContext extends StatContext {
		public BlockContext block() {
			return getRuleContext(BlockContext.class,0);
		}
		public BlockStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterBlockStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitBlockStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitBlockStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class IfStatContext extends StatContext {
		public ExprContext e;
		public TerminalNode IF() { return getToken(CymbolSimpleParser.IF, 0); }
		public TerminalNode LPAREN() { return getToken(CymbolSimpleParser.LPAREN, 0); }
		public TerminalNode RPAREN() { return getToken(CymbolSimpleParser.RPAREN, 0); }
		public List<StatContext> stat() {
			return getRuleContexts(StatContext.class);
		}
		public StatContext stat(int i) {
			return getRuleContext(StatContext.class,i);
		}
		public ExprContext expr() {
			return getRuleContext(ExprContext.class,0);
		}
		public TerminalNode ELSE() { return getToken(CymbolSimpleParser.ELSE, 0); }
		public IfStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterIfStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitIfStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitIfStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class CallStatContext extends StatContext {
		public Token ID;
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public TerminalNode LPAREN() { return getToken(CymbolSimpleParser.LPAREN, 0); }
		public TerminalNode RPAREN() { return getToken(CymbolSimpleParser.RPAREN, 0); }
		public TerminalNode SEMI() { return getToken(CymbolSimpleParser.SEMI, 0); }
		public ArgsContext args() {
			return getRuleContext(ArgsContext.class,0);
		}
		public CallStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterCallStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitCallStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitCallStat(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class EmptyStatContext extends StatContext {
		public TerminalNode SEMI() { return getToken(CymbolSimpleParser.SEMI, 0); }
		public EmptyStatContext(StatContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterEmptyStat(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitEmptyStat(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitEmptyStat(this);
			else return visitor.visitChildren(this);
		}
	}

	public final StatContext stat() throws RecognitionException {
		StatContext _localctx = new StatContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_stat);
		int _la;
		try {
			setState(112);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,9,_ctx) ) {
			case 1:
				_localctx = new BlockStatContext(_localctx);
				enterOuterAlt(_localctx, 1);
				{
				setState(76);
				block();
				}
				break;
			case 2:
				_localctx = new DeclStatContext(_localctx);
				enterOuterAlt(_localctx, 2);
				{
				setState(77);
				decl();
				}
				break;
			case 3:
				_localctx = new AssignStatContext(_localctx);
				enterOuterAlt(_localctx, 3);
				{
				setState(78);
				((AssignStatContext)_localctx).ID = match(ID);
				setState(79);
				match(ASSIGN);
				setState(80);
				((AssignStatContext)_localctx).e = expr(0);
				setState(81);
				match(SEMI);
				 System.out.println("[赋值] " + (((AssignStatContext)_localctx).ID!=null?((AssignStatContext)_localctx).ID.getText():null) + " = " + ((AssignStatContext)_localctx).e.value);
				}
				break;
			case 4:
				_localctx = new CallStatContext(_localctx);
				enterOuterAlt(_localctx, 4);
				{
				setState(84);
				((CallStatContext)_localctx).ID = match(ID);
				setState(85);
				match(LPAREN);
				setState(87);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 395264L) != 0)) {
					{
					setState(86);
					args();
					}
				}

				setState(89);
				match(RPAREN);
				setState(90);
				match(SEMI);
				 System.out.println("[函数调用] " + (((CallStatContext)_localctx).ID!=null?((CallStatContext)_localctx).ID.getText():null));
				}
				break;
			case 5:
				_localctx = new IfStatContext(_localctx);
				enterOuterAlt(_localctx, 5);
				{
				setState(92);
				match(IF);
				setState(93);
				match(LPAREN);
				setState(94);
				((IfStatContext)_localctx).e = expr(0);
				setState(95);
				match(RPAREN);
				 System.out.println("[分支] if，条件 = " + ((IfStatContext)_localctx).e.value);
				setState(97);
				stat();
				setState(100);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,7,_ctx) ) {
				case 1:
					{
					setState(98);
					match(ELSE);
					setState(99);
					stat();
					}
					break;
				}
				}
				break;
			case 6:
				_localctx = new ReturnStatContext(_localctx);
				enterOuterAlt(_localctx, 6);
				{
				setState(102);
				match(RETURN);
				setState(104);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 395264L) != 0)) {
					{
					setState(103);
					expr(0);
					}
				}

				setState(106);
				match(SEMI);
				 System.out.println("[返回]");
				}
				break;
			case 7:
				_localctx = new ExprStatContext(_localctx);
				enterOuterAlt(_localctx, 7);
				{
				setState(108);
				expr(0);
				setState(109);
				match(SEMI);
				}
				break;
			case 8:
				_localctx = new EmptyStatContext(_localctx);
				enterOuterAlt(_localctx, 8);
				{
				setState(111);
				match(SEMI);
				}
				break;
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ArgsContext extends ParserRuleContext {
		public List<ExprContext> expr() {
			return getRuleContexts(ExprContext.class);
		}
		public ExprContext expr(int i) {
			return getRuleContext(ExprContext.class,i);
		}
		public List<TerminalNode> COMMA() { return getTokens(CymbolSimpleParser.COMMA); }
		public TerminalNode COMMA(int i) {
			return getToken(CymbolSimpleParser.COMMA, i);
		}
		public ArgsContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_args; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterArgs(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitArgs(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitArgs(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ArgsContext args() throws RecognitionException {
		ArgsContext _localctx = new ArgsContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_args);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(114);
			expr(0);
			setState(119);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==COMMA) {
				{
				{
				setState(115);
				match(COMMA);
				setState(116);
				expr(0);
				}
				}
				setState(121);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ExprContext extends ParserRuleContext {
		public int value;
		public ExprContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_expr; }

		public ExprContext() { }
		public void copyFrom(ExprContext ctx) {
			super.copyFrom(ctx);
			this.value = ctx.value;
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class VarRefContext extends ExprContext {
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public VarRefContext(ExprContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterVarRef(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitVarRef(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitVarRef(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class AddSubContext extends ExprContext {
		public ExprContext l;
		public Token op;
		public ExprContext r;
		public List<ExprContext> expr() {
			return getRuleContexts(ExprContext.class);
		}
		public ExprContext expr(int i) {
			return getRuleContext(ExprContext.class,i);
		}
		public TerminalNode ADD() { return getToken(CymbolSimpleParser.ADD, 0); }
		public TerminalNode SUB() { return getToken(CymbolSimpleParser.SUB, 0); }
		public AddSubContext(ExprContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterAddSub(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitAddSub(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitAddSub(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class MulDilContext extends ExprContext {
		public ExprContext l;
		public Token op;
		public ExprContext r;
		public List<ExprContext> expr() {
			return getRuleContexts(ExprContext.class);
		}
		public ExprContext expr(int i) {
			return getRuleContext(ExprContext.class,i);
		}
		public TerminalNode MUL() { return getToken(CymbolSimpleParser.MUL, 0); }
		public TerminalNode DIV() { return getToken(CymbolSimpleParser.DIV, 0); }
		public MulDilContext(ExprContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterMulDil(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitMulDil(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitMulDil(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class ParenExprContext extends ExprContext {
		public ExprContext e;
		public TerminalNode LPAREN() { return getToken(CymbolSimpleParser.LPAREN, 0); }
		public TerminalNode RPAREN() { return getToken(CymbolSimpleParser.RPAREN, 0); }
		public ExprContext expr() {
			return getRuleContext(ExprContext.class,0);
		}
		public ParenExprContext(ExprContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterParenExpr(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitParenExpr(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitParenExpr(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class CallExprContext extends ExprContext {
		public TerminalNode ID() { return getToken(CymbolSimpleParser.ID, 0); }
		public TerminalNode LPAREN() { return getToken(CymbolSimpleParser.LPAREN, 0); }
		public TerminalNode RPAREN() { return getToken(CymbolSimpleParser.RPAREN, 0); }
		public ArgsContext args() {
			return getRuleContext(ArgsContext.class,0);
		}
		public CallExprContext(ExprContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterCallExpr(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitCallExpr(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitCallExpr(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class IntLitContext extends ExprContext {
		public Token INT;
		public TerminalNode INT() { return getToken(CymbolSimpleParser.INT, 0); }
		public IntLitContext(ExprContext ctx) { copyFrom(ctx); }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).enterIntLit(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof CymbolSimpleListener ) ((CymbolSimpleListener)listener).exitIntLit(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof CymbolSimpleVisitor ) return ((CymbolSimpleVisitor<? extends T>)visitor).visitIntLit(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ExprContext expr() throws RecognitionException {
		return expr(0);
	}

	private ExprContext expr(int _p) throws RecognitionException {
		ParserRuleContext _parentctx = _ctx;
		int _parentState = getState();
		ExprContext _localctx = new ExprContext(_ctx, _parentState);
		ExprContext _prevctx = _localctx;
		int _startState = 18;
		enterRecursionRule(_localctx, 18, RULE_expr, _p);
		int _la;
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(139);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,12,_ctx) ) {
			case 1:
				{
				_localctx = new ParenExprContext(_localctx);
				_ctx = _localctx;
				_prevctx = _localctx;

				setState(123);
				match(LPAREN);
				setState(124);
				((ParenExprContext)_localctx).e = expr(0);
				setState(125);
				match(RPAREN);
				 ((ParenExprContext)_localctx).value =  ((ParenExprContext)_localctx).e.value;
				}
				break;
			case 2:
				{
				_localctx = new CallExprContext(_localctx);
				_ctx = _localctx;
				_prevctx = _localctx;
				setState(128);
				match(ID);
				setState(129);
				match(LPAREN);
				setState(131);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 395264L) != 0)) {
					{
					setState(130);
					args();
					}
				}

				setState(133);
				match(RPAREN);
				 ((CallExprContext)_localctx).value =  0;
				}
				break;
			case 3:
				{
				_localctx = new VarRefContext(_localctx);
				_ctx = _localctx;
				_prevctx = _localctx;
				setState(135);
				match(ID);
				 ((VarRefContext)_localctx).value =  0;
				}
				break;
			case 4:
				{
				_localctx = new IntLitContext(_localctx);
				_ctx = _localctx;
				_prevctx = _localctx;
				setState(137);
				((IntLitContext)_localctx).INT = match(INT);
				 ((IntLitContext)_localctx).value =  Integer.parseInt((((IntLitContext)_localctx).INT!=null?((IntLitContext)_localctx).INT.getText():null));
				}
				break;
			}
			_ctx.stop = _input.LT(-1);
			setState(153);
			_errHandler.sync(this);
			_alt = getInterpreter().adaptivePredict(_input,14,_ctx);
			while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER ) {
				if ( _alt==1 ) {
					if ( _parseListeners!=null ) triggerExitRuleEvent();
					_prevctx = _localctx;
					{
					setState(151);
					_errHandler.sync(this);
					switch ( getInterpreter().adaptivePredict(_input,13,_ctx) ) {
					case 1:
						{
						_localctx = new MulDilContext(new ExprContext(_parentctx, _parentState));
						((MulDilContext)_localctx).l = _prevctx;
						pushNewRecursionContext(_localctx, _startState, RULE_expr);
						setState(141);
						if (!(precpred(_ctx, 6))) throw new FailedPredicateException(this, "precpred(_ctx, 6)");
						setState(142);
						((MulDilContext)_localctx).op = _input.LT(1);
						_la = _input.LA(1);
						if ( !(_la==MUL || _la==DIV) ) {
							((MulDilContext)_localctx).op = (Token)_errHandler.recoverInline(this);
						}
						else {
							if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
							_errHandler.reportMatch(this);
							consume();
						}
						setState(143);
						((MulDilContext)_localctx).r = expr(7);

						                  ((MulDilContext)_localctx).value =  (((MulDilContext)_localctx).op!=null?((MulDilContext)_localctx).op.getText():null).equals("*") ? ((MulDilContext)_localctx).l.value * ((MulDilContext)_localctx).r.value
						                                                : (((MulDilContext)_localctx).r.value == 0 ? 0 : ((MulDilContext)_localctx).l.value / ((MulDilContext)_localctx).r.value);
						                  System.out.println("[四则运算] " + ((MulDilContext)_localctx).l.value + " " + (((MulDilContext)_localctx).op!=null?((MulDilContext)_localctx).op.getText():null)
						                          + " " + ((MulDilContext)_localctx).r.value + " = " + _localctx.value);

						}
						break;
					case 2:
						{
						_localctx = new AddSubContext(new ExprContext(_parentctx, _parentState));
						((AddSubContext)_localctx).l = _prevctx;
						pushNewRecursionContext(_localctx, _startState, RULE_expr);
						setState(146);
						if (!(precpred(_ctx, 5))) throw new FailedPredicateException(this, "precpred(_ctx, 5)");
						setState(147);
						((AddSubContext)_localctx).op = _input.LT(1);
						_la = _input.LA(1);
						if ( !(_la==ADD || _la==SUB) ) {
							((AddSubContext)_localctx).op = (Token)_errHandler.recoverInline(this);
						}
						else {
							if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
							_errHandler.reportMatch(this);
							consume();
						}
						setState(148);
						((AddSubContext)_localctx).r = expr(6);

						                  ((AddSubContext)_localctx).value =  (((AddSubContext)_localctx).op!=null?((AddSubContext)_localctx).op.getText():null).equals("+") ? ((AddSubContext)_localctx).l.value + ((AddSubContext)_localctx).r.value : ((AddSubContext)_localctx).l.value - ((AddSubContext)_localctx).r.value;
						                  System.out.println("[四则运算] " + ((AddSubContext)_localctx).l.value + " " + (((AddSubContext)_localctx).op!=null?((AddSubContext)_localctx).op.getText():null)
						                          + " " + ((AddSubContext)_localctx).r.value + " = " + _localctx.value);

						}
						break;
					}
					}
				}
				setState(155);
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,14,_ctx);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			unrollRecursionContexts(_parentctx);
		}
		return _localctx;
	}

	public boolean sempred(RuleContext _localctx, int ruleIndex, int predIndex) {
		switch (ruleIndex) {
		case 9:
			return expr_sempred((ExprContext)_localctx, predIndex);
		}
		return true;
	}
	private boolean expr_sempred(ExprContext _localctx, int predIndex) {
		switch (predIndex) {
		case 0:
			return precpred(_ctx, 6);
		case 1:
			return precpred(_ctx, 5);
		}
		return true;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u0016\u009d\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001"+
		"\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004"+
		"\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007"+
		"\u0002\b\u0007\b\u0002\t\u0007\t\u0001\u0000\u0001\u0000\u0005\u0000\u0017"+
		"\b\u0000\n\u0000\f\u0000\u001a\t\u0000\u0001\u0000\u0001\u0000\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0003\u0001\"\b\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001\u0003"+
		"\u0001\u0003\u0001\u0003\u0005\u0003-\b\u0003\n\u0003\f\u00030\t\u0003"+
		"\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0001\u0005"+
		"\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005"+
		"\u0001\u0005\u0001\u0005\u0003\u0005@\b\u0005\u0001\u0006\u0001\u0006"+
		"\u0001\u0006\u0005\u0006E\b\u0006\n\u0006\f\u0006H\t\u0006\u0001\u0006"+
		"\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0003\u0007X\b\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0003\u0007e\b\u0007\u0001\u0007\u0001\u0007"+
		"\u0003\u0007i\b\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0003\u0007q\b\u0007\u0001\b\u0001\b\u0001\b"+
		"\u0005\bv\b\b\n\b\f\by\t\b\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001"+
		"\t\u0001\t\u0001\t\u0001\t\u0003\t\u0084\b\t\u0001\t\u0001\t\u0001\t\u0001"+
		"\t\u0001\t\u0001\t\u0003\t\u008c\b\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001"+
		"\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0005\t\u0098\b\t\n\t\f\t\u009b"+
		"\t\t\u0001\t\u0000\u0001\u0012\n\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010"+
		"\u0012\u0000\u0003\u0001\u0000\u0001\u0002\u0001\u0000\t\n\u0001\u0000"+
		"\u0007\b\u00a9\u0000\u0018\u0001\u0000\u0000\u0000\u0002\u001d\u0001\u0000"+
		"\u0000\u0000\u0004\'\u0001\u0000\u0000\u0000\u0006)\u0001\u0000\u0000"+
		"\u0000\b1\u0001\u0000\u0000\u0000\n?\u0001\u0000\u0000\u0000\fA\u0001"+
		"\u0000\u0000\u0000\u000ep\u0001\u0000\u0000\u0000\u0010r\u0001\u0000\u0000"+
		"\u0000\u0012\u008b\u0001\u0000\u0000\u0000\u0014\u0017\u0003\u0002\u0001"+
		"\u0000\u0015\u0017\u0003\n\u0005\u0000\u0016\u0014\u0001\u0000\u0000\u0000"+
		"\u0016\u0015\u0001\u0000\u0000\u0000\u0017\u001a\u0001\u0000\u0000\u0000"+
		"\u0018\u0016\u0001\u0000\u0000\u0000\u0018\u0019\u0001\u0000\u0000\u0000"+
		"\u0019\u001b\u0001\u0000\u0000\u0000\u001a\u0018\u0001\u0000\u0000\u0000"+
		"\u001b\u001c\u0005\u0000\u0000\u0001\u001c\u0001\u0001\u0000\u0000\u0000"+
		"\u001d\u001e\u0003\u0004\u0002\u0000\u001e\u001f\u0005\u0011\u0000\u0000"+
		"\u001f!\u0005\u000b\u0000\u0000 \"\u0003\u0006\u0003\u0000! \u0001\u0000"+
		"\u0000\u0000!\"\u0001\u0000\u0000\u0000\"#\u0001\u0000\u0000\u0000#$\u0005"+
		"\f\u0000\u0000$%\u0006\u0001\uffff\uffff\u0000%&\u0003\f\u0006\u0000&"+
		"\u0003\u0001\u0000\u0000\u0000\'(\u0007\u0000\u0000\u0000(\u0005\u0001"+
		"\u0000\u0000\u0000).\u0003\b\u0004\u0000*+\u0005\u0010\u0000\u0000+-\u0003"+
		"\b\u0004\u0000,*\u0001\u0000\u0000\u0000-0\u0001\u0000\u0000\u0000.,\u0001"+
		"\u0000\u0000\u0000./\u0001\u0000\u0000\u0000/\u0007\u0001\u0000\u0000"+
		"\u00000.\u0001\u0000\u0000\u000012\u0005\u0001\u0000\u000023\u0005\u0011"+
		"\u0000\u00003\t\u0001\u0000\u0000\u000045\u0005\u0001\u0000\u000056\u0005"+
		"\u0011\u0000\u000067\u0005\u0006\u0000\u000078\u0003\u0012\t\u000089\u0005"+
		"\u000f\u0000\u00009:\u0006\u0005\uffff\uffff\u0000:@\u0001\u0000\u0000"+
		"\u0000;<\u0005\u0001\u0000\u0000<=\u0005\u0011\u0000\u0000=>\u0005\u000f"+
		"\u0000\u0000>@\u0006\u0005\uffff\uffff\u0000?4\u0001\u0000\u0000\u0000"+
		"?;\u0001\u0000\u0000\u0000@\u000b\u0001\u0000\u0000\u0000AB\u0005\r\u0000"+
		"\u0000BF\u0006\u0006\uffff\uffff\u0000CE\u0003\u000e\u0007\u0000DC\u0001"+
		"\u0000\u0000\u0000EH\u0001\u0000\u0000\u0000FD\u0001\u0000\u0000\u0000"+
		"FG\u0001\u0000\u0000\u0000GI\u0001\u0000\u0000\u0000HF\u0001\u0000\u0000"+
		"\u0000IJ\u0005\u000e\u0000\u0000JK\u0006\u0006\uffff\uffff\u0000K\r\u0001"+
		"\u0000\u0000\u0000Lq\u0003\f\u0006\u0000Mq\u0003\n\u0005\u0000NO\u0005"+
		"\u0011\u0000\u0000OP\u0005\u0006\u0000\u0000PQ\u0003\u0012\t\u0000QR\u0005"+
		"\u000f\u0000\u0000RS\u0006\u0007\uffff\uffff\u0000Sq\u0001\u0000\u0000"+
		"\u0000TU\u0005\u0011\u0000\u0000UW\u0005\u000b\u0000\u0000VX\u0003\u0010"+
		"\b\u0000WV\u0001\u0000\u0000\u0000WX\u0001\u0000\u0000\u0000XY\u0001\u0000"+
		"\u0000\u0000YZ\u0005\f\u0000\u0000Z[\u0005\u000f\u0000\u0000[q\u0006\u0007"+
		"\uffff\uffff\u0000\\]\u0005\u0003\u0000\u0000]^\u0005\u000b\u0000\u0000"+
		"^_\u0003\u0012\t\u0000_`\u0005\f\u0000\u0000`a\u0006\u0007\uffff\uffff"+
		"\u0000ad\u0003\u000e\u0007\u0000bc\u0005\u0004\u0000\u0000ce\u0003\u000e"+
		"\u0007\u0000db\u0001\u0000\u0000\u0000de\u0001\u0000\u0000\u0000eq\u0001"+
		"\u0000\u0000\u0000fh\u0005\u0005\u0000\u0000gi\u0003\u0012\t\u0000hg\u0001"+
		"\u0000\u0000\u0000hi\u0001\u0000\u0000\u0000ij\u0001\u0000\u0000\u0000"+
		"jk\u0005\u000f\u0000\u0000kq\u0006\u0007\uffff\uffff\u0000lm\u0003\u0012"+
		"\t\u0000mn\u0005\u000f\u0000\u0000nq\u0001\u0000\u0000\u0000oq\u0005\u000f"+
		"\u0000\u0000pL\u0001\u0000\u0000\u0000pM\u0001\u0000\u0000\u0000pN\u0001"+
		"\u0000\u0000\u0000pT\u0001\u0000\u0000\u0000p\\\u0001\u0000\u0000\u0000"+
		"pf\u0001\u0000\u0000\u0000pl\u0001\u0000\u0000\u0000po\u0001\u0000\u0000"+
		"\u0000q\u000f\u0001\u0000\u0000\u0000rw\u0003\u0012\t\u0000st\u0005\u0010"+
		"\u0000\u0000tv\u0003\u0012\t\u0000us\u0001\u0000\u0000\u0000vy\u0001\u0000"+
		"\u0000\u0000wu\u0001\u0000\u0000\u0000wx\u0001\u0000\u0000\u0000x\u0011"+
		"\u0001\u0000\u0000\u0000yw\u0001\u0000\u0000\u0000z{\u0006\t\uffff\uffff"+
		"\u0000{|\u0005\u000b\u0000\u0000|}\u0003\u0012\t\u0000}~\u0005\f\u0000"+
		"\u0000~\u007f\u0006\t\uffff\uffff\u0000\u007f\u008c\u0001\u0000\u0000"+
		"\u0000\u0080\u0081\u0005\u0011\u0000\u0000\u0081\u0083\u0005\u000b\u0000"+
		"\u0000\u0082\u0084\u0003\u0010\b\u0000\u0083\u0082\u0001\u0000\u0000\u0000"+
		"\u0083\u0084\u0001\u0000\u0000\u0000\u0084\u0085\u0001\u0000\u0000\u0000"+
		"\u0085\u0086\u0005\f\u0000\u0000\u0086\u008c\u0006\t\uffff\uffff\u0000"+
		"\u0087\u0088\u0005\u0011\u0000\u0000\u0088\u008c\u0006\t\uffff\uffff\u0000"+
		"\u0089\u008a\u0005\u0012\u0000\u0000\u008a\u008c\u0006\t\uffff\uffff\u0000"+
		"\u008bz\u0001\u0000\u0000\u0000\u008b\u0080\u0001\u0000\u0000\u0000\u008b"+
		"\u0087\u0001\u0000\u0000\u0000\u008b\u0089\u0001\u0000\u0000\u0000\u008c"+
		"\u0099\u0001\u0000\u0000\u0000\u008d\u008e\n\u0006\u0000\u0000\u008e\u008f"+
		"\u0007\u0001\u0000\u0000\u008f\u0090\u0003\u0012\t\u0007\u0090\u0091\u0006"+
		"\t\uffff\uffff\u0000\u0091\u0098\u0001\u0000\u0000\u0000\u0092\u0093\n"+
		"\u0005\u0000\u0000\u0093\u0094\u0007\u0002\u0000\u0000\u0094\u0095\u0003"+
		"\u0012\t\u0006\u0095\u0096\u0006\t\uffff\uffff\u0000\u0096\u0098\u0001"+
		"\u0000\u0000\u0000\u0097\u008d\u0001\u0000\u0000\u0000\u0097\u0092\u0001"+
		"\u0000\u0000\u0000\u0098\u009b\u0001\u0000\u0000\u0000\u0099\u0097\u0001"+
		"\u0000\u0000\u0000\u0099\u009a\u0001\u0000\u0000\u0000\u009a\u0013\u0001"+
		"\u0000\u0000\u0000\u009b\u0099\u0001\u0000\u0000\u0000\u000f\u0016\u0018"+
		"!.?FWdhpw\u0083\u008b\u0097\u0099";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}