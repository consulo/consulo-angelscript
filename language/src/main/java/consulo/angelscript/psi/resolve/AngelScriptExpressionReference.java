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

import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptReferenceExpression;
import consulo.language.psi.PsiElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * A name in an expression: a member of the qualifier's type after {@code .}, a declaration of the qualifier's
 * namespace after {@code ::}, or one of the scopes around. A variable or a function comes before a type of the same
 * name, which a call constructs - unless the name qualifies another, where a namespace or a type does.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptExpressionReference extends AngelScriptReferenceBase<AngelScriptReferenceExpression> {
    public AngelScriptExpressionReference(AngelScriptReferenceExpression element) {
        super(element, Objects.requireNonNull(element.getReferenceNameElement()));
    }

    @Override
    protected List<PsiElement> resolveTargets() {
        AngelScriptReferenceExpression element = getElement();
        String name = element.getReferenceName();
        if (name == null) {
            return List.of();
        }

        if (element.isMemberAccess()) {
            AngelScriptResolvedType type = AngelScriptTypeInference.typeOf(element.getQualifier());
            if (type != null && type.declaration() instanceof AngelScriptClassDeclaration classDeclaration) {
                return AngelScriptResolver.members(classDeclaration, name, AngelScriptResolver.ANY);
            }
            return List.of();
        }

        boolean qualifies = element.getParent() instanceof AngelScriptReferenceExpression parent
            && !parent.isMemberAccess() && parent.getQualifier() == element;
        Predicate<PsiElement> filter = qualifies ? AngelScriptResolver.TYPES_AND_NAMESPACES : AngelScriptResolver.ANY;

        List<PsiElement> targets = element.getQualifier() == null && !element.isGlobal()
            ? AngelScriptResolver.resolveName(name, element, filter)
            : AngelScriptResolver.resolveInNamespaces(element.getScopeSegments(), element.isQualifiedFromGlobal(), name, element, filter);
        return qualifies ? targets : valuesFirst(targets);
    }

    private static List<PsiElement> valuesFirst(List<PsiElement> targets) {
        List<PsiElement> sorted = new ArrayList<>(targets.size());
        for (PsiElement target : targets) {
            if (AngelScriptResolver.isValue(target)) {
                sorted.add(target);
            }
        }
        for (PsiElement target : targets) {
            if (!AngelScriptResolver.isValue(target)) {
                sorted.add(target);
            }
        }
        return sorted;
    }
}
