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
package consulo.angelscript.editor.highlight;

import consulo.angelscript.lexer.AngelScriptLexer;
import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.codeEditor.DefaultLanguageHighlighterColors;
import consulo.codeEditor.HighlighterColors;
import consulo.colorScheme.TextAttributesKey;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.editor.highlight.SyntaxHighlighterBase;
import consulo.language.lexer.Lexer;

import java.util.HashMap;
import java.util.Map;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptSyntaxHighlighter extends SyntaxHighlighterBase {
    public static final TextAttributesKey KEYWORD =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.KEYWORD", DefaultLanguageHighlighterColors.KEYWORD);
    public static final TextAttributesKey NUMBER =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.NUMBER", DefaultLanguageHighlighterColors.NUMBER);
    public static final TextAttributesKey STRING =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.STRING", DefaultLanguageHighlighterColors.STRING);
    public static final TextAttributesKey LINE_COMMENT =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
    public static final TextAttributesKey BLOCK_COMMENT =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT);
    public static final TextAttributesKey FORMAT_INTERPOLATION =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.FORMAT_INTERPOLATION", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE);
    public static final TextAttributesKey PREPROCESSOR_DIRECTIVE =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.PREPROCESSOR_DIRECTIVE", DefaultLanguageHighlighterColors.MACRO_KEYWORD);
    public static final TextAttributesKey SPECIFIER =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.SPECIFIER", DefaultLanguageHighlighterColors.METADATA);
    public static final TextAttributesKey OPERATION_SIGN =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.OPERATION_SIGN", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    public static final TextAttributesKey HANDLE =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.HANDLE", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    public static final TextAttributesKey PARENTHESES =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES);
    public static final TextAttributesKey BRACES =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.BRACES", DefaultLanguageHighlighterColors.BRACES);
    public static final TextAttributesKey BRACKETS =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.BRACKETS", DefaultLanguageHighlighterColors.BRACKETS);
    public static final TextAttributesKey COMMA =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.COMMA", DefaultLanguageHighlighterColors.COMMA);
    public static final TextAttributesKey DOT =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.DOT", DefaultLanguageHighlighterColors.DOT);
    public static final TextAttributesKey SEMICOLON =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON);
    public static final TextAttributesKey BAD_CHARACTER =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.BAD_CHARACTER", HighlighterColors.BAD_CHARACTER);

    // semantic: what a name declares or resolves to, set by AngelScriptHighlightVisitor
    public static final TextAttributesKey CLASS_NAME =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.CLASS_NAME", DefaultLanguageHighlighterColors.CLASS_NAME);
    public static final TextAttributesKey INTERFACE_NAME =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.INTERFACE_NAME", DefaultLanguageHighlighterColors.INTERFACE_NAME);
    public static final TextAttributesKey ENUM_NAME =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.ENUM_NAME", DefaultLanguageHighlighterColors.CLASS_NAME);
    public static final TextAttributesKey TYPE_ALIAS =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.TYPE_ALIAS", DefaultLanguageHighlighterColors.TYPE_ALIAS_NAME);
    public static final TextAttributesKey TEMPLATE_PARAMETER =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.TEMPLATE_PARAMETER", DefaultLanguageHighlighterColors.TYPE_ALIAS_NAME);
    public static final TextAttributesKey NAMESPACE =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.NAMESPACE", DefaultLanguageHighlighterColors.CLASS_REFERENCE);
    public static final TextAttributesKey CONSTANT =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.CONSTANT", DefaultLanguageHighlighterColors.STATIC_FIELD);
    public static final TextAttributesKey STATIC_FIELD =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.STATIC_FIELD", DefaultLanguageHighlighterColors.STATIC_FIELD);
    public static final TextAttributesKey FIELD =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.FIELD", DefaultLanguageHighlighterColors.INSTANCE_FIELD);
    public static final TextAttributesKey PROPERTY =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.PROPERTY", DefaultLanguageHighlighterColors.INSTANCE_FIELD);
    public static final TextAttributesKey GLOBAL_VARIABLE =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.GLOBAL_VARIABLE", DefaultLanguageHighlighterColors.GLOBAL_VARIABLE);
    public static final TextAttributesKey LOCAL_VARIABLE =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.LOCAL_VARIABLE", DefaultLanguageHighlighterColors.LOCAL_VARIABLE);
    public static final TextAttributesKey PARAMETER =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.PARAMETER", DefaultLanguageHighlighterColors.PARAMETER);
    public static final TextAttributesKey METHOD =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.METHOD", DefaultLanguageHighlighterColors.INSTANCE_METHOD);
    public static final TextAttributesKey STATIC_METHOD =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.STATIC_METHOD", DefaultLanguageHighlighterColors.STATIC_METHOD);
    public static final TextAttributesKey FUNCTION_DECLARATION =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.FUNCTION_DECLARATION", DefaultLanguageHighlighterColors.FUNCTION_DECLARATION);
    public static final TextAttributesKey FUNCTION_CALL =
        TextAttributesKey.createTextAttributesKey("ANGELSCRIPT.FUNCTION_CALL", DefaultLanguageHighlighterColors.FUNCTION_CALL);

    private static final Map<IElementType, TextAttributesKey> ATTRIBUTES = new HashMap<>();

    static {
        fill(AngelScriptTokens.KEYWORDS, KEYWORD);
        fill(AngelScriptTokens.NUMBERS, NUMBER);
        fill(AngelScriptTokens.STRINGS, STRING);
        fill(AngelScriptTokens.FORMAT_STRING_PARTS, STRING);
        ATTRIBUTES.put(AngelScriptTokens.FORMAT_INTERPOLATION_START, FORMAT_INTERPOLATION);
        ATTRIBUTES.put(AngelScriptTokens.FORMAT_INTERPOLATION_END, FORMAT_INTERPOLATION);
        ATTRIBUTES.put(AngelScriptTokens.FORMAT_SPECIFIER, FORMAT_INTERPOLATION);
        fill(AngelScriptTokens.DIRECTIVES, PREPROCESSOR_DIRECTIVE);
        fill(AngelScriptTokens.OPERATORS, OPERATION_SIGN);
        ATTRIBUTES.put(AngelScriptTokens.AT, HANDLE);
        ATTRIBUTES.put(AngelScriptTokens.END_OF_LINE_COMMENT, LINE_COMMENT);
        ATTRIBUTES.put(AngelScriptTokens.C_STYLE_COMMENT, BLOCK_COMMENT);
        ATTRIBUTES.put(AngelScriptTokens.LPARENTH, PARENTHESES);
        ATTRIBUTES.put(AngelScriptTokens.RPARENTH, PARENTHESES);
        ATTRIBUTES.put(AngelScriptTokens.LBRACE, BRACES);
        ATTRIBUTES.put(AngelScriptTokens.RBRACE, BRACES);
        ATTRIBUTES.put(AngelScriptTokens.LBRACKET, BRACKETS);
        ATTRIBUTES.put(AngelScriptTokens.RBRACKET, BRACKETS);
        ATTRIBUTES.put(AngelScriptTokens.COMMA, COMMA);
        ATTRIBUTES.put(AngelScriptTokens.DOT, DOT);
        ATTRIBUTES.put(AngelScriptTokens.SEMICOLON, SEMICOLON);
        ATTRIBUTES.put(AngelScriptTokens.BAD_CHARACTER, BAD_CHARACTER);
    }

    private static void fill(TokenSet tokenSet, TextAttributesKey key) {
        for (IElementType type : tokenSet.getTypes()) {
            ATTRIBUTES.put(type, key);
        }
    }

    @Override
    public Lexer getHighlightingLexer() {
        return new AngelScriptLexer();
    }

    @Override
    public TextAttributesKey[] getTokenHighlights(IElementType tokenType) {
        return pack(ATTRIBUTES.get(tokenType));
    }
}
