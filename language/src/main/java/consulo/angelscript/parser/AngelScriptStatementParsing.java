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

import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.parser.PsiBuilder;

/**
 * Statements of a function body.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptStatementParsing extends AngelScriptParsingBase {
    /**
     * What follows the name of a local variable: its initializer, the next name or the end.
     */
    private static final TokenSet VARIABLE_FOLLOWERS = TokenSet.create(EQ, SEMICOLON, COMMA, LPARENTH);

    public AngelScriptStatementParsing(AngelScriptParsingContext context) {
        super(context);
    }

    /**
     * {@code { ... }}
     */
    public void parseBlock() {
        PsiBuilder.Marker block = mark();
        expect(LBRACE, "{");
        while (!eof() && !at(RBRACE)) {
            if (!parseStatement()) {
                errorAndAdvance(AngelScriptLocalize.parserExpectedStatement());
            }
        }
        expect(RBRACE, "}");
        block.done(BLOCK_STATEMENT);
    }

    /**
     * Consumes nothing and returns false when no statement starts here.
     */
    public boolean parseStatement() {
        IElementType type = token();
        if (type == LBRACE) {
            parseBlock();
            return true;
        }
        if (at(DIRECTIVES)) {
            declarations().parseDirective();
            return true;
        }
        if (type == IF_KEYWORD) {
            parseIf();
            return true;
        }
        if (type == FOR_KEYWORD) {
            parseFor();
            return true;
        }
        if (type == FOREACH_KEYWORD) {
            parseForeach();
            return true;
        }
        if (type == WHILE_KEYWORD) {
            parseWhile();
            return true;
        }
        if (type == DO_KEYWORD) {
            parseDoWhile();
            return true;
        }
        if (type == RETURN_KEYWORD) {
            parseReturn();
            return true;
        }
        if (type == BREAK_KEYWORD || type == CONTINUE_KEYWORD) {
            PsiBuilder.Marker statement = mark();
            advance();
            expect(SEMICOLON, ";");
            statement.done(type == BREAK_KEYWORD ? BREAK_STATEMENT : CONTINUE_STATEMENT);
            return true;
        }
        if (type == SWITCH_KEYWORD) {
            parseSwitch();
            return true;
        }
        if (type == TRY_KEYWORD) {
            parseTry();
            return true;
        }
        if (type == USING_KEYWORD) {
            declarations().parseUsing();
            return true;
        }
        if (isLocalVariable()) {
            parseLocalVariable();
            return true;
        }
        return parseExpressionStatement(false);
    }

    /**
     * {@code Foo@ a = b;} or {@code a * b;}: a type, then a name, then an initializer or the end make a declaration;
     * a {@code &} may come between the type and the name.
     */
    private boolean isLocalVariable() {
        if (at(CONST_KEYWORD)) {
            return true;
        }
        return types().atTypeStart()
            && speculate(() -> types().parseType() && (consume(AND) || true) && atName() && VARIABLE_FOLLOWERS.contains(lookAhead(1)));
    }

    private void parseLocalVariable() {
        PsiBuilder.Marker declaration = mark();
        mark().done(MODIFIER_LIST);
        types().parseType();
        // int& Value = Map["Key"], a reference of Hazelight's Angelscript
        consume(AND);
        declarations().parseVariables();
        declaration.done(VARIABLE_DECLARATION);
    }

    /**
     * {@code [ASSIGN] ';'}; when {@code empty} is allowed a lone {@code ;} is one too, as the condition of a
     * {@code for} may be left out.
     */
    private boolean parseExpressionStatement(boolean empty) {
        PsiBuilder.Marker statement = mark();
        if (!expressions().parseAssignment()) {
            if (!at(SEMICOLON)) {
                if (empty) {
                    error(AngelScriptLocalize.parserExpectedExpression());
                    statement.done(EXPRESSION_STATEMENT);
                    return true;
                }
                statement.drop();
                return false;
            }
        }
        expect(SEMICOLON, ";");
        statement.done(EXPRESSION_STATEMENT);
        return true;
    }

    private void parseStatementOrError() {
        if (!parseStatement()) {
            error(AngelScriptLocalize.parserExpectedStatement());
        }
    }

    private void parseCondition() {
        expect(LPARENTH, "(");
        if (!expressions().parseAssignment()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        expect(RPARENTH, ")");
    }

    private void parseIf() {
        PsiBuilder.Marker statement = mark();
        advance();
        parseCondition();
        parseStatementOrError();
        if (consume(ELSE_KEYWORD)) {
            parseStatementOrError();
        }
        statement.done(IF_STATEMENT);
    }

    /**
     * {@code for (int i = 0; i < n; i++, j--)}, or {@code for (int Value : Values)}
     */
    private void parseFor() {
        PsiBuilder.Marker statement = mark();
        advance();
        expect(LPARENTH, "(");
        // for (const FItem& Value : Values), the range for of Hazelight's Angelscript, is a foreach
        if (speculate(() -> types().parseType() && (consume(AND) || true) && consumeName() && at(COLON))) {
            PsiBuilder.Marker variable = mark();
            types().parseType();
            consume(AND);
            consumeName();
            variable.done(PARAMETER);
            parseForeachTail(statement);
            return;
        }
        if (isLocalVariable()) {
            parseLocalVariable();
        }
        else {
            parseExpressionStatement(true);
        }
        parseExpressionStatement(true);
        if (!at(RPARENTH)) {
            do {
                if (!expressions().parseAssignment()) {
                    error(AngelScriptLocalize.parserExpectedExpression());
                }
            }
            while (consume(COMMA));
        }
        expect(RPARENTH, ")");
        parseStatementOrError();
        statement.done(FOR_STATEMENT);
    }

    /**
     * {@code foreach (int value, uint index : values)}; the variables are parameters.
     */
    private void parseForeach() {
        PsiBuilder.Marker statement = mark();
        advance();
        expect(LPARENTH, "(");
        do {
            PsiBuilder.Marker variable = mark();
            if (!types().parseType()) {
                error(AngelScriptLocalize.parserExpectedType());
            }
            expectName();
            variable.done(PARAMETER);
        }
        while (consume(COMMA));
        parseForeachTail(statement);
    }

    /**
     * {@code : values) statement} after the variables of a foreach.
     */
    private void parseForeachTail(PsiBuilder.Marker statement) {
        expect(COLON, ":");
        if (!expressions().parseAssignment()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        expect(RPARENTH, ")");
        parseStatementOrError();
        statement.done(FOREACH_STATEMENT);
    }

    private void parseWhile() {
        PsiBuilder.Marker statement = mark();
        advance();
        parseCondition();
        parseStatementOrError();
        statement.done(WHILE_STATEMENT);
    }

    private void parseDoWhile() {
        PsiBuilder.Marker statement = mark();
        advance();
        parseStatementOrError();
        if (expect(WHILE_KEYWORD, "while")) {
            parseCondition();
            expect(SEMICOLON, ";");
        }
        statement.done(DO_WHILE_STATEMENT);
    }

    private void parseReturn() {
        PsiBuilder.Marker statement = mark();
        advance();
        if (!at(SEMICOLON) && !expressions().parseAssignment()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        expect(SEMICOLON, ";");
        statement.done(RETURN_STATEMENT);
    }

    /**
     * {@code switch (a) { case 1: case 2: ...; break; default: ... }}: a clause holds its label and the statements
     * up to the next label.
     */
    private void parseSwitch() {
        PsiBuilder.Marker statement = mark();
        advance();
        parseCondition();
        if (expect(LBRACE, "{")) {
            while (!eof() && !at(RBRACE)) {
                if (at(DIRECTIVES)) {
                    declarations().parseDirective();
                    continue;
                }
                if (!at(CASE_KEYWORD) && !at(DEFAULT_KEYWORD)) {
                    errorAndAdvance(AngelScriptLocalize.parserExpectedToken("case"));
                    continue;
                }

                PsiBuilder.Marker clause = mark();
                if (consume(CASE_KEYWORD)) {
                    if (!expressions().parseExpression()) {
                        error(AngelScriptLocalize.parserExpectedExpression());
                    }
                }
                else {
                    advance();
                }
                expect(COLON, ":");
                while (!eof() && !at(RBRACE) && !at(CASE_KEYWORD) && !at(DEFAULT_KEYWORD)) {
                    if (!parseStatement()) {
                        errorAndAdvance(AngelScriptLocalize.parserExpectedStatement());
                    }
                }
                clause.done(CASE_CLAUSE);
            }
            expect(RBRACE, "}");
        }
        statement.done(SWITCH_STATEMENT);
    }

    /**
     * {@code try { ... } catch { ... }}
     */
    private void parseTry() {
        PsiBuilder.Marker statement = mark();
        advance();
        parseBlock();
        if (expect(CATCH_KEYWORD, "catch")) {
            parseBlock();
        }
        statement.done(TRY_STATEMENT);
    }
}
