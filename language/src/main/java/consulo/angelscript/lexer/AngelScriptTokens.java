/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package consulo.angelscript.lexer;

import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.ast.TokenType;

/**
 * The tokens of {@link _AngelScriptLexer}.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public interface AngelScriptTokens {
    IElementType INCLUDE_DIRECTIVE = new AngelScriptTokenType("INCLUDE_DIRECTIVE");
    IElementType IF_DIRECTIVE = new AngelScriptTokenType("IF_DIRECTIVE");
    IElementType ELIF_DIRECTIVE = new AngelScriptTokenType("ELIF_DIRECTIVE");
    IElementType ELSE_DIRECTIVE = new AngelScriptTokenType("ELSE_DIRECTIVE");
    IElementType ENDIF_DIRECTIVE = new AngelScriptTokenType("ENDIF_DIRECTIVE");
    IElementType PRAGMA_DIRECTIVE = new AngelScriptTokenType("PRAGMA_DIRECTIVE");
    IElementType DIRECTIVE = new AngelScriptTokenType("DIRECTIVE");
    IElementType WHITE_SPACE = TokenType.WHITE_SPACE;
    IElementType C_STYLE_COMMENT = new AngelScriptTokenType("C_STYLE_COMMENT");
    IElementType END_OF_LINE_COMMENT = new AngelScriptTokenType("END_OF_LINE_COMMENT");
    IElementType BAD_CHARACTER = TokenType.BAD_CHARACTER;
    IElementType FLOAT_LITERAL = new AngelScriptTokenType("FLOAT_LITERAL");
    IElementType DOUBLE_LITERAL = new AngelScriptTokenType("DOUBLE_LITERAL");
    IElementType INTEGER_LITERAL = new AngelScriptTokenType("INTEGER_LITERAL");
    IElementType HEREDOC_STRING_LITERAL = new AngelScriptTokenType("HEREDOC_STRING_LITERAL");
    // a format string of Hazelight's Angelscript, f"Name {Value :.2f}", in parts: its { } hold code
    IElementType FORMAT_STRING_START = new AngelScriptTokenType("FORMAT_STRING_START");
    IElementType FORMAT_STRING_TEXT = new AngelScriptTokenType("FORMAT_STRING_TEXT");
    IElementType FORMAT_STRING_END = new AngelScriptTokenType("FORMAT_STRING_END");
    IElementType FORMAT_INTERPOLATION_START = new AngelScriptTokenType("FORMAT_INTERPOLATION_START");
    IElementType FORMAT_INTERPOLATION_END = new AngelScriptTokenType("FORMAT_INTERPOLATION_END");
    IElementType FORMAT_SPECIFIER = new AngelScriptTokenType("FORMAT_SPECIFIER");
    IElementType NAME_LITERAL = new AngelScriptTokenType("NAME_LITERAL");
    IElementType CHARACTER_LITERAL = new AngelScriptTokenType("CHARACTER_LITERAL");
    IElementType STRING_LITERAL = new AngelScriptTokenType("STRING_LITERAL");
    IElementType AND_KEYWORD = new AngelScriptTokenType("AND_KEYWORD");
    IElementType AUTO_KEYWORD = new AngelScriptTokenType("AUTO_KEYWORD");
    IElementType BOOL_KEYWORD = new AngelScriptTokenType("BOOL_KEYWORD");
    IElementType BREAK_KEYWORD = new AngelScriptTokenType("BREAK_KEYWORD");
    IElementType CASE_KEYWORD = new AngelScriptTokenType("CASE_KEYWORD");
    IElementType CAST_KEYWORD = new AngelScriptTokenType("CAST_KEYWORD");
    IElementType CATCH_KEYWORD = new AngelScriptTokenType("CATCH_KEYWORD");
    IElementType CLASS_KEYWORD = new AngelScriptTokenType("CLASS_KEYWORD");
    IElementType CONST_KEYWORD = new AngelScriptTokenType("CONST_KEYWORD");
    IElementType CONTINUE_KEYWORD = new AngelScriptTokenType("CONTINUE_KEYWORD");
    IElementType DEFAULT_KEYWORD = new AngelScriptTokenType("DEFAULT_KEYWORD");
    IElementType DO_KEYWORD = new AngelScriptTokenType("DO_KEYWORD");
    IElementType DOUBLE_KEYWORD = new AngelScriptTokenType("DOUBLE_KEYWORD");
    IElementType ELSE_KEYWORD = new AngelScriptTokenType("ELSE_KEYWORD");
    IElementType ENUM_KEYWORD = new AngelScriptTokenType("ENUM_KEYWORD");
    IElementType FALSE_KEYWORD = new AngelScriptTokenType("FALSE_KEYWORD");
    IElementType FLOAT_KEYWORD = new AngelScriptTokenType("FLOAT_KEYWORD");
    IElementType FLOAT32_KEYWORD = new AngelScriptTokenType("FLOAT32_KEYWORD");
    IElementType FLOAT64_KEYWORD = new AngelScriptTokenType("FLOAT64_KEYWORD");
    IElementType FOR_KEYWORD = new AngelScriptTokenType("FOR_KEYWORD");
    IElementType FOREACH_KEYWORD = new AngelScriptTokenType("FOREACH_KEYWORD");
    IElementType FUNCDEF_KEYWORD = new AngelScriptTokenType("FUNCDEF_KEYWORD");
    IElementType IF_KEYWORD = new AngelScriptTokenType("IF_KEYWORD");
    IElementType IMPORT_KEYWORD = new AngelScriptTokenType("IMPORT_KEYWORD");
    IElementType IN_KEYWORD = new AngelScriptTokenType("IN_KEYWORD");
    IElementType INOUT_KEYWORD = new AngelScriptTokenType("INOUT_KEYWORD");
    IElementType INT_KEYWORD = new AngelScriptTokenType("INT_KEYWORD");
    IElementType INT8_KEYWORD = new AngelScriptTokenType("INT8_KEYWORD");
    IElementType INT16_KEYWORD = new AngelScriptTokenType("INT16_KEYWORD");
    IElementType INT32_KEYWORD = new AngelScriptTokenType("INT32_KEYWORD");
    IElementType INT64_KEYWORD = new AngelScriptTokenType("INT64_KEYWORD");
    IElementType INTERFACE_KEYWORD = new AngelScriptTokenType("INTERFACE_KEYWORD");
    IElementType IS_KEYWORD = new AngelScriptTokenType("IS_KEYWORD");
    IElementType MIXIN_KEYWORD = new AngelScriptTokenType("MIXIN_KEYWORD");
    IElementType NAMESPACE_KEYWORD = new AngelScriptTokenType("NAMESPACE_KEYWORD");
    IElementType NOT_KEYWORD = new AngelScriptTokenType("NOT_KEYWORD");
    IElementType NULL_KEYWORD = new AngelScriptTokenType("NULL_KEYWORD");
    IElementType NULLPTR_KEYWORD = new AngelScriptTokenType("NULLPTR_KEYWORD");
    IElementType OR_KEYWORD = new AngelScriptTokenType("OR_KEYWORD");
    IElementType OUT_KEYWORD = new AngelScriptTokenType("OUT_KEYWORD");
    IElementType PRIVATE_KEYWORD = new AngelScriptTokenType("PRIVATE_KEYWORD");
    IElementType PROTECTED_KEYWORD = new AngelScriptTokenType("PROTECTED_KEYWORD");
    IElementType RETURN_KEYWORD = new AngelScriptTokenType("RETURN_KEYWORD");
    IElementType SWITCH_KEYWORD = new AngelScriptTokenType("SWITCH_KEYWORD");
    IElementType TRUE_KEYWORD = new AngelScriptTokenType("TRUE_KEYWORD");
    IElementType TRY_KEYWORD = new AngelScriptTokenType("TRY_KEYWORD");
    IElementType TYPEDEF_KEYWORD = new AngelScriptTokenType("TYPEDEF_KEYWORD");
    IElementType UINT_KEYWORD = new AngelScriptTokenType("UINT_KEYWORD");
    IElementType UINT8_KEYWORD = new AngelScriptTokenType("UINT8_KEYWORD");
    IElementType UINT16_KEYWORD = new AngelScriptTokenType("UINT16_KEYWORD");
    IElementType UINT32_KEYWORD = new AngelScriptTokenType("UINT32_KEYWORD");
    IElementType UINT64_KEYWORD = new AngelScriptTokenType("UINT64_KEYWORD");
    IElementType USING_KEYWORD = new AngelScriptTokenType("USING_KEYWORD");
    IElementType VOID_KEYWORD = new AngelScriptTokenType("VOID_KEYWORD");
    IElementType WHILE_KEYWORD = new AngelScriptTokenType("WHILE_KEYWORD");
    IElementType XOR_KEYWORD = new AngelScriptTokenType("XOR_KEYWORD");
    IElementType ABSTRACT_KEYWORD = new AngelScriptTokenType("ABSTRACT_KEYWORD");
    IElementType DELETE_KEYWORD = new AngelScriptTokenType("DELETE_KEYWORD");
    IElementType EXPLICIT_KEYWORD = new AngelScriptTokenType("EXPLICIT_KEYWORD");
    IElementType EXTERNAL_KEYWORD = new AngelScriptTokenType("EXTERNAL_KEYWORD");
    IElementType FINAL_KEYWORD = new AngelScriptTokenType("FINAL_KEYWORD");
    IElementType FUNCTION_KEYWORD = new AngelScriptTokenType("FUNCTION_KEYWORD");
    IElementType OVERRIDE_KEYWORD = new AngelScriptTokenType("OVERRIDE_KEYWORD");
    IElementType PROPERTY_KEYWORD = new AngelScriptTokenType("PROPERTY_KEYWORD");
    IElementType SHARED_KEYWORD = new AngelScriptTokenType("SHARED_KEYWORD");
    IElementType SUPER_KEYWORD = new AngelScriptTokenType("SUPER_KEYWORD");
    IElementType THIS_KEYWORD = new AngelScriptTokenType("THIS_KEYWORD");

    // the lexer reads these as names - a getter named get is common - and the parser remaps them where they are keywords
    IElementType GET_KEYWORD = new AngelScriptTokenType("GET_KEYWORD");
    IElementType SET_KEYWORD = new AngelScriptTokenType("SET_KEYWORD");
    IElementType FROM_KEYWORD = new AngelScriptTokenType("FROM_KEYWORD");
    // and the words of Hazelight's Angelscript for Unreal Engine
    IElementType STRUCT_KEYWORD = new AngelScriptTokenType("STRUCT_KEYWORD");
    IElementType EVENT_KEYWORD = new AngelScriptTokenType("EVENT_KEYWORD");
    IElementType DELEGATE_KEYWORD = new AngelScriptTokenType("DELEGATE_KEYWORD");
    IElementType ACCESS_KEYWORD = new AngelScriptTokenType("ACCESS_KEYWORD");
    IElementType IDENTIFIER = new AngelScriptTokenType("IDENTIFIER");
    IElementType ELLIPSIS = new AngelScriptTokenType("ELLIPSIS");
    IElementType COLONCOLON = new AngelScriptTokenType("COLONCOLON");
    IElementType NOT_IS_KEYWORD = new AngelScriptTokenType("NOT_IS_KEYWORD");
    IElementType PLUSPLUS = new AngelScriptTokenType("PLUSPLUS");
    IElementType MINUSMINUS = new AngelScriptTokenType("MINUSMINUS");
    IElementType ASTERISKASTERISK = new AngelScriptTokenType("ASTERISKASTERISK");
    IElementType EQEQ = new AngelScriptTokenType("EQEQ");
    IElementType NE = new AngelScriptTokenType("NE");
    IElementType LE = new AngelScriptTokenType("LE");
    IElementType GE = new AngelScriptTokenType("GE");
    IElementType ANDAND = new AngelScriptTokenType("ANDAND");
    IElementType OROR = new AngelScriptTokenType("OROR");
    IElementType XORXOR = new AngelScriptTokenType("XORXOR");
    IElementType LTLT = new AngelScriptTokenType("LTLT");
    IElementType PLUSEQ = new AngelScriptTokenType("PLUSEQ");
    IElementType MINUSEQ = new AngelScriptTokenType("MINUSEQ");
    IElementType ASTERISKEQ = new AngelScriptTokenType("ASTERISKEQ");
    IElementType ASTERISKASTERISKEQ = new AngelScriptTokenType("ASTERISKASTERISKEQ");
    IElementType DIVEQ = new AngelScriptTokenType("DIVEQ");
    IElementType PERCEQ = new AngelScriptTokenType("PERCEQ");
    IElementType ANDEQ = new AngelScriptTokenType("ANDEQ");
    IElementType OREQ = new AngelScriptTokenType("OREQ");
    IElementType XOREQ = new AngelScriptTokenType("XOREQ");
    IElementType LTLTEQ = new AngelScriptTokenType("LTLTEQ");
    IElementType GTGTEQ = new AngelScriptTokenType("GTGTEQ");
    IElementType GTGTGTEQ = new AngelScriptTokenType("GTGTGTEQ");
    IElementType LPARENTH = new AngelScriptTokenType("LPARENTH");
    IElementType RPARENTH = new AngelScriptTokenType("RPARENTH");
    IElementType LBRACE = new AngelScriptTokenType("LBRACE");
    IElementType RBRACE = new AngelScriptTokenType("RBRACE");
    IElementType LBRACKET = new AngelScriptTokenType("LBRACKET");
    IElementType RBRACKET = new AngelScriptTokenType("RBRACKET");
    IElementType SEMICOLON = new AngelScriptTokenType("SEMICOLON");
    IElementType COMMA = new AngelScriptTokenType("COMMA");
    IElementType DOT = new AngelScriptTokenType("DOT");
    IElementType EQ = new AngelScriptTokenType("EQ");
    IElementType EXCL = new AngelScriptTokenType("EXCL");
    IElementType TILDE = new AngelScriptTokenType("TILDE");
    IElementType QUEST = new AngelScriptTokenType("QUEST");
    IElementType COLON = new AngelScriptTokenType("COLON");
    IElementType PLUS = new AngelScriptTokenType("PLUS");
    IElementType MINUS = new AngelScriptTokenType("MINUS");
    IElementType ASTERISK = new AngelScriptTokenType("ASTERISK");
    IElementType DIV = new AngelScriptTokenType("DIV");
    IElementType PERC = new AngelScriptTokenType("PERC");
    IElementType AND = new AngelScriptTokenType("AND");
    IElementType OR = new AngelScriptTokenType("OR");
    IElementType XOR = new AngelScriptTokenType("XOR");
    IElementType LT = new AngelScriptTokenType("LT");
    IElementType GT = new AngelScriptTokenType("GT");
    IElementType AT = new AngelScriptTokenType("AT");

    /**
     * The reserved words - never a name.
     */
    TokenSet RESERVED_KEYWORDS = TokenSet.create(
        AND_KEYWORD,
        AUTO_KEYWORD,
        BOOL_KEYWORD,
        BREAK_KEYWORD,
        CASE_KEYWORD,
        CAST_KEYWORD,
        CATCH_KEYWORD,
        CLASS_KEYWORD,
        CONST_KEYWORD,
        CONTINUE_KEYWORD,
        DEFAULT_KEYWORD,
        DO_KEYWORD,
        DOUBLE_KEYWORD,
        ELSE_KEYWORD,
        ENUM_KEYWORD,
        FALSE_KEYWORD,
        FLOAT_KEYWORD,
        FLOAT32_KEYWORD,
        FLOAT64_KEYWORD,
        FOR_KEYWORD,
        FOREACH_KEYWORD,
        FUNCDEF_KEYWORD,
        IF_KEYWORD,
        IMPORT_KEYWORD,
        IN_KEYWORD,
        INOUT_KEYWORD,
        INT_KEYWORD,
        INT8_KEYWORD,
        INT16_KEYWORD,
        INT32_KEYWORD,
        INT64_KEYWORD,
        INTERFACE_KEYWORD,
        IS_KEYWORD,
        MIXIN_KEYWORD,
        NAMESPACE_KEYWORD,
        NOT_KEYWORD,
        NULL_KEYWORD,
        NULLPTR_KEYWORD,
        OR_KEYWORD,
        OUT_KEYWORD,
        PRIVATE_KEYWORD,
        PROTECTED_KEYWORD,
        RETURN_KEYWORD,
        SWITCH_KEYWORD,
        TRUE_KEYWORD,
        TRY_KEYWORD,
        TYPEDEF_KEYWORD,
        UINT_KEYWORD,
        UINT8_KEYWORD,
        UINT16_KEYWORD,
        UINT32_KEYWORD,
        UINT64_KEYWORD,
        USING_KEYWORD,
        VOID_KEYWORD,
        WHILE_KEYWORD,
        XOR_KEYWORD,
        NOT_IS_KEYWORD
    );

    /**
     * Words that are keywords only where they mean something - {@code final} after a class name - and names elsewhere.
     */
    TokenSet SOFT_KEYWORDS = TokenSet.create(
        ABSTRACT_KEYWORD,
        DELETE_KEYWORD,
        EXPLICIT_KEYWORD,
        EXTERNAL_KEYWORD,
        FINAL_KEYWORD,
        FUNCTION_KEYWORD,
        OVERRIDE_KEYWORD,
        PROPERTY_KEYWORD,
        SHARED_KEYWORD,
        SUPER_KEYWORD,
        THIS_KEYWORD,
        GET_KEYWORD,
        SET_KEYWORD,
        FROM_KEYWORD,
        STRUCT_KEYWORD,
        EVENT_KEYWORD,
        DELEGATE_KEYWORD,
        ACCESS_KEYWORD
    );

    /**
     * All words the lexer reads as keywords.
     */
    TokenSet KEYWORDS = TokenSet.orSet(RESERVED_KEYWORDS, SOFT_KEYWORDS);

    /**
     * The preprocessor directives - the {@code #} and its name.
     */
    TokenSet DIRECTIVES = TokenSet.create(
        INCLUDE_DIRECTIVE,
        IF_DIRECTIVE,
        ELIF_DIRECTIVE,
        ELSE_DIRECTIVE,
        ENDIF_DIRECTIVE,
        PRAGMA_DIRECTIVE,
        DIRECTIVE
    );

    /**
     * Comments.
     */
    TokenSet COMMENTS = TokenSet.create(
        C_STYLE_COMMENT,
        END_OF_LINE_COMMENT
    );

    /**
     * String literals - single quoted ones too, which are strings unless the engine reads them as characters.
     */
    TokenSet STRINGS = TokenSet.create(
        STRING_LITERAL,
        CHARACTER_LITERAL,
        HEREDOC_STRING_LITERAL,
        NAME_LITERAL
    );

    /**
     * The text of a format string, around the code of its { }.
     */
    TokenSet FORMAT_STRING_PARTS = TokenSet.create(
        FORMAT_STRING_START,
        FORMAT_STRING_TEXT,
        FORMAT_STRING_END
    );

    /**
     * Number literals.
     */
    TokenSet NUMBERS = TokenSet.create(
        INTEGER_LITERAL,
        FLOAT_LITERAL,
        DOUBLE_LITERAL
    );

    /**
     * Operators.
     */
    TokenSet OPERATORS = TokenSet.create(
        ELLIPSIS,
        COLONCOLON,
        PLUSPLUS,
        MINUSMINUS,
        ASTERISKASTERISK,
        EQEQ,
        NE,
        LE,
        GE,
        ANDAND,
        OROR,
        XORXOR,
        LTLT,
        PLUSEQ,
        MINUSEQ,
        ASTERISKEQ,
        ASTERISKASTERISKEQ,
        DIVEQ,
        PERCEQ,
        ANDEQ,
        OREQ,
        XOREQ,
        LTLTEQ,
        GTGTEQ,
        GTGTGTEQ,
        EQ,
        EXCL,
        TILDE,
        QUEST,
        COLON,
        PLUS,
        MINUS,
        ASTERISK,
        DIV,
        PERC,
        AND,
        OR,
        XOR,
        LT,
        GT,
        AT
    );
}
