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
import consulo.language.ast.TokenSet;
import consulo.language.parser.PsiBuilder;

/**
 * Types, and the parameters which carry them.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptTypeParsing extends AngelScriptParsingBase {
    /**
     * The built-in types; {@code ?} - any type, of a registered function - and named types aside.
     */
    public static final TokenSet PRIMITIVE_TYPES = TokenSet.create(
        VOID_KEYWORD,
        BOOL_KEYWORD,
        INT_KEYWORD,
        INT8_KEYWORD,
        INT16_KEYWORD,
        INT32_KEYWORD,
        INT64_KEYWORD,
        UINT_KEYWORD,
        UINT8_KEYWORD,
        UINT16_KEYWORD,
        UINT32_KEYWORD,
        UINT64_KEYWORD,
        FLOAT_KEYWORD,
        FLOAT32_KEYWORD,
        FLOAT64_KEYWORD,
        DOUBLE_KEYWORD,
        AUTO_KEYWORD
    );

    private static final TokenSet REFERENCE_DIRECTIONS = TokenSet.create(IN_KEYWORD, OUT_KEYWORD, INOUT_KEYWORD);

    public AngelScriptTypeParsing(AngelScriptParsingContext context) {
        super(context);
    }

    public boolean atTypeStart() {
        return at(CONST_KEYWORD) || at(PRIMITIVE_TYPES) || at(QUEST) || at(COLONCOLON) || atName();
    }

    /**
     * {@code TYPE ::= ['const'] SCOPE DATATYPE ['<' TYPE {',' TYPE} '>'] {('[' ']') | ('@' ['const'])}}; consumes
     * nothing and returns false when no type starts here.
     */
    public boolean parseType() {
        if (!atTypeStart()) {
            return false;
        }

        PsiBuilder.Marker type = mark();
        consume(CONST_KEYWORD);
        if (!consume(PRIMITIVE_TYPES) && !consume(QUEST) && !parseTypeReference()) {
            error(AngelScriptLocalize.parserExpectedType());
        }

        while (true) {
            if (at(LBRACKET) && lookAhead(1) == RBRACKET) {
                advance();
                advance();
            }
            else if (consume(AT)) {
                consume(CONST_KEYWORD);
            }
            else {
                break;
            }
        }
        type.done(TYPE);
        return true;
    }

    /**
     * {@code ns::Name<int>}: each qualifier is a type reference of its own, the innermost the first name.
     */
    public boolean parseTypeReference() {
        if (!atName() && !at(COLONCOLON)) {
            return false;
        }

        PsiBuilder.Marker reference = mark();
        consume(COLONCOLON);
        expectName();
        parseTemplateArguments();
        reference.done(TYPE_REFERENCE);

        while (at(COLONCOLON) && NAMES.contains(lookAhead(1))) {
            reference = reference.precede();
            advance();
            consumeName();
            parseTemplateArguments();
            reference.done(TYPE_REFERENCE);
        }
        return true;
    }

    private void parseTemplateArguments() {
        if (!at(LT)) {
            return;
        }

        PsiBuilder.Marker list = mark();
        advance();
        do {
            if (!parseType()) {
                error(AngelScriptLocalize.parserExpectedType());
            }
        }
        while (consume(COMMA));
        // one > at a time: the lexer leaves >> two tokens
        expect(GT, ">");
        list.done(TEMPLATE_ARGUMENT_LIST);
    }

    /**
     * {@code (int a, const string &in b = "")}, or {@code (void)}.
     */
    public void parseParameterList() {
        PsiBuilder.Marker list = mark();
        expect(LPARENTH, "(");
        if (at(VOID_KEYWORD) && lookAhead(1) == RPARENTH) {
            advance();
        }
        else if (!at(RPARENTH)) {
            do {
                parseParameter();
            }
            while (consume(COMMA));
        }
        expect(RPARENTH, ")");
        list.done(PARAMETER_LIST);
    }

    /**
     * {@code TYPE TYPEMOD [IDENTIFIER] ['...' | ('=' EXPR)]}
     */
    private void parseParameter() {
        PsiBuilder.Marker parameter = mark();
        if (!parseType()) {
            error(AngelScriptLocalize.parserExpectedType());
        }
        parseTypeModifier();
        consumeName();
        if (!consume(ELLIPSIS) && consume(EQ) && !expressions().parseExpression()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        parameter.done(PARAMETER);
    }

    /**
     * {@code &in}, {@code &out}, {@code &inout} or a plain {@code &}; a registered function also writes {@code +}
     * for an auto handle and {@code if_handle_then_const}.
     */
    public void parseTypeModifier() {
        if (!consume(AND)) {
            return;
        }
        consume(REFERENCE_DIRECTIONS);
        consume(PLUS);
        if (atWord("if_handle_then_const")) {
            advance();
        }
    }
}
