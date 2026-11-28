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

import consulo.language.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The tokens of what AngelScript has and C++ has not, and that a restart at any token with its state lexes the rest
 * the same, as the editor restarts the lexer after an edit.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptLexerTest {
    @Test
    public void testHandlesAndIs() {
        assertTokens("Obj@ h = null; if (h !is null && !isValid) {}",
            "IDENTIFIER 'Obj'", "AT '@'", "IDENTIFIER 'h'", "EQ '='", "NULL_KEYWORD 'null'", "SEMICOLON ';'",
            "IF_KEYWORD 'if'", "LPARENTH '('", "IDENTIFIER 'h'", "NOT_IS_KEYWORD '!is'", "NULL_KEYWORD 'null'",
            "ANDAND '&&'", "EXCL '!'", "IDENTIFIER 'isValid'", "RPARENTH ')'", "LBRACE '{'", "RBRACE '}'");
    }

    @Test
    public void testParameterModifiers() {
        assertTokens("void f(const int &in a, int &out b, int &inout c)",
            "VOID_KEYWORD 'void'", "IDENTIFIER 'f'", "LPARENTH '('",
            "CONST_KEYWORD 'const'", "INT_KEYWORD 'int'", "AND '&'", "IN_KEYWORD 'in'", "IDENTIFIER 'a'", "COMMA ','",
            "INT_KEYWORD 'int'", "AND '&'", "OUT_KEYWORD 'out'", "IDENTIFIER 'b'", "COMMA ','",
            "INT_KEYWORD 'int'", "AND '&'", "INOUT_KEYWORD 'inout'", "IDENTIFIER 'c'", "RPARENTH ')'");
    }

    @Test
    public void testSoftKeywords() {
        // get, set and from stay names: a getter named get is common
        assertTokens("shared final class A { int get() property { return this.x; } }",
            "SHARED_KEYWORD 'shared'", "FINAL_KEYWORD 'final'", "CLASS_KEYWORD 'class'", "IDENTIFIER 'A'", "LBRACE '{'",
            "INT_KEYWORD 'int'", "IDENTIFIER 'get'", "LPARENTH '('", "RPARENTH ')'", "PROPERTY_KEYWORD 'property'",
            "LBRACE '{'", "RETURN_KEYWORD 'return'", "THIS_KEYWORD 'this'", "DOT '.'", "IDENTIFIER 'x'", "SEMICOLON ';'",
            "RBRACE '}'", "RBRACE '}'");
    }

    @Test
    public void testCxxWordsAreNames() {
        assertTokens("struct template new",
            "IDENTIFIER 'struct'", "IDENTIFIER 'template'", "IDENTIFIER 'new'");
    }

    @Test
    public void testOperators() {
        // >> is two >, so that array<array<int>> closes both lists; the parser joins them for a shift
        assertTokens("a ** b **= c >> d >>> e >>= f >>>= g ^^ h :: i",
            "IDENTIFIER 'a'", "ASTERISKASTERISK '**'", "IDENTIFIER 'b'", "ASTERISKASTERISKEQ '**='", "IDENTIFIER 'c'",
            "GT '>'", "GT '>'", "IDENTIFIER 'd'", "GT '>'", "GT '>'", "GT '>'", "IDENTIFIER 'e'",
            "GTGTEQ '>>='", "IDENTIFIER 'f'", "GTGTGTEQ '>>>='", "IDENTIFIER 'g'", "XORXOR '^^'", "IDENTIFIER 'h'",
            "COLONCOLON '::'", "IDENTIFIER 'i'");
        assertTokens("array<array<int>> a;",
            "IDENTIFIER 'array'", "LT '<'", "IDENTIFIER 'array'", "LT '<'", "INT_KEYWORD 'int'", "GT '>'", "GT '>'",
            "IDENTIFIER 'a'", "SEMICOLON ';'");
    }

    @Test
    public void testNumbers() {
        assertTokens("0x1F 0b101 0o17 0d99 1'000 1.5f .5 1e3 2.0 3",
            "INTEGER_LITERAL '0x1F'", "INTEGER_LITERAL '0b101'", "INTEGER_LITERAL '0o17'", "INTEGER_LITERAL '0d99'",
            "INTEGER_LITERAL '1'000'", "FLOAT_LITERAL '1.5f'", "DOUBLE_LITERAL '.5'", "DOUBLE_LITERAL '1e3'",
            "DOUBLE_LITERAL '2.0'", "INTEGER_LITERAL '3'");
    }

    @Test
    public void testStrings() {
        assertTokens("\"a\\\"b\" 'c' \"\"\"line \"one\"\nline two\"\"\" x",
            "STRING_LITERAL '\"a\\\"b\"'", "CHARACTER_LITERAL ''c''",
            "HEREDOC_STRING_LITERAL '\"\"\"line \"one\"\nline two\"\"\"'", "IDENTIFIER 'x'");
        assertTokens("Print(f\"Value {X}\", n\"Name\", if\"a\")",
            "IDENTIFIER 'Print'", "LPARENTH '('", "FORMAT_STRING_START 'f\"'", "FORMAT_STRING_TEXT 'Value '",
            "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'X'", "FORMAT_INTERPOLATION_END '}'", "FORMAT_STRING_END '\"'",
            "COMMA ','", "NAME_LITERAL 'n\"Name\"'",
            "COMMA ','", "IF_KEYWORD 'if'", "STRING_LITERAL '\"a\"'", "RPARENTH ')'");
        assertTokens("x = \"\"\"never closed\n;",
            "IDENTIFIER 'x'", "EQ '='", "HEREDOC_STRING_LITERAL '\"\"\"never closed\n;'");
    }

    @Test
    public void testFormatStrings() {
        // a string inside the { }, and a ternary : which is no specifier
        assertTokens("Log(f\"Town: {Town.IsEmpty() ? \"(world)\" : Town} {{x}}\");",
            "IDENTIFIER 'Log'", "LPARENTH '('", "FORMAT_STRING_START 'f\"'", "FORMAT_STRING_TEXT 'Town: '",
            "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'Town'", "DOT '.'", "IDENTIFIER 'IsEmpty'", "LPARENTH '('", "RPARENTH ')'",
            "QUEST '?'", "STRING_LITERAL '\"(world)\"'", "COLON ':'", "IDENTIFIER 'Town'", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_STRING_TEXT ' {{x}}'", "FORMAT_STRING_END '\"'", "RPARENTH ')'", "SEMICOLON ';'");
        // specifiers, the debug =, nested braces and a format string inside a format string
        assertTokens("f\"{Z :.3f}{Value =}{Value =:.0f}{Name :_<40}{ {1, 2}[0] }{f\"{A}\"}\"",
            "FORMAT_STRING_START 'f\"'",
            "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'Z'", "FORMAT_SPECIFIER ':.3f'", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'Value'", "FORMAT_SPECIFIER '='", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'Value'", "FORMAT_SPECIFIER '=:.0f'", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'Name'", "FORMAT_SPECIFIER ':_<40'", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_INTERPOLATION_START '{'", "LBRACE '{'", "INTEGER_LITERAL '1'", "COMMA ','", "INTEGER_LITERAL '2'", "RBRACE '}'",
            "LBRACKET '['", "INTEGER_LITERAL '0'", "RBRACKET ']'", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_INTERPOLATION_START '{'", "FORMAT_STRING_START 'f\"'", "FORMAT_INTERPOLATION_START '{'", "IDENTIFIER 'A'",
            "FORMAT_INTERPOLATION_END '}'", "FORMAT_STRING_END '\"'", "FORMAT_INTERPOLATION_END '}'",
            "FORMAT_STRING_END '\"'");
    }

    @Test
    public void testDirectives() {
        assertTokens("""
                #include "shared/geometry.as"
                  #  if EDITOR && !SHIPPING
                int a = b # 2;
                #endif
                #pragma once
                #define LONG 1 + \\
                    2
                int b;
                """,
            "INCLUDE_DIRECTIVE '#include'", "STRING_LITERAL '\"shared/geometry.as\"'",
            "IF_DIRECTIVE '#  if'", "IDENTIFIER 'EDITOR'", "ANDAND '&&'", "EXCL '!'", "IDENTIFIER 'SHIPPING'",
            "INT_KEYWORD 'int'", "IDENTIFIER 'a'", "EQ '='", "IDENTIFIER 'b'", "BAD_CHARACTER '#'", "INTEGER_LITERAL '2'",
            "SEMICOLON ';'",
            "ENDIF_DIRECTIVE '#endif'",
            "PRAGMA_DIRECTIVE '#pragma'", "IDENTIFIER 'once'",
            "DIRECTIVE '#define'", "IDENTIFIER 'LONG'", "INTEGER_LITERAL '1'", "PLUS '+'", "INTEGER_LITERAL '2'",
            "INT_KEYWORD 'int'", "IDENTIFIER 'b'", "SEMICOLON ';'");
    }

    @Test
    public void testRestartAtAnyToken() {
        String text = """
            #if EDITOR
            string s = \"""
              heredoc # not a directive
            \""";
            #endif
            void f() { Obj@ h; if (h !is null) {} } // done
            """;
        Lexer lexer = new AngelScriptLexer();
        lexer.start(text, 0, text.length(), 0);
        List<int[]> starts = new ArrayList<>();
        while (lexer.getTokenType() != null) {
            starts.add(new int[]{lexer.getTokenStart(), lexer.getState()});
            lexer.advance();
        }

        List<String> expected = lex(text, 0, 0);
        for (int i = 0; i < starts.size(); i++) {
            int[] start = starts.get(i);
            if (start[1] != 0) {
                continue;
            }
            assertEquals(expected.subList(i, expected.size()), lex(text, start[0], start[1]), "restart at " + start[0]);
        }
    }

    private static void assertTokens(String text, String... expected) {
        List<String> significant = new ArrayList<>();
        for (String token : lex(text, 0, 0)) {
            if (!token.startsWith("WHITE_SPACE")) {
                significant.add(token);
            }
        }
        assertEquals(List.of(expected), significant);
    }

    private static List<String> lex(String text, int start, int state) {
        Lexer lexer = new AngelScriptLexer();
        lexer.start(text, start, text.length(), state);
        List<String> tokens = new ArrayList<>();
        while (lexer.getTokenType() != null) {
            tokens.add(lexer.getTokenType() + " '" + text.substring(lexer.getTokenStart(), lexer.getTokenEnd()) + "'");
            lexer.advance();
        }
        return tokens;
    }
}
