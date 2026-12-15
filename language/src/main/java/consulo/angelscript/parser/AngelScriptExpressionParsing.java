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
 * Expressions, by precedence climbing over the binary operators.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptExpressionParsing extends AngelScriptParsingBase {
    private static final TokenSet ASSIGNMENT_OPERATORS = TokenSet.create(
        EQ,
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
        GTGTGTEQ
    );

    private static final TokenSet PREFIX_OPERATORS = TokenSet.create(
        MINUS,
        PLUS,
        EXCL,
        NOT_KEYWORD,
        PLUSPLUS,
        MINUSMINUS,
        TILDE,
        AT
    );

    private static final TokenSet LITERALS = TokenSet.orSet(NUMBERS, TokenSet.create(TRUE_KEYWORD, FALSE_KEYWORD, NULL_KEYWORD, NULLPTR_KEYWORD, VOID_KEYWORD));

    // the levels of the binary operators, the loosest first
    private static final int OR_LEVEL = 0;
    private static final int AND_LEVEL = 1;
    private static final int EQUALITY_LEVEL = 2;
    private static final int COMPARISON_LEVEL = 3;
    private static final int BIT_OR_LEVEL = 4;
    private static final int BIT_XOR_LEVEL = 5;
    private static final int BIT_AND_LEVEL = 6;
    private static final int SHIFT_LEVEL = 7;
    private static final int ADDITIVE_LEVEL = 8;
    private static final int MULTIPLICATIVE_LEVEL = 9;
    private static final int POWER_LEVEL = 10;

    public AngelScriptExpressionParsing(AngelScriptParsingContext context) {
        super(context);
    }

    /**
     * {@code ASSIGN ::= CONDITION [ASSIGNOP ASSIGN]}; consumes nothing and returns false when no expression starts
     * here.
     */
    public boolean parseAssignment() {
        PsiBuilder.Marker assignment = mark();
        if (!parseConditional()) {
            assignment.drop();
            return false;
        }
        if (consume(ASSIGNMENT_OPERATORS)) {
            if (!parseAssignment()) {
                error(AngelScriptLocalize.parserExpectedExpression());
            }
            assignment.done(ASSIGNMENT_EXPRESSION);
        }
        else {
            assignment.drop();
        }
        return true;
    }

    /**
     * An expression without an assignment: the default of a parameter, the value of an enum constant, a case label.
     */
    public boolean parseExpression() {
        return parseConditional();
    }

    private boolean parseConditional() {
        PsiBuilder.Marker conditional = mark();
        if (!parseBinary(OR_LEVEL)) {
            conditional.drop();
            return false;
        }
        if (consume(QUEST)) {
            if (!parseAssignment()) {
                error(AngelScriptLocalize.parserExpectedExpression());
            }
            expect(COLON, ":");
            if (!parseAssignment()) {
                error(AngelScriptLocalize.parserExpectedExpression());
            }
            conditional.done(CONDITIONAL_EXPRESSION);
        }
        else {
            conditional.drop();
        }
        return true;
    }

    private boolean parseBinary(int minLevel) {
        PsiBuilder.Marker left = mark();
        if (!parseUnary()) {
            left.drop();
            return false;
        }
        while (true) {
            int level = binaryLevel();
            if (level < minLevel) {
                break;
            }
            for (int i = operatorLength(); i > 0; i--) {
                advance();
            }
            // ** binds to the right: 2 ** 3 ** 2 is 2 ** 9
            if (!parseBinary(level == POWER_LEVEL ? level : level + 1)) {
                error(AngelScriptLocalize.parserExpectedExpression());
            }
            left.done(BINARY_EXPRESSION);
            left = left.precede();
        }
        left.drop();
        return true;
    }

    /**
     * The level of the binary operator at the current token, or -1 when there is none.
     */
    private int binaryLevel() {
        IElementType type = token();
        if (type == OROR || type == OR_KEYWORD) {
            return OR_LEVEL;
        }
        if (type == ANDAND || type == AND_KEYWORD) {
            return AND_LEVEL;
        }
        if (type == EQEQ || type == NE || type == IS_KEYWORD || type == NOT_IS_KEYWORD || type == XORXOR || type == XOR_KEYWORD) {
            return EQUALITY_LEVEL;
        }
        if (type == LT || type == LE || type == GE || atJoinedGreater(1)) {
            return COMPARISON_LEVEL;
        }
        if (type == OR) {
            return BIT_OR_LEVEL;
        }
        if (type == XOR) {
            return BIT_XOR_LEVEL;
        }
        if (type == AND) {
            return BIT_AND_LEVEL;
        }
        if (type == LTLT || atJoinedGreater(2) || atJoinedGreater(3)) {
            return SHIFT_LEVEL;
        }
        if (type == PLUS || type == MINUS) {
            return ADDITIVE_LEVEL;
        }
        if (type == ASTERISK || type == DIV || type == PERC) {
            return MULTIPLICATIVE_LEVEL;
        }
        if (type == ASTERISKASTERISK) {
            return POWER_LEVEL;
        }
        return -1;
    }

    /**
     * How many tokens the operator at the current token takes: {@code >>} and {@code >>>} are several.
     */
    private int operatorLength() {
        if (atJoinedGreater(3)) {
            return 3;
        }
        if (atJoinedGreater(2)) {
            return 2;
        }
        return 1;
    }

    private boolean parseUnary() {
        if (!at(PREFIX_OPERATORS)) {
            return parsePostfix();
        }

        PsiBuilder.Marker prefix = mark();
        advance();
        if (!parseUnary()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        prefix.done(PREFIX_EXPRESSION);
        return true;
    }

    private boolean parsePostfix() {
        PsiBuilder.Marker expression = mark();
        if (!parsePrimary()) {
            expression.drop();
            return false;
        }
        while (true) {
            if (consume(DOT)) {
                expectName();
                // obj.Base::Method(), the method of a base class
                while (at(COLONCOLON) && NAMES.contains(lookAhead(1))) {
                    advance();
                    consumeName();
                }
                expression.done(REFERENCE_EXPRESSION);
            }
            else if (at(LPARENTH)) {
                parseArgumentList();
                expression.done(CALL_EXPRESSION);
            }
            else if (at(LBRACKET)) {
                parseArguments(RBRACKET, "]");
                expression.done(INDEX_EXPRESSION);
            }
            else if (consume(PLUSPLUS) || consume(MINUSMINUS)) {
                expression.done(POSTFIX_EXPRESSION);
            }
            else {
                break;
            }
            expression = expression.precede();
        }
        expression.drop();
        return true;
    }

    private boolean parsePrimary() {
        IElementType type = token();
        if (at(LITERALS)) {
            PsiBuilder.Marker literal = mark();
            advance();
            literal.done(LITERAL_EXPRESSION);
            return true;
        }
        if (at(STRINGS)) {
            // adjacent strings are one
            PsiBuilder.Marker literal = mark();
            while (consume(STRINGS)) {
                // "a" "b"
            }
            literal.done(LITERAL_EXPRESSION);
            return true;
        }
        if (type == FORMAT_STRING_START) {
            parseFormatString();
            return true;
        }
        if (type == THIS_KEYWORD || type == SUPER_KEYWORD) {
            PsiBuilder.Marker expression = mark();
            advance();
            expression.done(type == THIS_KEYWORD ? THIS_EXPRESSION : SUPER_EXPRESSION);
            return true;
        }
        if (type == LPARENTH) {
            PsiBuilder.Marker expression = mark();
            advance();
            if (!parseAssignment()) {
                error(AngelScriptLocalize.parserExpectedExpression());
            }
            expect(RPARENTH, ")");
            expression.done(PARENTHESIZED_EXPRESSION);
            return true;
        }
        if (type == CAST_KEYWORD) {
            parseCast();
            return true;
        }
        if (type == FUNCTION_KEYWORD && lookAhead(1) == LPARENTH) {
            parseLambda();
            return true;
        }
        if (type == LBRACE) {
            parseInitList();
            return true;
        }
        if (at(AngelScriptTypeParsing.PRIMITIVE_TYPES)) {
            // a conversion, float(a)
            PsiBuilder.Marker expression = mark();
            types().parseType();
            if (at(LPARENTH)) {
                parseArgumentList();
            }
            else {
                error(AngelScriptLocalize.parserExpectedToken("("));
            }
            expression.done(CONSTRUCT_EXPRESSION);
            return true;
        }
        if (atName() || at(COLONCOLON)) {
            parseReference();
            return true;
        }
        return false;
    }

    /**
     * {@code ns::a}, each qualifier a reference of its own - or {@code array<int>(3)}, a type with template arguments
     * called.
     */
    private void parseReference() {
        if (atTemplateArguments() && speculate(() -> types().parseType() && at(LPARENTH))) {
            PsiBuilder.Marker expression = mark();
            types().parseType();
            parseArgumentList();
            expression.done(CONSTRUCT_EXPRESSION);
            return;
        }

        PsiBuilder.Marker reference = mark();
        consume(COLONCOLON);
        expectName();
        reference.done(REFERENCE_EXPRESSION);
        while (at(COLONCOLON) && NAMES.contains(lookAhead(1))) {
            reference = reference.precede();
            advance();
            consumeName();
            reference.done(REFERENCE_EXPRESSION);
        }
    }

    /**
     * Whether a {@code <} follows the qualified name here - {@code a < b} or {@code array<int>}.
     */
    private boolean atTemplateArguments() {
        int i = at(COLONCOLON) ? 1 : 0;
        while (NAMES.contains(lookAhead(i))) {
            i++;
            if (lookAhead(i) != COLONCOLON) {
                break;
            }
            i++;
        }
        return lookAhead(i) == LT;
    }

    /**
     * {@code f"Name {Value :.2f}"}: the text, and an interpolation for each {@code { }} - its expression, and the
     * specifier the lexer reads after it.
     */
    private void parseFormatString() {
        PsiBuilder.Marker string = mark();
        advance();
        while (!eof()) {
            if (consume(FORMAT_STRING_TEXT)) {
                continue;
            }
            if (!at(FORMAT_INTERPOLATION_START)) {
                break;
            }

            PsiBuilder.Marker interpolation = mark();
            advance();
            if (!parseAssignment()) {
                error(AngelScriptLocalize.parserExpectedExpression());
            }
            consume(FORMAT_SPECIFIER);
            if (!consume(FORMAT_INTERPOLATION_END)) {
                // skip what does not parse, to the end of the { }
                while (!eof() && !at(FORMAT_INTERPOLATION_END) && !at(FORMAT_STRING_END) && !at(FORMAT_STRING_TEXT)) {
                    errorAndAdvance(AngelScriptLocalize.parserExpectedToken("}"));
                }
                consume(FORMAT_INTERPOLATION_END);
            }
            interpolation.done(FORMAT_INTERPOLATION);
        }
        expect(FORMAT_STRING_END, "\"");
        string.done(FORMAT_STRING_EXPRESSION);
    }

    /**
     * {@code cast<T>(a)}
     */
    private void parseCast() {
        PsiBuilder.Marker expression = mark();
        advance();
        expect(LT, "<");
        if (!types().parseType()) {
            error(AngelScriptLocalize.parserExpectedType());
        }
        expect(GT, ">");
        expect(LPARENTH, "(");
        if (!parseAssignment()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        expect(RPARENTH, ")");
        expression.done(CAST_EXPRESSION);
    }

    /**
     * {@code function(a, int b) { ... }}: a parameter is a name alone, or a type with a name or without.
     */
    private void parseLambda() {
        PsiBuilder.Marker lambda = mark();
        advance();
        PsiBuilder.Marker list = mark();
        advance();
        if (!at(RPARENTH)) {
            do {
                PsiBuilder.Marker parameter = mark();
                IElementType next = lookAhead(1);
                if (atName() && (next == COMMA || next == RPARENTH)) {
                    consumeName();
                }
                else {
                    if (!types().parseType()) {
                        error(AngelScriptLocalize.parserExpectedType());
                    }
                    types().parseTypeModifier();
                    consumeName();
                }
                parameter.done(PARAMETER);
            }
            while (consume(COMMA));
        }
        expect(RPARENTH, ")");
        list.done(PARAMETER_LIST);
        statements().parseBlock();
        lambda.done(LAMBDA_EXPRESSION);
    }

    /**
     * {@code {1, 2, {3, 4}}}; an item may be left out, {@code {1, , 3}}.
     */
    public void parseInitList() {
        PsiBuilder.Marker list = mark();
        advance();
        while (!eof() && !at(RBRACE)) {
            if (consume(COMMA)) {
                continue;
            }
            if (at(LBRACE)) {
                parseInitList();
            }
            else if (!parseAssignment()) {
                error(AngelScriptLocalize.parserExpectedExpression());
                break;
            }
            if (!at(RBRACE) && !expect(COMMA, ",")) {
                break;
            }
        }
        expect(RBRACE, "}");
        list.done(INIT_LIST);
    }

    /**
     * {@code (a, name: b)}
     */
    public void parseArgumentList() {
        parseArguments(RPARENTH, ")");
    }

    private void parseArguments(IElementType closing, String closingText) {
        PsiBuilder.Marker list = mark();
        advance();
        if (!at(closing)) {
            do {
                if (atName() && lookAhead(1) == COLON) {
                    PsiBuilder.Marker named = mark();
                    consumeName();
                    advance();
                    if (!parseAssignment()) {
                        error(AngelScriptLocalize.parserExpectedExpression());
                    }
                    named.done(NAMED_ARGUMENT);
                }
                else if (!parseAssignment()) {
                    error(AngelScriptLocalize.parserExpectedExpression());
                }
            }
            while (consume(COMMA));
        }
        expect(closing, closingText);
        list.done(ARGUMENT_LIST);
    }
}
