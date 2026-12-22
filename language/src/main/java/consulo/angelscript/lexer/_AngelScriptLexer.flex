/* It's an automatically generated code. Do not modify it. */
package consulo.angelscript.lexer;

import consulo.language.ast.IElementType;
import consulo.language.lexer.FlexLexer;

@SuppressWarnings({"ALL"})
@org.jspecify.annotations.NullUnmarked
%%

%{
  // start of the heredoc string being lexed
  private int myHeredocStart;

  // how deep in the { } of the expression of a format string the lexer is, and of the expressions around it
  private int myFormatDepth;
  private final java.util.ArrayDeque<Integer> myOuterFormatDepths = new java.util.ArrayDeque<>();

  public _AngelScriptLexer() {
    this((java.io.Reader)null);
  }

  // a directive is a # first on its line, after nothing but blanks
  private boolean isFirstOnLine() {
    for (int i = zzStartRead - 1; i >= 0; i--) {
      char c = zzBuffer.charAt(i);
      if (c == '\n' || c == '\r') {
        return true;
      }
      if (c != ' ' && c != '\t' && c != '\f') {
        return false;
      }
    }
    return true;
  }

  private IElementType directive(String text) {
    String name = text.substring(1).trim();
    switch (name) {
      case "include": return AngelScriptTokens.INCLUDE_DIRECTIVE;
      case "if": return AngelScriptTokens.IF_DIRECTIVE;
      case "elif": return AngelScriptTokens.ELIF_DIRECTIVE;
      case "else": return AngelScriptTokens.ELSE_DIRECTIVE;
      case "endif": return AngelScriptTokens.ENDIF_DIRECTIVE;
      case "pragma": return AngelScriptTokens.PRAGMA_DIRECTIVE;
      default: return AngelScriptTokens.DIRECTIVE;
    }
  }
%}

%unicode
%public
%class _AngelScriptLexer
%implements FlexLexer
%function advance
%type IElementType
%eof{  return;
%eof}

// the rest of a directive line, lexed as code; the line end closes it
%state DIRECTIVE
%xstate HEREDOC
// f"Name {Value ? "yes" : "no" :>10}": the text of a format string, and the code of its { }, lexed as code
%xstate FORMAT_STRING
%state FORMAT_EXPRESSION

BLANK=[\ \t\f]
NEW_LINE=\r\n|\r|\n

IDENTIFIER=[_[:letter:]][_[:letter:][:digit:]]*
IDENTIFIER_PART=[_[:letter:][:digit:]]

C_STYLE_COMMENT="/*""*"*("/"|([^"/""*"]{COMMENT_TAIL}))?
COMMENT_TAIL=([^"*"]*("*"+[^"*""/"])?)*("*"+"/")?
END_OF_LINE_COMMENT="/""/"[^\r\n]*

// ' separates digits when the engine allows it
DECIMAL_DIGITS=[0-9]([0-9']*[0-9])?
HEX_DIGITS=[0-9a-fA-F]([0-9a-fA-F']*[0-9a-fA-F])?
BINARY_DIGITS=[01]([01']*[01])?
OCTAL_DIGITS=[0-7]([0-7']*[0-7])?
INTEGER_LITERAL={DECIMAL_DIGITS}|0[xX]{HEX_DIGITS}|0[bB]{BINARY_DIGITS}|0[oO]{OCTAL_DIGITS}|0[dD]{DECIMAL_DIGITS}

EXPONENT=[eE][+-]?[0-9]+
DECIMAL_FLOAT=({DECIMAL_DIGITS}"."{DECIMAL_DIGITS}?{EXPONENT}?)|("."{DECIMAL_DIGITS}{EXPONENT}?)|({DECIMAL_DIGITS}{EXPONENT})
FLOAT_LITERAL={DECIMAL_FLOAT}[fF]
DOUBLE_LITERAL={DECIMAL_FLOAT}

ESCAPE_SEQUENCE=\\[^\r\n]

// the specifier ending the expression of a format string, as Hazelight's preprocessor reads it: {Value :.3f},
// {Name :_<40}, {Value =} and {Value =:.0f}
FORMAT_SPEC_CHAR=[0-9dxXbconeEfFgG%,.\-+(#]
FORMAT_ALIGN=[^{}\"\r\n]?[<>\^=]
FORMAT_SPECIFIER=("="{BLANK}*)?":"{FORMAT_ALIGN}?{FORMAT_SPEC_CHAR}*{BLANK}*|"="{BLANK}*
// a string, or a character when the engine reads single quotes so
CHARACTER_LITERAL="'"([^\\\'\r\n]|{ESCAPE_SEQUENCE})*("'"|\\)?
STRING_LITERAL=\"([^\\\"\r\n]|{ESCAPE_SEQUENCE})*(\"|\\)?

%%

<YYINITIAL> ({BLANK}|{NEW_LINE})+ { return AngelScriptTokens.WHITE_SPACE; }
<DIRECTIVE> {BLANK}+ { return AngelScriptTokens.WHITE_SPACE; }
// a backslash at the end of a line continues the directive on the next one
<DIRECTIVE> \\{BLANK}*{NEW_LINE} { return AngelScriptTokens.WHITE_SPACE; }
<DIRECTIVE> {NEW_LINE} { yybegin(YYINITIAL); return AngelScriptTokens.WHITE_SPACE; }

{C_STYLE_COMMENT} {
    if (yystate() == DIRECTIVE && (yytext().toString().indexOf('\n') >= 0 || yytext().toString().indexOf('\r') >= 0)) {
      yybegin(YYINITIAL);
    }
    return AngelScriptTokens.C_STYLE_COMMENT;
  }
{END_OF_LINE_COMMENT} { return AngelScriptTokens.END_OF_LINE_COMMENT; }

"#"{BLANK}*{IDENTIFIER}? {
    if (!isFirstOnLine()) {
      yypushback(yylength() - 1);
      return AngelScriptTokens.BAD_CHARACTER;
    }
    yybegin(DIRECTIVE);
    return directive(yytext().toString());
  }

// a float first: 1e3 reads as much as an integer 1 and a name e3 would
{FLOAT_LITERAL} { return AngelScriptTokens.FLOAT_LITERAL; }
{DOUBLE_LITERAL} { return AngelScriptTokens.DOUBLE_LITERAL; }
{INTEGER_LITERAL} { return AngelScriptTokens.INTEGER_LITERAL; }

\"\"\" {
    myHeredocStart = getTokenStart();
    yybegin(HEREDOC);
  }

<HEREDOC> \"\"\" {
    yybegin(YYINITIAL);
    zzStartRead = myHeredocStart;
    return AngelScriptTokens.HEREDOC_STRING_LITERAL;
  }
<HEREDOC> [^\"]+|\" { }
<HEREDOC> <<EOF>> {
    yybegin(YYINITIAL);
    zzStartRead = myHeredocStart;
    return AngelScriptTokens.HEREDOC_STRING_LITERAL;
  }

// Hazelight's Angelscript: f"{Value}" formats, n"Name" is an FName
f\" {
    if (yystate() == FORMAT_EXPRESSION) {
      myOuterFormatDepths.push(myFormatDepth);
    }
    else {
      myOuterFormatDepths.clear();
    }
    yybegin(FORMAT_STRING);
    return AngelScriptTokens.FORMAT_STRING_START;
  }
n{STRING_LITERAL} { return AngelScriptTokens.NAME_LITERAL; }

// {{ and }} are the braces themselves
<FORMAT_STRING> ([^\"{}\\\r\n]|{ESCAPE_SEQUENCE}|"{{"|"}}"|"}")+ { return AngelScriptTokens.FORMAT_STRING_TEXT; }
<FORMAT_STRING> "{" {
    myFormatDepth = 0;
    yybegin(FORMAT_EXPRESSION);
    return AngelScriptTokens.FORMAT_INTERPOLATION_START;
  }
<FORMAT_STRING> \" {
    if (myOuterFormatDepths.isEmpty()) {
      yybegin(YYINITIAL);
    }
    else {
      myFormatDepth = myOuterFormatDepths.pop();
      yybegin(FORMAT_EXPRESSION);
    }
    return AngelScriptTokens.FORMAT_STRING_END;
  }
<FORMAT_STRING> \\ { return AngelScriptTokens.FORMAT_STRING_TEXT; }
// not closed on its line
<FORMAT_STRING> {NEW_LINE} { yybegin(YYINITIAL); return AngelScriptTokens.WHITE_SPACE; }

<FORMAT_EXPRESSION> ({BLANK}|{NEW_LINE})+ { return AngelScriptTokens.WHITE_SPACE; }
<FORMAT_EXPRESSION> {FORMAT_SPECIFIER} / "}" {
    if (myFormatDepth == 0) {
      return AngelScriptTokens.FORMAT_SPECIFIER;
    }
    // the : of a ternary, the = of an assignment, deeper in { }
    yypushback(yylength() - 1);
    return yycharat(0) == ':' ? AngelScriptTokens.COLON : AngelScriptTokens.EQ;
  }
<FORMAT_EXPRESSION> "{" { myFormatDepth++; return AngelScriptTokens.LBRACE; }
<FORMAT_EXPRESSION> "}" {
    if (myFormatDepth > 0) {
      myFormatDepth--;
      return AngelScriptTokens.RBRACE;
    }
    yybegin(FORMAT_STRING);
    return AngelScriptTokens.FORMAT_INTERPOLATION_END;
  }

{CHARACTER_LITERAL} { return AngelScriptTokens.CHARACTER_LITERAL; }
{STRING_LITERAL} { return AngelScriptTokens.STRING_LITERAL; }

"and" { return AngelScriptTokens.AND_KEYWORD; }
"auto" { return AngelScriptTokens.AUTO_KEYWORD; }
"bool" { return AngelScriptTokens.BOOL_KEYWORD; }
"break" { return AngelScriptTokens.BREAK_KEYWORD; }
"case" { return AngelScriptTokens.CASE_KEYWORD; }
"cast" { return AngelScriptTokens.CAST_KEYWORD; }
"Cast" { return AngelScriptTokens.CAST_KEYWORD; }
"catch" { return AngelScriptTokens.CATCH_KEYWORD; }
"class" { return AngelScriptTokens.CLASS_KEYWORD; }
"const" { return AngelScriptTokens.CONST_KEYWORD; }
"continue" { return AngelScriptTokens.CONTINUE_KEYWORD; }
"default" { return AngelScriptTokens.DEFAULT_KEYWORD; }
"do" { return AngelScriptTokens.DO_KEYWORD; }
"double" { return AngelScriptTokens.DOUBLE_KEYWORD; }
"else" { return AngelScriptTokens.ELSE_KEYWORD; }
"enum" { return AngelScriptTokens.ENUM_KEYWORD; }
"false" { return AngelScriptTokens.FALSE_KEYWORD; }
"float" { return AngelScriptTokens.FLOAT_KEYWORD; }
"float32" { return AngelScriptTokens.FLOAT32_KEYWORD; }
"float64" { return AngelScriptTokens.FLOAT64_KEYWORD; }
"for" { return AngelScriptTokens.FOR_KEYWORD; }
"foreach" { return AngelScriptTokens.FOREACH_KEYWORD; }
"funcdef" { return AngelScriptTokens.FUNCDEF_KEYWORD; }
"if" { return AngelScriptTokens.IF_KEYWORD; }
"import" { return AngelScriptTokens.IMPORT_KEYWORD; }
"in" { return AngelScriptTokens.IN_KEYWORD; }
"inout" { return AngelScriptTokens.INOUT_KEYWORD; }
"int" { return AngelScriptTokens.INT_KEYWORD; }
"int8" { return AngelScriptTokens.INT8_KEYWORD; }
"int16" { return AngelScriptTokens.INT16_KEYWORD; }
"int32" { return AngelScriptTokens.INT32_KEYWORD; }
"int64" { return AngelScriptTokens.INT64_KEYWORD; }
"interface" { return AngelScriptTokens.INTERFACE_KEYWORD; }
"is" { return AngelScriptTokens.IS_KEYWORD; }
"mixin" { return AngelScriptTokens.MIXIN_KEYWORD; }
"namespace" { return AngelScriptTokens.NAMESPACE_KEYWORD; }
"not" { return AngelScriptTokens.NOT_KEYWORD; }
"null" { return AngelScriptTokens.NULL_KEYWORD; }
"nullptr" { return AngelScriptTokens.NULLPTR_KEYWORD; }
"or" { return AngelScriptTokens.OR_KEYWORD; }
"out" { return AngelScriptTokens.OUT_KEYWORD; }
"private" { return AngelScriptTokens.PRIVATE_KEYWORD; }
"protected" { return AngelScriptTokens.PROTECTED_KEYWORD; }
"return" { return AngelScriptTokens.RETURN_KEYWORD; }
"switch" { return AngelScriptTokens.SWITCH_KEYWORD; }
"true" { return AngelScriptTokens.TRUE_KEYWORD; }
"try" { return AngelScriptTokens.TRY_KEYWORD; }
"typedef" { return AngelScriptTokens.TYPEDEF_KEYWORD; }
"uint" { return AngelScriptTokens.UINT_KEYWORD; }
"uint8" { return AngelScriptTokens.UINT8_KEYWORD; }
"uint16" { return AngelScriptTokens.UINT16_KEYWORD; }
"uint32" { return AngelScriptTokens.UINT32_KEYWORD; }
"uint64" { return AngelScriptTokens.UINT64_KEYWORD; }
"using" { return AngelScriptTokens.USING_KEYWORD; }
"void" { return AngelScriptTokens.VOID_KEYWORD; }
"while" { return AngelScriptTokens.WHILE_KEYWORD; }
"xor" { return AngelScriptTokens.XOR_KEYWORD; }

// words that are keywords only where they mean something, and names elsewhere; get, set and from are left names
"abstract" { return AngelScriptTokens.ABSTRACT_KEYWORD; }
"delete" { return AngelScriptTokens.DELETE_KEYWORD; }
"explicit" { return AngelScriptTokens.EXPLICIT_KEYWORD; }
"external" { return AngelScriptTokens.EXTERNAL_KEYWORD; }
"final" { return AngelScriptTokens.FINAL_KEYWORD; }
"function" { return AngelScriptTokens.FUNCTION_KEYWORD; }
"override" { return AngelScriptTokens.OVERRIDE_KEYWORD; }
"property" { return AngelScriptTokens.PROPERTY_KEYWORD; }
"shared" { return AngelScriptTokens.SHARED_KEYWORD; }
"super" { return AngelScriptTokens.SUPER_KEYWORD; }
"this" { return AngelScriptTokens.THIS_KEYWORD; }

{IDENTIFIER} { return AngelScriptTokens.IDENTIFIER; }

"..." { return AngelScriptTokens.ELLIPSIS; }
"::" { return AngelScriptTokens.COLONCOLON; }

// !is is one operator, but !isValid is a not before a name
"!is" / [^_[:letter:][:digit:]] { return AngelScriptTokens.NOT_IS_KEYWORD; }

"++" { return AngelScriptTokens.PLUSPLUS; }
"--" { return AngelScriptTokens.MINUSMINUS; }
"**" { return AngelScriptTokens.ASTERISKASTERISK; }
"==" { return AngelScriptTokens.EQEQ; }
"!=" { return AngelScriptTokens.NE; }
"<=" { return AngelScriptTokens.LE; }
">=" { return AngelScriptTokens.GE; }
"&&" { return AngelScriptTokens.ANDAND; }
"||" { return AngelScriptTokens.OROR; }
"^^" { return AngelScriptTokens.XORXOR; }
"<<" { return AngelScriptTokens.LTLT; }
// no >> or >>>: those are two or three >, which the parser joins, so array<array<int>> closes both lists

"+=" { return AngelScriptTokens.PLUSEQ; }
"-=" { return AngelScriptTokens.MINUSEQ; }
"*=" { return AngelScriptTokens.ASTERISKEQ; }
"**=" { return AngelScriptTokens.ASTERISKASTERISKEQ; }
"/=" { return AngelScriptTokens.DIVEQ; }
"%=" { return AngelScriptTokens.PERCEQ; }
"&=" { return AngelScriptTokens.ANDEQ; }
"|=" { return AngelScriptTokens.OREQ; }
"^=" { return AngelScriptTokens.XOREQ; }
"<<=" { return AngelScriptTokens.LTLTEQ; }
">>=" { return AngelScriptTokens.GTGTEQ; }
">>>=" { return AngelScriptTokens.GTGTGTEQ; }

"(" { return AngelScriptTokens.LPARENTH; }
")" { return AngelScriptTokens.RPARENTH; }
"{" { return AngelScriptTokens.LBRACE; }
"}" { return AngelScriptTokens.RBRACE; }
"[" { return AngelScriptTokens.LBRACKET; }
"]" { return AngelScriptTokens.RBRACKET; }
";" { return AngelScriptTokens.SEMICOLON; }
"," { return AngelScriptTokens.COMMA; }
"." { return AngelScriptTokens.DOT; }

"=" { return AngelScriptTokens.EQ; }
"!" { return AngelScriptTokens.EXCL; }
"~" { return AngelScriptTokens.TILDE; }
"?" { return AngelScriptTokens.QUEST; }
":" { return AngelScriptTokens.COLON; }
"+" { return AngelScriptTokens.PLUS; }
"-" { return AngelScriptTokens.MINUS; }
"*" { return AngelScriptTokens.ASTERISK; }
"/" { return AngelScriptTokens.DIV; }
"%" { return AngelScriptTokens.PERC; }
"&" { return AngelScriptTokens.AND; }
"|" { return AngelScriptTokens.OR; }
"^" { return AngelScriptTokens.XOR; }
"<" { return AngelScriptTokens.LT; }
">" { return AngelScriptTokens.GT; }
"@" { return AngelScriptTokens.AT; }

[^] { return AngelScriptTokens.BAD_CHARACTER; }
