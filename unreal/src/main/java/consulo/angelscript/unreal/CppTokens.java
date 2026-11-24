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
package consulo.angelscript.unreal;

import consulo.cpp.lang.psi.CPsiTokens;
import consulo.cpp.lang.version.CLanguageVersion;
import consulo.cpp.lang.version.Cpp20LanguageVersion;
import consulo.language.ast.IElementType;
import consulo.language.lexer.Lexer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The significant tokens of C++ text, by the lexer of the C/C++ plugin: no blanks, no comments, no preprocessor lines,
 * and {@code >>} split in two, so the {@code >} of nested template arguments close one by one.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
final class CppTokens {
    record Token(IElementType type, String text, int offset) {
    }

    private static final CLanguageVersion CPP = new Cpp20LanguageVersion();

    private final List<Token> myTokens;

    CppTokens(CharSequence text) {
        myTokens = lex(text);
    }

    private static List<Token> lex(CharSequence text) {
        List<Token> tokens = new ArrayList<>();
        // a version of its own: the registered ones need the application, which indexing does not wait for
        Lexer lexer = CPP.createLexer();
        lexer.start(text);
        boolean lineStart = true;
        boolean directive = false;
        while (lexer.getTokenType() != null) {
            IElementType type = lexer.getTokenType();
            int start = lexer.getTokenStart();
            int end = lexer.getTokenEnd();
            boolean lineBreak = containsLineBreak(text, start, end);
            if (type == CPsiTokens.WHITE_SPACE || type == CPsiTokens.NEW_LINE || CPsiTokens.COMMENT_SET.contains(type)) {
                if (lineBreak && !(directive && isContinued(text, start))) {
                    directive = false;
                    lineStart = true;
                }
            }
            else if (directive) {
                // the rest of a #if, #define line
            }
            else if (type == CPsiTokens.SHARP && lineStart) {
                directive = true;
            }
            else {
                lineStart = false;
                String tokenText = text.subSequence(start, end).toString();
                if (type == CPsiTokens.GTGT) {
                    tokens.add(new Token(CPsiTokens.GT, ">", start));
                    tokens.add(new Token(CPsiTokens.GT, ">", start + 1));
                }
                else {
                    tokens.add(new Token(type, tokenText, start));
                }
            }
            lexer.advance();
        }
        return tokens;
    }

    private static boolean containsLineBreak(CharSequence text, int start, int end) {
        for (int i = start; i < end; i++) {
            if (text.charAt(i) == '\n') {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the line ending in the blank at {@code start} ends with a backslash, which continues a directive.
     */
    private static boolean isContinued(CharSequence text, int start) {
        int i = start - 1;
        while (i >= 0 && (text.charAt(i) == ' ' || text.charAt(i) == '\t' || text.charAt(i) == '\r')) {
            i--;
        }
        return i >= 0 && text.charAt(i) == '\\';
    }

    int size() {
        return myTokens.size();
    }

    @Nullable Token get(int index) {
        return index >= 0 && index < myTokens.size() ? myTokens.get(index) : null;
    }

    boolean is(int index, IElementType type) {
        Token token = get(index);
        return token != null && token.type() == type;
    }

    boolean isWord(int index, String word) {
        Token token = get(index);
        return token != null && token.text().equals(word);
    }

    String text(int index) {
        Token token = get(index);
        return token == null ? "" : token.text();
    }

    int offset(int index) {
        Token token = get(index);
        return token == null ? 0 : token.offset();
    }

    /**
     * The index after the token closing the one opened at {@code index} - a {@code (}, {@code {}, {@code [} or
     * {@code <}.
     */
    int skipBalanced(int index) {
        IElementType opening = myTokens.get(index).type();
        IElementType closing = closingOf(opening);
        int depth = 0;
        for (int i = index; i < myTokens.size(); i++) {
            IElementType type = myTokens.get(i).type();
            if (type == opening) {
                depth++;
            }
            else if (type == closing && --depth == 0) {
                return i + 1;
            }
        }
        return myTokens.size();
    }

    private static IElementType closingOf(IElementType opening) {
        if (opening == CPsiTokens.LPARENTH) {
            return CPsiTokens.RPARENTH;
        }
        if (opening == CPsiTokens.LBRACE) {
            return CPsiTokens.RBRACE;
        }
        if (opening == CPsiTokens.LBRACKET) {
            return CPsiTokens.RBRACKET;
        }
        return CPsiTokens.GT;
    }

    List<Token> slice(int from, int to) {
        return myTokens.subList(Math.max(0, from), Math.min(to, myTokens.size()));
    }
}
