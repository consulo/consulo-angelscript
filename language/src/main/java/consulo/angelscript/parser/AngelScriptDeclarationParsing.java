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

import java.util.Set;

/**
 * Declarations of a file, a namespace, a class and an interface, and the preprocessor lines among them.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptDeclarationParsing extends AngelScriptParsingBase {
    /**
     * Where declarations stand: a constructor needs a class, a function without a body is a method of an interface
     * or a prototype of a class.
     */
    public enum Scope {
        FILE,
        NAMESPACE,
        CLASS,
        INTERFACE
    }

    private static final TokenSet MODIFIERS = TokenSet.create(
        SHARED_KEYWORD,
        EXTERNAL_KEYWORD,
        ABSTRACT_KEYWORD,
        FINAL_KEYWORD,
        PRIVATE_KEYWORD,
        PROTECTED_KEYWORD,
        MIXIN_KEYWORD
    );

    private static final TokenSet FUNCTION_ATTRIBUTES = TokenSet.create(
        OVERRIDE_KEYWORD,
        FINAL_KEYWORD,
        EXPLICIT_KEYWORD,
        PROPERTY_KEYWORD,
        DELETE_KEYWORD
    );

    /**
     * The specifier macros of Hazelight's Angelscript for Unreal Engine, {@code UPROPERTY(EditAnywhere)}.
     */
    private static final Set<String> SPECIFIER_MACROS = Set.of("UCLASS", "USTRUCT", "UENUM", "UINTERFACE", "UFUNCTION", "UPROPERTY", "UMETA");

    public AngelScriptDeclarationParsing(AngelScriptParsingContext context) {
        super(context);
    }

    public void parseFile() {
        parseDeclarations(Scope.FILE);
    }

    /**
     * Declarations up to the end, or the {@code }} closing them, which is left to the caller.
     */
    private void parseDeclarations(Scope scope) {
        while (!eof() && !(scope != Scope.FILE && at(RBRACE))) {
            if (!parseDeclaration(scope)) {
                errorAndAdvance(AngelScriptLocalize.parserExpectedDeclaration());
            }
        }
    }

    private boolean parseDeclaration(Scope scope) {
        if (consume(SEMICOLON)) {
            return true;
        }

        IElementType type = token();
        if (at(DIRECTIVES)) {
            parseDirective();
            return true;
        }
        if (scope == Scope.CLASS && type == DEFAULT_KEYWORD) {
            parseDefaultStatement();
            return true;
        }
        if (atWord("access") && NAMES.contains(lookAhead(1)) && lookAhead(2) == EQ) {
            parseAccessDeclaration();
            return true;
        }
        if (type == NAMESPACE_KEYWORD) {
            parseNamespace();
            return true;
        }
        if (type == USING_KEYWORD) {
            parseUsing();
            return true;
        }
        if (type == IMPORT_KEYWORD) {
            parseImport();
            return true;
        }
        if (type == TYPEDEF_KEYWORD) {
            parseTypedef();
            return true;
        }

        PsiBuilder.Marker declaration = mark();
        boolean prefixed = parsePrefixes();
        PsiBuilder.Marker modifiers = mark();
        while (at(MODIFIERS)) {
            advance();
            prefixed = true;
        }
        modifiers.done(MODIFIER_LIST);

        type = token();
        if (atWord("struct") && NAMES.contains(lookAhead(1))) {
            parseClassOrInterface(declaration, CLASS_DECLARATION, Scope.CLASS);
            return true;
        }
        if ((atWord("event") || atWord("delegate")) && (lookAhead(1) == VOID_KEYWORD || NAMES.contains(lookAhead(1))
            || AngelScriptTypeParsing.PRIMITIVE_TYPES.contains(lookAhead(1)))) {
            parseFuncdef(declaration);
            return true;
        }
        if (type == CLASS_KEYWORD) {
            parseClassOrInterface(declaration, CLASS_DECLARATION, Scope.CLASS);
            return true;
        }
        if (type == INTERFACE_KEYWORD) {
            parseClassOrInterface(declaration, INTERFACE_DECLARATION, Scope.INTERFACE);
            return true;
        }
        if (type == ENUM_KEYWORD) {
            parseEnum(declaration);
            return true;
        }
        if (type == FUNCDEF_KEYWORD) {
            parseFuncdef(declaration);
            return true;
        }
        if (parseMember(declaration, scope, prefixed)) {
            return true;
        }
        declaration.rollbackTo();
        return false;
    }

    /**
     * A function, a variable or a virtual property, which all start with a type - or a constructor or a destructor
     * of a class, which do not.
     */
    private boolean parseMember(PsiBuilder.Marker declaration, Scope scope, boolean prefixed) {
        if (consume(TILDE)) {
            expectName();
            parseFunctionTail(declaration);
            return true;
        }
        if (scope == Scope.CLASS && atName() && lookAhead(1) == LPARENTH) {
            consumeName();
            parseFunctionTail(declaration);
            return true;
        }

        if (!types().parseType()) {
            if (!prefixed) {
                return false;
            }
            error(AngelScriptLocalize.parserExpectedType());
            declaration.done(VARIABLE_DECLARATION);
            return true;
        }
        // returned by reference
        consume(AND);

        if (!atName()) {
            error(AngelScriptLocalize.parserExpectedName());
            declaration.done(VARIABLE_DECLARATION);
            return true;
        }

        IElementType next = lookAhead(1);
        if (next == LPARENTH && (scope == Scope.INTERFACE || looksLikeFunction())) {
            consumeName();
            parseFunctionTail(declaration);
        }
        else if (next == LBRACE) {
            consumeName();
            parsePropertyAccessors();
            declaration.done(VIRTUAL_PROPERTY);
        }
        else {
            parseVariables();
            declaration.done(VARIABLE_DECLARATION);
        }
        return true;
    }

    /**
     * {@code Foo f(1);} is a variable constructed with arguments - a field too - and {@code Foo f(int);} a
     * prototype: a function has a body or attributes after its parameters, or parameters which read as types.
     */
    private boolean looksLikeFunction() {
        return speculate(() -> {
            consumeName();
            int depth = 0;
            do {
                if (at(LPARENTH)) {
                    depth++;
                }
                else if (at(RPARENTH)) {
                    depth--;
                }
                advance();
            }
            while (depth > 0 && !eof());
            return at(LBRACE) || at(CONST_KEYWORD) || at(FUNCTION_ATTRIBUTES);
        }) || speculate(() -> {
            consumeName();
            types().parseParameterList();
            return at(SEMICOLON);
        });
    }

    private void parseFunctionTail(PsiBuilder.Marker declaration) {
        types().parseParameterList();
        consume(CONST_KEYWORD);
        while (consume(FUNCTION_ATTRIBUTES)) {
            // override, final, explicit, property, delete
        }
        if (at(LBRACE)) {
            statements().parseBlock();
        }
        else {
            expect(SEMICOLON, ";");
        }
        declaration.done(FUNCTION_DECLARATION);
    }

    /**
     * {@code { get const { ... } set; }}
     */
    private void parsePropertyAccessors() {
        advance();
        while (!eof() && !at(RBRACE)) {
            boolean getter = atWord("get");
            if (!getter && !atWord("set")) {
                errorAndAdvance(AngelScriptLocalize.parserExpectedAccessor());
                continue;
            }

            PsiBuilder.Marker accessor = mark();
            consumeAs(getter ? GET_KEYWORD : SET_KEYWORD);
            consume(CONST_KEYWORD);
            while (consume(FUNCTION_ATTRIBUTES)) {
                // override, final
            }
            if (at(LBRACE)) {
                statements().parseBlock();
            }
            else {
                expect(SEMICOLON, ";");
            }
            accessor.done(PROPERTY_ACCESSOR);
        }
        expect(RBRACE, "}");
    }

    /**
     * The names of a variable declaration after its type, with their initializers, and the {@code ;}.
     */
    public void parseVariables() {
        do {
            PsiBuilder.Marker variable = mark();
            expectName();
            if (consume(EQ)) {
                if (at(LBRACE)) {
                    expressions().parseInitList();
                }
                else if (!expressions().parseAssignment()) {
                    error(AngelScriptLocalize.parserExpectedExpression());
                }
            }
            else if (at(LPARENTH)) {
                expressions().parseArgumentList();
            }
            variable.done(VARIABLE);
        }
        while (consume(COMMA));
        expect(SEMICOLON, ";");
    }

    private void parseClassOrInterface(PsiBuilder.Marker declaration, IElementType elementType, Scope scope) {
        if (at(IDENTIFIER)) {
            // struct, a value type of Hazelight's Angelscript
            consumeAs(STRUCT_KEYWORD);
        }
        else {
            advance();
        }
        expectName();
        if (at(LT)) {
            parseTemplateParameters();
        }
        if (!consume(SEMICOLON)) {
            if (at(COLON)) {
                PsiBuilder.Marker superTypes = mark();
                advance();
                do {
                    if (!types().parseTypeReference()) {
                        error(AngelScriptLocalize.parserExpectedName());
                    }
                }
                while (consume(COMMA));
                superTypes.done(SUPER_TYPE_LIST);
            }
            parseBody(scope);
        }
        declaration.done(elementType);
    }

    /**
     * {@code <T, class U>}
     */
    private void parseTemplateParameters() {
        PsiBuilder.Marker list = mark();
        advance();
        do {
            PsiBuilder.Marker parameter = mark();
            consume(CLASS_KEYWORD);
            expectName();
            parameter.done(TEMPLATE_PARAMETER);
        }
        while (consume(COMMA));
        expect(GT, ">");
        list.done(TEMPLATE_PARAMETER_LIST);
    }

    private void parseBody(Scope scope) {
        if (expect(LBRACE, "{")) {
            parseDeclarations(scope);
            expect(RBRACE, "}");
        }
    }

    /**
     * {@code enum E : uint8 { A, B = 2 }}, or a forward {@code enum E;}
     */
    private void parseEnum(PsiBuilder.Marker declaration) {
        advance();
        expectName();
        if (consume(COLON) && !types().parseType()) {
            error(AngelScriptLocalize.parserExpectedType());
        }
        if (!consume(SEMICOLON) && expect(LBRACE, "{")) {
            while (!eof() && !at(RBRACE)) {
                if (at(DIRECTIVES)) {
                    parseDirective();
                    continue;
                }
                if (!atName()) {
                    errorAndAdvance(AngelScriptLocalize.parserExpectedName());
                    continue;
                }

                PsiBuilder.Marker constant = mark();
                consumeName();
                if (consume(EQ) && !expressions().parseExpression()) {
                    error(AngelScriptLocalize.parserExpectedExpression());
                }
                if (atSpecifierMacro()) {
                    parseSpecifierList();
                }
                constant.done(ENUM_CONSTANT);
                if (!at(RBRACE) && !at(DIRECTIVES)) {
                    expect(COMMA, ",");
                }
            }
            expect(RBRACE, "}");
        }
        declaration.done(ENUM_DECLARATION);
    }

    /**
     * {@code funcdef void Callback(int);} - or {@code delegate void FSignature(int);} and
     * {@code event void FSignature(int);} of Hazelight's Angelscript, which declare a delegate type the same way.
     */
    private void parseFuncdef(PsiBuilder.Marker declaration) {
        if (atWord("event")) {
            consumeAs(EVENT_KEYWORD);
        }
        else if (atWord("delegate")) {
            consumeAs(DELEGATE_KEYWORD);
        }
        else {
            advance();
        }
        if (!types().parseType()) {
            error(AngelScriptLocalize.parserExpectedType());
        }
        consume(AND);
        expectName();
        types().parseParameterList();
        expect(SEMICOLON, ";");
        declaration.done(FUNCDEF_DECLARATION);
    }

    /**
     * {@code namespace a::b { ... }}
     */
    private void parseNamespace() {
        PsiBuilder.Marker declaration = mark();
        advance();
        expectName();
        while (consume(COLONCOLON)) {
            expectName();
        }
        parseBody(Scope.NAMESPACE);
        declaration.done(NAMESPACE_DECLARATION);
    }

    /**
     * {@code using namespace a::b;} - of a file, a namespace or a block.
     */
    public void parseUsing() {
        PsiBuilder.Marker declaration = mark();
        advance();
        expect(NAMESPACE_KEYWORD, "namespace");
        expectName();
        while (consume(COLONCOLON)) {
            expectName();
        }
        expect(SEMICOLON, ";");
        declaration.done(USING_NAMESPACE);
    }

    /**
     * {@code import void f(int) from "module";}
     */
    private void parseImport() {
        PsiBuilder.Marker declaration = mark();
        advance();
        if (!types().parseType()) {
            error(AngelScriptLocalize.parserExpectedType());
        }
        consume(AND);
        expectName();
        types().parseParameterList();
        while (consume(FUNCTION_ATTRIBUTES)) {
            // property, explicit
        }
        if (atWord("from")) {
            consumeAs(FROM_KEYWORD);
            if (!consume(STRINGS)) {
                error(AngelScriptLocalize.parserExpectedString());
            }
        }
        else {
            error(AngelScriptLocalize.parserExpectedToken("from"));
        }
        expect(SEMICOLON, ";");
        declaration.done(IMPORT_DECLARATION);
    }

    /**
     * {@code typedef float real;}
     */
    private void parseTypedef() {
        PsiBuilder.Marker declaration = mark();
        advance();
        if (!types().parseType()) {
            error(AngelScriptLocalize.parserExpectedType());
        }
        expectName();
        expect(SEMICOLON, ";");
        declaration.done(TYPEDEF_DECLARATION);
    }

    /**
     * What may stand in front of a declaration, in any order: metadata, {@code [editable]}, and of Hazelight's
     * Angelscript the specifiers, {@code UPROPERTY(EditAnywhere)}, and an access, {@code access:Internal}. Returns
     * whether there was any.
     */
    private boolean parsePrefixes() {
        boolean any = false;
        while (true) {
            if (at(LBRACKET)) {
                parseMetadata();
            }
            else if (atSpecifierMacro()) {
                parseSpecifierList();
            }
            else if (atWord("access") && lookAhead(1) == COLON) {
                PsiBuilder.Marker access = mark();
                consumeAs(ACCESS_KEYWORD);
                advance();
                expectName();
                access.done(ACCESS_MODIFIER);
            }
            else {
                return any;
            }
            any = true;
        }
    }

    /**
     * {@code [editable]}
     */
    private void parseMetadata() {
        PsiBuilder.Marker metadata = mark();
        advance();
        if (skipBalanced(RBRACKET, LBRACKET)) {
            error(AngelScriptLocalize.parserExpectedToken("]"));
        }
        metadata.done(METADATA);
    }

    private boolean atSpecifierMacro() {
        return at(IDENTIFIER) && SPECIFIER_MACROS.contains(myBuilder.getTokenText()) && lookAhead(1) == LPARENTH;
    }

    /**
     * {@code UPROPERTY(EditAnywhere, Category = "Options", meta = (ClampMin = 0))}: the specifiers are left tokens,
     * which Unreal Engine reads.
     */
    private void parseSpecifierList() {
        PsiBuilder.Marker specifiers = mark();
        advance();
        advance();
        if (skipBalanced(RPARENTH, LPARENTH)) {
            error(AngelScriptLocalize.parserExpectedToken(")"));
        }
        specifiers.done(SPECIFIER_LIST);
    }

    /**
     * Skips past the {@code closing} matching an opening already consumed; returns whether the end came first.
     */
    private boolean skipBalanced(IElementType closing, IElementType opening) {
        int depth = 1;
        while (!eof()) {
            if (at(opening)) {
                depth++;
            }
            else if (at(closing) && --depth == 0) {
                advance();
                return false;
            }
            advance();
        }
        return true;
    }

    /**
     * {@code default Mesh.RelativeLocation = FVector(0, 0, 10);}
     */
    private void parseDefaultStatement() {
        PsiBuilder.Marker statement = mark();
        advance();
        if (!expressions().parseAssignment()) {
            error(AngelScriptLocalize.parserExpectedExpression());
        }
        expect(SEMICOLON, ";");
        statement.done(DEFAULT_STATEMENT);
    }

    /**
     * {@code access Internal = private, UOther (readonly), * (editdefaults);}: the classes and the modifiers are left
     * tokens.
     */
    private void parseAccessDeclaration() {
        PsiBuilder.Marker declaration = mark();
        consumeAs(ACCESS_KEYWORD);
        consumeName();
        advance();
        while (!eof() && !at(SEMICOLON) && !at(RBRACE)) {
            advance();
        }
        expect(SEMICOLON, ";");
        declaration.done(ACCESS_DECLARATION);
    }

    /**
     * A preprocessor line: the directive and the tokens after it on its line - the path of an {@code #include}, the
     * condition of an {@code #if}.
     */
    public void parseDirective() {
        IElementType elementType = at(INCLUDE_DIRECTIVE) ? PREPROCESSOR_INCLUDE : PREPROCESSOR_DIRECTIVE;
        PsiBuilder.Marker directive = mark();
        int start = myBuilder.getCurrentOffset();
        advance();
        while (!eof() && !hasLineBreak(start, myBuilder.getCurrentOffset())) {
            advance();
        }
        directive.done(elementType);
    }

    /**
     * Whether a line ends between the offsets - one not escaped by a backslash, which continues the directive.
     */
    private boolean hasLineBreak(int start, int end) {
        CharSequence text = myBuilder.getOriginalText();
        for (int i = start; i < end; i++) {
            char c = text.charAt(i);
            if ((c == '\n' || c == '\r') && !isEscaped(text, start, i)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isEscaped(CharSequence text, int start, int lineBreak) {
        int i = lineBreak - 1;
        // the \n of a \r\n
        if (i >= start && text.charAt(lineBreak) == '\n' && text.charAt(i) == '\r') {
            i--;
        }
        while (i >= start && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
            i--;
        }
        return i >= start && text.charAt(i) == '\\';
    }
}
