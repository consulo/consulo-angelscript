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
package consulo.angelscript.parser;

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.parser.PsiBuilder;
import consulo.localize.LocalizeValue;
import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * What every part of the grammar shares: reading tokens, names, errors and speculative parses.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public abstract class AngelScriptParsingBase implements AngelScriptTokens, AngelScriptElements {
    /**
     * What can be a name: an identifier, or a word that is a keyword only where it means something.
     */
    protected static final TokenSet NAMES = TokenSet.create(
        IDENTIFIER,
        ABSTRACT_KEYWORD,
        DELETE_KEYWORD,
        EXPLICIT_KEYWORD,
        EXTERNAL_KEYWORD,
        FINAL_KEYWORD,
        FUNCTION_KEYWORD,
        OVERRIDE_KEYWORD,
        PROPERTY_KEYWORD,
        SHARED_KEYWORD
    );

    protected final AngelScriptParsingContext myContext;
    protected final PsiBuilder myBuilder;

    protected AngelScriptParsingBase(AngelScriptParsingContext context) {
        myContext = context;
        myBuilder = context.getBuilder();
    }

    protected AngelScriptTypeParsing types() {
        return myContext.getTypeParsing();
    }

    protected AngelScriptDeclarationParsing declarations() {
        return myContext.getDeclarationParsing();
    }

    protected AngelScriptStatementParsing statements() {
        return myContext.getStatementParsing();
    }

    protected AngelScriptExpressionParsing expressions() {
        return myContext.getExpressionParsing();
    }

    protected @Nullable IElementType token() {
        return myBuilder.getTokenType();
    }

    protected boolean at(IElementType type) {
        return myBuilder.getTokenType() == type;
    }

    protected boolean at(TokenSet types) {
        return types.contains(myBuilder.getTokenType());
    }

    protected @Nullable IElementType lookAhead(int steps) {
        return myBuilder.lookAhead(steps);
    }

    protected boolean eof() {
        return myBuilder.eof();
    }

    protected PsiBuilder.Marker mark() {
        return myBuilder.mark();
    }

    protected void advance() {
        myBuilder.advanceLexer();
    }

    protected boolean consume(IElementType type) {
        if (at(type)) {
            advance();
            return true;
        }
        return false;
    }

    protected boolean consume(TokenSet types) {
        if (at(types)) {
            advance();
            return true;
        }
        return false;
    }

    /**
     * Consumes {@code type}, or reports that {@code text} was expected.
     */
    protected boolean expect(IElementType type, String text) {
        if (consume(type)) {
            return true;
        }
        error(AngelScriptLocalize.parserExpectedToken(text));
        return false;
    }

    protected void error(LocalizeValue message) {
        myContext.errorReported();
        myBuilder.error(message);
    }

    /**
     * Ends {@code marker} as an error.
     */
    protected void errorAt(PsiBuilder.Marker marker, LocalizeValue message) {
        myContext.errorReported();
        marker.error(message);
    }

    /**
     * Reports {@code message} over the current token and skips it, so a loop over items moves on.
     */
    protected void errorAndAdvance(LocalizeValue message) {
        PsiBuilder.Marker marker = mark();
        advance();
        errorAt(marker, message);
    }

    protected boolean atName() {
        return at(NAMES);
    }

    /**
     * Whether the current token is a name spelled {@code text} - the lexer leaves {@code get}, {@code set} and
     * {@code from} names.
     */
    protected boolean atWord(String text) {
        return at(IDENTIFIER) && text.equals(myBuilder.getTokenText());
    }

    /**
     * Consumes a name; a word that is a keyword elsewhere becomes an identifier here.
     */
    protected boolean consumeName() {
        if (!atName()) {
            return false;
        }
        remap(IDENTIFIER);
        advance();
        return true;
    }

    protected boolean expectName() {
        if (consumeName()) {
            return true;
        }
        error(AngelScriptLocalize.parserExpectedName());
        return false;
    }

    /**
     * Consumes the current token as {@code type} - {@code get} as a keyword of an accessor.
     */
    protected void consumeAs(IElementType type) {
        remap(type);
        advance();
    }

    private void remap(IElementType type) {
        if (token() != type) {
            myBuilder.remapCurrentTokenAndRestoreOnRollback(type);
        }
    }

    /**
     * Whether {@code parse} reads the coming tokens without an error; nothing is consumed either way.
     */
    protected boolean speculate(BooleanSupplier parse) {
        PsiBuilder.Marker marker = mark();
        int errors = myContext.getErrorCount();
        boolean result = parse.getAsBoolean() && myContext.getErrorCount() == errors;
        marker.rollbackTo();
        return result;
    }

    /**
     * Whether the current token is a {@code >} followed right away, without a blank, by {@code count - 1} more: the
     * lexer leaves {@code >>} two tokens, so a shift is joined here and {@code array<array<int>>} closes two lists.
     */
    protected boolean atJoinedGreater(int count) {
        if (!at(GT)) {
            return false;
        }
        for (int i = 1; i < count; i++) {
            if (myBuilder.rawLookup(i) != GT) {
                return false;
            }
        }
        return myBuilder.rawLookup(count) != GT;
    }
}
