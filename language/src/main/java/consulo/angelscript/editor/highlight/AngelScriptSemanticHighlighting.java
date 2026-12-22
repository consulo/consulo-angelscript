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

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptEnumConstant;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptNamespaceDeclaration;
import consulo.angelscript.psi.AngelScriptParameter;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.AngelScriptTemplateParameter;
import consulo.angelscript.psi.AngelScriptTypedefDeclaration;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.colorScheme.TextAttributesKey;
import consulo.language.ast.IElementType;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.util.PsiTreeUtil;
import org.jspecify.annotations.Nullable;

/**
 * The color of a name by what it declares or resolves to, as Java and C# color theirs: a class or a struct as a
 * class, an enum constant or a constant as a static field, a field, a method, a local, a parameter; a call of a
 * function of a namespace and a variable of a namespace as static ones.
 *
 * @author VISTALL
 * @since 2026-11-24
 */
final class AngelScriptSemanticHighlighting {
    private AngelScriptSemanticHighlighting() {
    }

    /**
     * The color of a name written {@code name} which means {@code target}; {@code declaration} when it is the name
     * of {@code target} itself.
     */
    static @Nullable TextAttributesKey keyOf(PsiElement target, String name, boolean declaration) {
        if (target instanceof AngelScriptClassDeclaration classDeclaration) {
            return classDeclaration.isInterface() ? AngelScriptSyntaxHighlighter.INTERFACE_NAME : AngelScriptSyntaxHighlighter.CLASS_NAME;
        }
        if (target instanceof AngelScriptEnumDeclaration) {
            return AngelScriptSyntaxHighlighter.ENUM_NAME;
        }
        if (target instanceof AngelScriptTypedefDeclaration) {
            return AngelScriptSyntaxHighlighter.TYPE_ALIAS;
        }
        if (target instanceof AngelScriptTemplateParameter) {
            return AngelScriptSyntaxHighlighter.TEMPLATE_PARAMETER;
        }
        if (target instanceof AngelScriptNamespaceDeclaration) {
            return AngelScriptSyntaxHighlighter.NAMESPACE;
        }
        if (target instanceof AngelScriptEnumConstant) {
            return AngelScriptSyntaxHighlighter.CONSTANT;
        }
        if (target instanceof AngelScriptParameter) {
            return AngelScriptSyntaxHighlighter.PARAMETER;
        }
        if (target instanceof AngelScriptVariable variable) {
            return keyOfVariable(variable);
        }
        if (target instanceof AngelScriptVirtualProperty property) {
            // the value a setter is given resolves to its property
            if (!name.equals(property.getName())) {
                return AngelScriptSyntaxHighlighter.PARAMETER;
            }
            if (isMember(property)) {
                return AngelScriptSyntaxHighlighter.PROPERTY;
            }
            return isInNamespace(property) ? AngelScriptSyntaxHighlighter.STATIC_FIELD : AngelScriptSyntaxHighlighter.GLOBAL_VARIABLE;
        }
        if (target instanceof AngelScriptFunctionDeclaration function) {
            if (function.isFuncdef()) {
                return AngelScriptSyntaxHighlighter.TYPE_ALIAS;
            }
            if (function.isConstructor() || function.isDestructor()) {
                return AngelScriptSyntaxHighlighter.CLASS_NAME;
            }
            if (isMember(function)) {
                // Length of get_Length, an accessor read as a property
                return name.equals(function.getName()) ? AngelScriptSyntaxHighlighter.METHOD : AngelScriptSyntaxHighlighter.PROPERTY;
            }
            if (declaration) {
                return AngelScriptSyntaxHighlighter.FUNCTION_DECLARATION;
            }
            // a call of Gameplay::GetPlayerController, a static function of Unreal Engine or of a script namespace
            return isInNamespace(function) ? AngelScriptSyntaxHighlighter.STATIC_METHOD : AngelScriptSyntaxHighlighter.FUNCTION_CALL;
        }
        return null;
    }

    private static TextAttributesKey keyOfVariable(AngelScriptVariable variable) {
        for (PsiElement parent = variable.getParent(); parent != null && !(parent instanceof PsiFile); parent = parent.getParent()) {
            IElementType type = parent.getNode().getElementType();
            if (parent instanceof AngelScriptFunctionDeclaration || type == AngelScriptElements.LAMBDA_EXPRESSION
                || type == AngelScriptElements.BLOCK_STATEMENT) {
                return AngelScriptSyntaxHighlighter.LOCAL_VARIABLE;
            }
            if (parent instanceof AngelScriptClassDeclaration) {
                return AngelScriptSyntaxHighlighter.FIELD;
            }
        }
        // a global const is a constant
        PsiElement declaration = variable.getParent();
        if (declaration != null && declaration.getNode().getElementType() == AngelScriptElements.VARIABLE_DECLARATION
            && (AngelScriptPsiUtil.hasModifier(declaration, AngelScriptTokens.CONST_KEYWORD) || isConstType(declaration))) {
            return AngelScriptSyntaxHighlighter.CONSTANT;
        }
        return isInNamespace(variable) ? AngelScriptSyntaxHighlighter.STATIC_FIELD : AngelScriptSyntaxHighlighter.GLOBAL_VARIABLE;
    }

    /**
     * {@code const int Max = 10;}: the const is part of the type.
     */
    private static boolean isConstType(PsiElement declaration) {
        PsiElement type = AngelScriptPsiUtil.child(declaration, AngelScriptElements.TYPE);
        PsiElement first = type == null ? null : type.getFirstChild();
        return first != null && first.getNode().getElementType() == AngelScriptTokens.CONST_KEYWORD;
    }

    /**
     * A function or a variable of a namespace, outside any class - what Java calls static.
     */
    private static boolean isInNamespace(PsiElement element) {
        return PsiTreeUtil.getParentOfType(element, AngelScriptNamespaceDeclaration.class, AngelScriptClassDeclaration.class) instanceof AngelScriptNamespaceDeclaration;
    }

    private static boolean isMember(PsiNamedElement element) {
        return element.getParent() instanceof AngelScriptClassDeclaration;
    }
}
