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

import consulo.angelscript.psi.AngelScriptTypeReference;
import consulo.language.psi.PsiElement;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * The name of a type reference: a type - or a namespace or a type, when the reference qualifies another.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptTypeNameReference extends AngelScriptReferenceBase<AngelScriptTypeReference> {
    public AngelScriptTypeNameReference(AngelScriptTypeReference element) {
        super(element, Objects.requireNonNull(element.getReferenceNameElement()));
    }

    @Override
    protected List<PsiElement> resolveTargets() {
        AngelScriptTypeReference element = getElement();
        String name = element.getReferenceName();
        if (name == null) {
            return List.of();
        }

        Predicate<PsiElement> filter = element.getParent() instanceof AngelScriptTypeReference
            ? AngelScriptResolver.TYPES_AND_NAMESPACES
            : AngelScriptResolver.TYPES;
        if (element.getQualifier() == null && !element.isGlobal()) {
            return AngelScriptResolver.resolveName(name, element, filter);
        }
        return AngelScriptResolver.resolveInNamespaces(element.getQualifierSegments(), element.isQualifiedFromGlobal(), name, element, filter);
    }
}
