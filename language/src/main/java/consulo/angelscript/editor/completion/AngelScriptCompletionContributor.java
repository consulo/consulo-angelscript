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
package consulo.angelscript.editor.completion;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptParameter;
import consulo.angelscript.psi.AngelScriptReferenceExpression;
import consulo.angelscript.psi.AngelScriptType;
import consulo.angelscript.psi.AngelScriptTypeReference;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.angelscript.psi.resolve.AngelScriptResolvedType;
import consulo.angelscript.psi.resolve.AngelScriptResolver;
import consulo.angelscript.psi.resolve.AngelScriptTypeInference;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.ast.IElementType;
import consulo.language.editor.completion.CompletionContributor;
import consulo.language.editor.completion.CompletionParameters;
import consulo.language.editor.completion.CompletionResultSet;
import consulo.language.editor.completion.CompletionType;
import consulo.language.editor.completion.lookup.LookupElementBuilder;
import consulo.language.editor.completion.lookup.ParenthesesInsertHandler;
import consulo.language.icon.IconDescriptorUpdaters;
import consulo.language.pattern.StandardPatterns;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Completes names from what resolve sees - the scopes around, the namespaces searched, the members after {@code .},
 * the declarations of a namespace after {@code ::} - and the keywords of the place: of a declaration, of a
 * statement, of a type, of an expression.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptCompletionContributor extends CompletionContributor {
    private static final List<String> TYPE_KEYWORDS = List.of(
        "void", "bool", "int", "int8", "int16", "int32", "int64", "uint", "uint8", "uint16", "uint32", "uint64", "float", "float32", "float64", "double", "auto",
        "const"
    );
    private static final List<String> EXPRESSION_KEYWORDS = List.of("this", "super", "null", "nullptr", "true", "false", "cast", "Cast", "function", "not");
    private static final List<String> STATEMENT_KEYWORDS = List.of(
        "if", "else", "for", "foreach", "while", "do", "return", "break", "continue", "switch", "case", "default", "try", "catch", "using"
    );
    private static final List<String> DECLARATION_KEYWORDS = List.of(
        "class", "interface", "enum", "namespace", "funcdef", "typedef", "import", "using", "shared", "external", "abstract", "final", "mixin",
        "private", "protected"
    );

    public AngelScriptCompletionContributor() {
        extend(CompletionType.BASIC, StandardPatterns.psiElement(AngelScriptTokens.IDENTIFIER).withLanguage(AngelScriptLanguage.INSTANCE),
            (parameters, context, result) -> addVariants(parameters, result));
    }

    @RequiredReadAction
    private static void addVariants(CompletionParameters parameters, CompletionResultSet result) {
        PsiElement position = parameters.getPosition();
        PsiElement parent = position.getParent();
        if (parent instanceof AngelScriptReferenceExpression reference && reference.getReferenceNameElement() == position) {
            addExpressionVariants(reference, result);
        }
        else if (parent instanceof AngelScriptTypeReference reference && reference.getReferenceNameElement() == position) {
            addTypeVariants(reference, result);
        }
    }

    @RequiredReadAction
    private static void addExpressionVariants(AngelScriptReferenceExpression reference, CompletionResultSet result) {
        if (reference.isMemberAccess()) {
            AngelScriptResolvedType type = AngelScriptTypeInference.typeOf(reference.getQualifier());
            if (type != null && type.declaration() instanceof AngelScriptClassDeclaration classDeclaration) {
                // a constructor or a destructor is no member to call on an object
                addDeclarations(AngelScriptResolver.collectMembers(classDeclaration, member -> AngelScriptResolver.ANY.test(member)
                    && !(member instanceof AngelScriptFunctionDeclaration function && (function.isConstructor() || function.isDestructor()))), result);
            }
            return;
        }
        if (reference.getQualifier() != null || reference.isGlobal()) {
            addDeclarations(AngelScriptResolver.collectNamespaceVariants(reference.getScopeSegments(), reference.isQualifiedFromGlobal(), reference,
                AngelScriptResolver.ANY), result);
            return;
        }

        addDeclarations(AngelScriptResolver.collectVariants(reference, AngelScriptResolver.ANY), result);
        addKeywords(EXPRESSION_KEYWORDS, result);
        // a name alone at the start of a statement may begin one
        PsiElement statement = reference.getParent();
        if (statement != null && statement.getNode().getElementType() == AngelScriptElements.EXPRESSION_STATEMENT
            && statement.getFirstChild() == reference) {
            addKeywords(STATEMENT_KEYWORDS, result);
            addKeywords(TYPE_KEYWORDS, result);
        }
    }

    @RequiredReadAction
    private static void addTypeVariants(AngelScriptTypeReference reference, CompletionResultSet result) {
        if (reference.getQualifier() != null || reference.isGlobal()) {
            addDeclarations(AngelScriptResolver.collectNamespaceVariants(reference.getQualifierSegments(), reference.isQualifiedFromGlobal(), reference,
                AngelScriptResolver.TYPES_AND_NAMESPACES), result);
            return;
        }

        addDeclarations(AngelScriptResolver.collectVariants(reference, AngelScriptResolver.TYPES_AND_NAMESPACES), result);
        addKeywords(TYPE_KEYWORDS, result);
        // the type a declaration starts with: what is written may be a keyword of a declaration or a statement instead
        if (reference.getParent() instanceof AngelScriptType type && type.getParent() != null && type.getParent().getParent() != null) {
            IElementType container = type.getParent().getParent().getNode().getElementType();
            if (container == AngelScriptElements.BLOCK_STATEMENT || container == AngelScriptElements.CASE_CLAUSE) {
                addKeywords(STATEMENT_KEYWORDS, result);
            }
            else if (type.getParent().getParent() == reference.getContainingFile()
                || container == AngelScriptElements.NAMESPACE_DECLARATION
                || container == AngelScriptElements.CLASS_DECLARATION
                || container == AngelScriptElements.INTERFACE_DECLARATION) {
                addKeywords(DECLARATION_KEYWORDS, result);
            }
        }
    }

    @RequiredReadAction
    private static void addDeclarations(List<PsiElement> declarations, CompletionResultSet result) {
        // an inner declaration hides an outer one of its name; overloads all show
        Set<String> hidden = new HashSet<>();
        for (PsiElement declaration : declarations) {
            if (!(declaration instanceof PsiNamedElement named) || named.getName() == null) {
                continue;
            }
            String name = named.getName();
            boolean function = declaration instanceof AngelScriptFunctionDeclaration f && !f.isFuncdef();
            if (!function && !hidden.add(name)) {
                continue;
            }

            LookupElementBuilder lookup = LookupElementBuilder.create(declaration, name).withIcon(IconDescriptorUpdaters.getIcon(declaration, 0));
            String typeText = typeText(declaration);
            if (typeText != null) {
                lookup = lookup.withTypeText(typeText);
            }
            if (function) {
                List<AngelScriptParameter> functionParameters = ((AngelScriptFunctionDeclaration) declaration).getParameters();
                lookup = lookup.withTailText(parameterText(functionParameters), true)
                    .withInsertHandler(ParenthesesInsertHandler.getInstance(!functionParameters.isEmpty()));
            }
            result.addElement(lookup);
        }
    }

    private static @Nullable String typeText(PsiElement declaration) {
        AngelScriptType type = null;
        if (declaration instanceof AngelScriptVariable variable) {
            type = variable.getType();
        }
        else if (declaration instanceof AngelScriptParameter parameter) {
            type = parameter.getType();
        }
        else if (declaration instanceof AngelScriptVirtualProperty property) {
            type = property.getType();
        }
        else if (declaration instanceof AngelScriptFunctionDeclaration function) {
            type = function.getReturnType();
        }
        return type == null ? null : type.getText();
    }

    private static String parameterText(List<AngelScriptParameter> parameters) {
        StringBuilder text = new StringBuilder("(");
        for (int i = 0; i < parameters.size(); i++) {
            text.append(i == 0 ? "" : ", ").append(parameters.get(i).getText());
        }
        return text.append(')').toString();
    }

    private static void addKeywords(List<String> keywords, CompletionResultSet result) {
        for (String keyword : keywords) {
            result.addElement(LookupElementBuilder.create(keyword).bold());
        }
    }

    @Override
    public Language getLanguage() {
        return AngelScriptLanguage.INSTANCE;
    }
}
