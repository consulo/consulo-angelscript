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
package consulo.angelscript.psi.resolve;

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptParameter;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.AngelScriptReferenceExpression;
import consulo.angelscript.psi.AngelScriptTemplateParameter;
import consulo.angelscript.psi.AngelScriptType;
import consulo.angelscript.psi.AngelScriptTypeReference;
import consulo.angelscript.psi.AngelScriptTypedefDeclaration;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.angelscript.psi.impl.AngelScriptElementImpl;
import consulo.application.util.RecursionManager;
import consulo.language.ast.IElementType;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import consulo.language.psi.util.PsiTreeUtil;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The type of an expression, as far as a member access needs it: what a variable, a parameter or a property is
 * declared with, what a function returns, what {@code this}, a cast or a construction is.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptTypeInference {
    private AngelScriptTypeInference() {
    }

    public static @Nullable AngelScriptResolvedType typeOf(@Nullable PsiElement expression) {
        if (expression == null) {
            return null;
        }
        return RecursionManager.doPreventingRecursion(expression, true, () -> compute(expression));
    }

    private static @Nullable AngelScriptResolvedType compute(PsiElement expression) {
        IElementType type = expression.getNode().getElementType();
        if (expression instanceof AngelScriptReferenceExpression reference) {
            return typeOfDeclaration(resolve(reference), ownerOf(reference));
        }
        if (type == AngelScriptElements.CALL_EXPRESSION) {
            return typeOfCall(expression);
        }
        if (type == AngelScriptElements.CONSTRUCT_EXPRESSION || type == AngelScriptElements.CAST_EXPRESSION) {
            return resolveType(AngelScriptPsiUtil.child(expression, AngelScriptType.class), null);
        }
        if (type == AngelScriptElements.THIS_EXPRESSION) {
            AngelScriptClassDeclaration enclosing = PsiTreeUtil.getParentOfType(expression, AngelScriptClassDeclaration.class);
            return enclosing == null ? null : new AngelScriptResolvedType(enclosing, List.of());
        }
        if (type == AngelScriptElements.SUPER_EXPRESSION) {
            AngelScriptClassDeclaration enclosing = PsiTreeUtil.getParentOfType(expression, AngelScriptClassDeclaration.class);
            if (enclosing != null) {
                for (AngelScriptTypeReference superType : enclosing.getSuperTypeReferences()) {
                    AngelScriptResolvedType resolved = resolveReference(superType, null);
                    if (resolved != null && resolved.declaration() instanceof AngelScriptClassDeclaration base && !base.isInterface()) {
                        return resolved;
                    }
                }
            }
            return null;
        }
        if (type == AngelScriptElements.PARENTHESIZED_EXPRESSION || type == AngelScriptElements.PREFIX_EXPRESSION) {
            // (a) and the handle @a are a; -a and !a are left to operator methods, which are not followed
            return typeOf(lastExpression(expression));
        }
        if (type == AngelScriptElements.POSTFIX_EXPRESSION || type == AngelScriptElements.ASSIGNMENT_EXPRESSION) {
            return typeOf(firstExpression(expression));
        }
        if (type == AngelScriptElements.CONDITIONAL_EXPRESSION) {
            List<AngelScriptElementImpl> operands = AngelScriptPsiUtil.children(expression, AngelScriptElementImpl.class);
            return operands.size() > 1 ? typeOf(operands.get(1)) : null;
        }
        if (type == AngelScriptElements.INDEX_EXPRESSION) {
            return typeOfOperatorCall(typeOf(firstExpression(expression)), "opIndex");
        }
        if (type == AngelScriptElements.FORMAT_STRING_EXPRESSION
            || type == AngelScriptElements.LITERAL_EXPRESSION && expression.getNode().findChildByType(AngelScriptTokens.STRINGS) != null) {
            // a string literal constructs the string type the host application registers
            for (PsiElement stringType : AngelScriptResolver.resolveName("string", expression, AngelScriptResolver.TYPES)) {
                return new AngelScriptResolvedType(stringType, List.of());
            }
        }
        return null;
    }

    private static @Nullable AngelScriptResolvedType typeOfCall(PsiElement call) {
        PsiElement callee = firstExpression(call);
        if (callee instanceof AngelScriptReferenceExpression reference) {
            PsiElement target = resolve(reference);
            if (target instanceof AngelScriptFunctionDeclaration function && !function.isFuncdef()) {
                if (function.isConstructor()) {
                    AngelScriptClassDeclaration owner = PsiTreeUtil.getParentOfType(function, AngelScriptClassDeclaration.class);
                    return owner == null ? null : new AngelScriptResolvedType(owner, List.of());
                }
                return resolveType(function.getReturnType(), ownerOf(reference));
            }
            if (target instanceof AngelScriptClassDeclaration classDeclaration) {
                return new AngelScriptResolvedType(classDeclaration, List.of());
            }
        }
        // a handle of a funcdef called
        AngelScriptResolvedType calleeType = typeOf(callee);
        if (calleeType != null && calleeType.declaration() instanceof AngelScriptFunctionDeclaration funcdef && funcdef.isFuncdef()) {
            return resolveType(funcdef.getReturnType(), null);
        }
        return null;
    }

    private static @Nullable AngelScriptResolvedType typeOfOperatorCall(@Nullable AngelScriptResolvedType operand, String method) {
        if (operand == null || !(operand.declaration() instanceof AngelScriptClassDeclaration classDeclaration)) {
            return null;
        }
        for (PsiElement member : AngelScriptResolver.members(classDeclaration, method, AngelScriptResolver::isValue)) {
            if (member instanceof AngelScriptFunctionDeclaration function) {
                return resolveType(function.getReturnType(), operand);
            }
        }
        return null;
    }

    /**
     * The type {@code declaration} - a variable, a parameter, a property - holds; {@code owner} is the type of the
     * object it is a member of, whose template arguments stand for the template parameters.
     */
    public static @Nullable AngelScriptResolvedType typeOfDeclaration(@Nullable PsiElement declaration, @Nullable AngelScriptResolvedType owner) {
        if (declaration instanceof AngelScriptVariable variable) {
            AngelScriptType type = variable.getType();
            if (type != null && type.isAuto()) {
                return typeOf(variable.getInitializer());
            }
            return resolveType(type, owner);
        }
        if (declaration instanceof AngelScriptParameter parameter) {
            AngelScriptType type = parameter.getType();
            if (type != null && type.isAuto() && parameter.getParent() instanceof PsiElement statement
                && statement.getNode().getElementType() == AngelScriptElements.FOREACH_STATEMENT) {
                return typeOfRangeElement(statement);
            }
            return resolveType(type, owner);
        }
        if (declaration instanceof AngelScriptVirtualProperty property) {
            return resolveType(property.getType(), owner);
        }
        return null;
    }

    /**
     * The element {@code for (auto Value : Values)} gives: Hazelight's preprocessor makes it
     * {@code auto It = Values.Iterator(); ... Value = It.Proceed();}.
     */
    private static @Nullable AngelScriptResolvedType typeOfRangeElement(PsiElement statement) {
        PsiElement colon = AngelScriptPsiUtil.child(statement, AngelScriptTokens.COLON);
        PsiElement iterable = colon == null ? null : PsiTreeUtil.skipWhitespacesAndCommentsForward(colon);
        if (iterable == null) {
            return null;
        }
        return typeOfOperatorCall(typeOfOperatorCall(typeOf(iterable), "Iterator"), "Proceed");
    }

    /**
     * What a written type means: its declaration, through a typedef, with a template parameter replaced by the
     * argument {@code owner} gives it.
     */
    public static @Nullable AngelScriptResolvedType resolveType(@Nullable AngelScriptType type, @Nullable AngelScriptResolvedType owner) {
        if (type == null || type.isArray()) {
            return null;
        }
        AngelScriptTypeReference reference = type.getTypeReference();
        return reference == null ? null : resolveReference(reference, owner);
    }

    private static @Nullable AngelScriptResolvedType resolveReference(AngelScriptTypeReference reference, @Nullable AngelScriptResolvedType owner) {
        PsiReference psiReference = reference.getReference();
        PsiElement target = psiReference == null ? null : psiReference.resolve();
        if (target instanceof AngelScriptTemplateParameter parameter) {
            if (owner != null && owner.declaration() instanceof AngelScriptClassDeclaration ownerClass) {
                int index = ownerClass.getTemplateParameters().indexOf(parameter);
                if (index >= 0 && index < owner.arguments().size()) {
                    return resolveType(owner.arguments().get(index), owner.context());
                }
            }
            return null;
        }
        if (target instanceof AngelScriptTypedefDeclaration typedef) {
            return resolveType(typedef.getType(), owner);
        }
        if (target instanceof AngelScriptClassDeclaration || target instanceof AngelScriptEnumDeclaration
            || target instanceof AngelScriptFunctionDeclaration) {
            return new AngelScriptResolvedType(target, reference.getTemplateArguments(), owner);
        }
        return null;
    }

    private static @Nullable PsiElement resolve(AngelScriptReferenceExpression reference) {
        PsiReference psiReference = reference.getReference();
        return psiReference == null ? null : psiReference.resolve();
    }

    private static @Nullable AngelScriptResolvedType ownerOf(AngelScriptReferenceExpression reference) {
        return reference.isMemberAccess() ? typeOf(reference.getQualifier()) : null;
    }

    private static @Nullable PsiElement firstExpression(PsiElement element) {
        return AngelScriptPsiUtil.child(element, AngelScriptElementImpl.class);
    }

    private static @Nullable PsiElement lastExpression(PsiElement element) {
        List<AngelScriptElementImpl> children = AngelScriptPsiUtil.children(element, AngelScriptElementImpl.class);
        return children.isEmpty() ? null : children.get(children.size() - 1);
    }
}
