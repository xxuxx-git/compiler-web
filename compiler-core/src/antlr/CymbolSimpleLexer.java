// Generated from CymbolSimple.g4 by ANTLR 4.13.2
package antlr;

import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.misc.*;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class CymbolSimpleLexer extends Lexer {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		INT_KW=1, VOID_KW=2, IF=3, ELSE=4, RETURN=5, ASSIGN=6, ADD=7, SUB=8, MUL=9,
		DIV=10, LPAREN=11, RPAREN=12, LBRACE=13, RBRACE=14, SEMI=15, COMMA=16,
		ID=17, INT=18, DOC_COMMENT=19, BLOCK_COMMENT=20, LINE_COMMENT=21, WS=22;
	public static String[] channelNames = {
		"DEFAULT_TOKEN_CHANNEL", "HIDDEN"
	};

	public static String[] modeNames = {
		"DEFAULT_MODE"
	};

	private static String[] makeRuleNames() {
		return new String[] {
			"INT_KW", "VOID_KW", "IF", "ELSE", "RETURN", "ASSIGN", "ADD", "SUB",
			"MUL", "DIV", "LPAREN", "RPAREN", "LBRACE", "RBRACE", "SEMI", "COMMA",
			"ID", "INT", "DOC_COMMENT", "BLOCK_COMMENT", "LINE_COMMENT", "WS", "LETTER",
			"DIGIT"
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


	public CymbolSimpleLexer(CharStream input) {
		super(input);
		_interp = new LexerATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@Override
	public String getGrammarFileName() { return "CymbolSimple.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public String[] getChannelNames() { return channelNames; }

	@Override
	public String[] getModeNames() { return modeNames; }

	@Override
	public ATN getATN() { return _ATN; }

	public static final String _serializedATN =
		"\u0004\u0000\u0016\u00a3\u0006\uffff\uffff\u0002\u0000\u0007\u0000\u0002"+
		"\u0001\u0007\u0001\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002"+
		"\u0004\u0007\u0004\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002"+
		"\u0007\u0007\u0007\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002"+
		"\u000b\u0007\u000b\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e"+
		"\u0002\u000f\u0007\u000f\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011"+
		"\u0002\u0012\u0007\u0012\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014"+
		"\u0002\u0015\u0007\u0015\u0002\u0016\u0007\u0016\u0002\u0017\u0007\u0017"+
		"\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001\u0002"+
		"\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0004"+
		"\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004"+
		"\u0001\u0005\u0001\u0005\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007"+
		"\u0001\b\u0001\b\u0001\t\u0001\t\u0001\n\u0001\n\u0001\u000b\u0001\u000b"+
		"\u0001\f\u0001\f\u0001\r\u0001\r\u0001\u000e\u0001\u000e\u0001\u000f\u0001"+
		"\u000f\u0001\u0010\u0001\u0010\u0003\u0010b\b\u0010\u0001\u0010\u0001"+
		"\u0010\u0001\u0010\u0005\u0010g\b\u0010\n\u0010\f\u0010j\t\u0010\u0001"+
		"\u0011\u0004\u0011m\b\u0011\u000b\u0011\f\u0011n\u0001\u0012\u0001\u0012"+
		"\u0001\u0012\u0001\u0012\u0001\u0012\u0005\u0012v\b\u0012\n\u0012\f\u0012"+
		"y\t\u0012\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012"+
		"\u0001\u0013\u0001\u0013\u0001\u0013\u0001\u0013\u0005\u0013\u0084\b\u0013"+
		"\n\u0013\f\u0013\u0087\t\u0013\u0001\u0013\u0001\u0013\u0001\u0013\u0001"+
		"\u0013\u0001\u0013\u0001\u0014\u0001\u0014\u0001\u0014\u0001\u0014\u0005"+
		"\u0014\u0092\b\u0014\n\u0014\f\u0014\u0095\t\u0014\u0001\u0014\u0001\u0014"+
		"\u0001\u0015\u0004\u0015\u009a\b\u0015\u000b\u0015\f\u0015\u009b\u0001"+
		"\u0015\u0001\u0015\u0001\u0016\u0001\u0016\u0001\u0017\u0001\u0017\u0002"+
		"w\u0085\u0000\u0018\u0001\u0001\u0003\u0002\u0005\u0003\u0007\u0004\t"+
		"\u0005\u000b\u0006\r\u0007\u000f\b\u0011\t\u0013\n\u0015\u000b\u0017\f"+
		"\u0019\r\u001b\u000e\u001d\u000f\u001f\u0010!\u0011#\u0012%\u0013\'\u0014"+
		")\u0015+\u0016-\u0000/\u0000\u0001\u0000\u0004\u0002\u0000\n\n\r\r\u0003"+
		"\u0000\t\n\r\r  \u0002\u0000AZaz\u0001\u000009\u00a9\u0000\u0001\u0001"+
		"\u0000\u0000\u0000\u0000\u0003\u0001\u0000\u0000\u0000\u0000\u0005\u0001"+
		"\u0000\u0000\u0000\u0000\u0007\u0001\u0000\u0000\u0000\u0000\t\u0001\u0000"+
		"\u0000\u0000\u0000\u000b\u0001\u0000\u0000\u0000\u0000\r\u0001\u0000\u0000"+
		"\u0000\u0000\u000f\u0001\u0000\u0000\u0000\u0000\u0011\u0001\u0000\u0000"+
		"\u0000\u0000\u0013\u0001\u0000\u0000\u0000\u0000\u0015\u0001\u0000\u0000"+
		"\u0000\u0000\u0017\u0001\u0000\u0000\u0000\u0000\u0019\u0001\u0000\u0000"+
		"\u0000\u0000\u001b\u0001\u0000\u0000\u0000\u0000\u001d\u0001\u0000\u0000"+
		"\u0000\u0000\u001f\u0001\u0000\u0000\u0000\u0000!\u0001\u0000\u0000\u0000"+
		"\u0000#\u0001\u0000\u0000\u0000\u0000%\u0001\u0000\u0000\u0000\u0000\'"+
		"\u0001\u0000\u0000\u0000\u0000)\u0001\u0000\u0000\u0000\u0000+\u0001\u0000"+
		"\u0000\u0000\u00011\u0001\u0000\u0000\u0000\u00035\u0001\u0000\u0000\u0000"+
		"\u0005:\u0001\u0000\u0000\u0000\u0007=\u0001\u0000\u0000\u0000\tB\u0001"+
		"\u0000\u0000\u0000\u000bI\u0001\u0000\u0000\u0000\rK\u0001\u0000\u0000"+
		"\u0000\u000fM\u0001\u0000\u0000\u0000\u0011O\u0001\u0000\u0000\u0000\u0013"+
		"Q\u0001\u0000\u0000\u0000\u0015S\u0001\u0000\u0000\u0000\u0017U\u0001"+
		"\u0000\u0000\u0000\u0019W\u0001\u0000\u0000\u0000\u001bY\u0001\u0000\u0000"+
		"\u0000\u001d[\u0001\u0000\u0000\u0000\u001f]\u0001\u0000\u0000\u0000!"+
		"a\u0001\u0000\u0000\u0000#l\u0001\u0000\u0000\u0000%p\u0001\u0000\u0000"+
		"\u0000\'\u007f\u0001\u0000\u0000\u0000)\u008d\u0001\u0000\u0000\u0000"+
		"+\u0099\u0001\u0000\u0000\u0000-\u009f\u0001\u0000\u0000\u0000/\u00a1"+
		"\u0001\u0000\u0000\u000012\u0005i\u0000\u000023\u0005n\u0000\u000034\u0005"+
		"t\u0000\u00004\u0002\u0001\u0000\u0000\u000056\u0005v\u0000\u000067\u0005"+
		"o\u0000\u000078\u0005i\u0000\u000089\u0005d\u0000\u00009\u0004\u0001\u0000"+
		"\u0000\u0000:;\u0005i\u0000\u0000;<\u0005f\u0000\u0000<\u0006\u0001\u0000"+
		"\u0000\u0000=>\u0005e\u0000\u0000>?\u0005l\u0000\u0000?@\u0005s\u0000"+
		"\u0000@A\u0005e\u0000\u0000A\b\u0001\u0000\u0000\u0000BC\u0005r\u0000"+
		"\u0000CD\u0005e\u0000\u0000DE\u0005t\u0000\u0000EF\u0005u\u0000\u0000"+
		"FG\u0005r\u0000\u0000GH\u0005n\u0000\u0000H\n\u0001\u0000\u0000\u0000"+
		"IJ\u0005=\u0000\u0000J\f\u0001\u0000\u0000\u0000KL\u0005+\u0000\u0000"+
		"L\u000e\u0001\u0000\u0000\u0000MN\u0005-\u0000\u0000N\u0010\u0001\u0000"+
		"\u0000\u0000OP\u0005*\u0000\u0000P\u0012\u0001\u0000\u0000\u0000QR\u0005"+
		"/\u0000\u0000R\u0014\u0001\u0000\u0000\u0000ST\u0005(\u0000\u0000T\u0016"+
		"\u0001\u0000\u0000\u0000UV\u0005)\u0000\u0000V\u0018\u0001\u0000\u0000"+
		"\u0000WX\u0005{\u0000\u0000X\u001a\u0001\u0000\u0000\u0000YZ\u0005}\u0000"+
		"\u0000Z\u001c\u0001\u0000\u0000\u0000[\\\u0005;\u0000\u0000\\\u001e\u0001"+
		"\u0000\u0000\u0000]^\u0005,\u0000\u0000^ \u0001\u0000\u0000\u0000_b\u0003"+
		"-\u0016\u0000`b\u0005_\u0000\u0000a_\u0001\u0000\u0000\u0000a`\u0001\u0000"+
		"\u0000\u0000bh\u0001\u0000\u0000\u0000cg\u0003-\u0016\u0000dg\u0005_\u0000"+
		"\u0000eg\u0003/\u0017\u0000fc\u0001\u0000\u0000\u0000fd\u0001\u0000\u0000"+
		"\u0000fe\u0001\u0000\u0000\u0000gj\u0001\u0000\u0000\u0000hf\u0001\u0000"+
		"\u0000\u0000hi\u0001\u0000\u0000\u0000i\"\u0001\u0000\u0000\u0000jh\u0001"+
		"\u0000\u0000\u0000km\u0003/\u0017\u0000lk\u0001\u0000\u0000\u0000mn\u0001"+
		"\u0000\u0000\u0000nl\u0001\u0000\u0000\u0000no\u0001\u0000\u0000\u0000"+
		"o$\u0001\u0000\u0000\u0000pq\u0005/\u0000\u0000qr\u0005*\u0000\u0000r"+
		"s\u0005*\u0000\u0000sw\u0001\u0000\u0000\u0000tv\t\u0000\u0000\u0000u"+
		"t\u0001\u0000\u0000\u0000vy\u0001\u0000\u0000\u0000wx\u0001\u0000\u0000"+
		"\u0000wu\u0001\u0000\u0000\u0000xz\u0001\u0000\u0000\u0000yw\u0001\u0000"+
		"\u0000\u0000z{\u0005*\u0000\u0000{|\u0005/\u0000\u0000|}\u0001\u0000\u0000"+
		"\u0000}~\u0006\u0012\u0000\u0000~&\u0001\u0000\u0000\u0000\u007f\u0080"+
		"\u0005/\u0000\u0000\u0080\u0081\u0005*\u0000\u0000\u0081\u0085\u0001\u0000"+
		"\u0000\u0000\u0082\u0084\t\u0000\u0000\u0000\u0083\u0082\u0001\u0000\u0000"+
		"\u0000\u0084\u0087\u0001\u0000\u0000\u0000\u0085\u0086\u0001\u0000\u0000"+
		"\u0000\u0085\u0083\u0001\u0000\u0000\u0000\u0086\u0088\u0001\u0000\u0000"+
		"\u0000\u0087\u0085\u0001\u0000\u0000\u0000\u0088\u0089\u0005*\u0000\u0000"+
		"\u0089\u008a\u0005/\u0000\u0000\u008a\u008b\u0001\u0000\u0000\u0000\u008b"+
		"\u008c\u0006\u0013\u0000\u0000\u008c(\u0001\u0000\u0000\u0000\u008d\u008e"+
		"\u0005/\u0000\u0000\u008e\u008f\u0005/\u0000\u0000\u008f\u0093\u0001\u0000"+
		"\u0000\u0000\u0090\u0092\b\u0000\u0000\u0000\u0091\u0090\u0001\u0000\u0000"+
		"\u0000\u0092\u0095\u0001\u0000\u0000\u0000\u0093\u0091\u0001\u0000\u0000"+
		"\u0000\u0093\u0094\u0001\u0000\u0000\u0000\u0094\u0096\u0001\u0000\u0000"+
		"\u0000\u0095\u0093\u0001\u0000\u0000\u0000\u0096\u0097\u0006\u0014\u0000"+
		"\u0000\u0097*\u0001\u0000\u0000\u0000\u0098\u009a\u0007\u0001\u0000\u0000"+
		"\u0099\u0098\u0001\u0000\u0000\u0000\u009a\u009b\u0001\u0000\u0000\u0000"+
		"\u009b\u0099\u0001\u0000\u0000\u0000\u009b\u009c\u0001\u0000\u0000\u0000"+
		"\u009c\u009d\u0001\u0000\u0000\u0000\u009d\u009e\u0006\u0015\u0001\u0000"+
		"\u009e,\u0001\u0000\u0000\u0000\u009f\u00a0\u0007\u0002\u0000\u0000\u00a0"+
		".\u0001\u0000\u0000\u0000\u00a1\u00a2\u0007\u0003\u0000\u0000\u00a20\u0001"+
		"\u0000\u0000\u0000\t\u0000afhnw\u0085\u0093\u009b\u0002\u0000\u0001\u0000"+
		"\u0006\u0000\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}