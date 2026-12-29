grammar CymbolSimple;

@header {
package antlr;
}
prog
    : (funcDef | decl)* EOF
    ;

funcDef
    : t=retType ID LPAREN params? RPAREN
      { System.out.println("[函数定义] " + $t.text + " " + $ID.text); }
      block
    ;

retType
    : INT_KW
    | VOID_KW
    ;

params
    : param (COMMA param)*
    ;

param
    : INT_KW ID
    ;
decl
    : INT_KW ID ASSIGN e=expr SEMI { System.out.println("[变量定义] int " + $ID.text + " = " + $e.value); }
    | INT_KW ID SEMI { System.out.println("[变量定义] int " + $ID.text); }
    ;
block
    : LBRACE { System.out.println("[语句块] 进入"); }
      stat*
      RBRACE { System.out.println("[语句块] 离开"); }
    ;

stat
    : block                                                               #BlockStat
    | decl                                                                #DeclStat
    | ID ASSIGN e=expr SEMI
      { System.out.println("[赋值] " + $ID.text + " = " + $e.value); }
      #AssignStat
    | ID LPAREN args? RPAREN SEMI
      { System.out.println("[函数调用] " + $ID.text); }
      #CallStat
    | IF LPAREN e=expr RPAREN
      { System.out.println("[分支] if，条件 = " + $e.value); }
      stat (ELSE stat)?
      #IfStat
    | RETURN expr? SEMI
      { System.out.println("[返回]"); }
      #ReturnStat
    | expr SEMI                                                           #ExprStat
    | SEMI                                                                #EmptyStat
    ;

args
    : expr (COMMA expr)*
    ;
expr returns [int value]
    : l=expr op=(MUL | DIV) r=expr
      {
        $value = $op.text.equals("*") ? $l.value * $r.value
                                      : ($r.value == 0 ? 0 : $l.value / $r.value);
        System.out.println("[四则运算] " + $l.value + " " + $op.text
                + " " + $r.value + " = " + $value);
      }
      #MulDil
    | l=expr op=(ADD | SUB) r=expr
      {
        $value = $op.text.equals("+") ? $l.value + $r.value : $l.value - $r.value;
        System.out.println("[四则运算] " + $l.value + " " + $op.text
                + " " + $r.value + " = " + $value);
      }
      #AddSub
    | LPAREN e=expr RPAREN
      { $value = $e.value; }
      #ParenExpr
    | ID LPAREN args? RPAREN
      { $value = 0; }
      #callExpr
    | ID
      { $value = 0; }
      #VarRef
    | INT
      { $value = Integer.parseInt($INT.text); }
      #IntLit
    ;

INT_KW     : 'int';
VOID_KW    : 'void';
IF         : 'if';
ELSE       : 'else';
RETURN     : 'return';

ASSIGN     : '=';
ADD        : '+';
SUB        : '-';
MUL        : '*';
DIV        : '/';
LPAREN     : '(';
RPAREN     : ')';
LBRACE     : '{';
RBRACE     : '}';
SEMI       : ';';
COMMA      : ',';
ID         : (LETTER | '_') (LETTER | '_' | DIGIT)*
           ;
INT        : DIGIT+
           ;
DOC_COMMENT   : '/**' .*? '*/'   -> channel(HIDDEN) ;
BLOCK_COMMENT : '/*' .*? '*/'    -> channel(HIDDEN) ;
LINE_COMMENT  : '//' ~[\r\n]*    -> channel(HIDDEN) ;
WS            : [ \t\r\n]+       -> skip ;

fragment LETTER : [a-zA-Z];
fragment DIGIT  : [0-9];
