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
package consulo.angelscript.psi;

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.impl.AngelScriptElementImpl;
import consulo.angelscript.psi.resolve.AngelScriptTypeNameReference;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The name of a type, {@code ns::Name<int>}; its qualifier is a type reference of its own.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptTypeReference extends AngelScriptElementImpl {
    public AngelScriptTypeReference(ASTNode node) {
        super(node);
    }

    public @Nullable AngelScriptTypeReference getQualifier() {
        return AngelScriptPsiUtil.child(this, AngelScriptTypeReference.class);
    }

    public @Nullable PsiElement getReferenceNameElement() {
        return findChildByType(AngelScriptTokens.IDENTIFIER);
    }

    public @Nullable String getReferenceName() {
        PsiElement name = getReferenceNameElement();
        return name == null ? null : name.getText();
    }

    /**
     * {@code ::Name}, of the global namespace.
     */
    public boolean isGlobal() {
        PsiElement first = getFirstChild();
        return first != null && first.getNode().getElementType() == AngelScriptTokens.COLONCOLON;
    }

    /**
     * {@code [a, b]} of {@code a::b::Name}.
     */
    public List<String> getQualifierSegments() {
        List<String> segments = new ArrayList<>();
        for (AngelScriptTypeReference segment = getQualifier(); segment != null; segment = segment.getQualifier()) {
            segments.add(0, Objects.requireNonNullElse(segment.getReferenceName(), ""));
        }
        return segments;
    }

    /**
     * {@code ::a::b::Name}: the innermost qualifier, or the reference itself, starts at the global namespace.
     */
    public boolean isQualifiedFromGlobal() {
        AngelScriptTypeReference innermost = this;
        while (innermost.getQualifier() != null) {
            innermost = innermost.getQualifier();
        }
        return innermost.isGlobal();
    }

    public List<AngelScriptType> getTemplateArguments() {
        PsiElement list = AngelScriptPsiUtil.child(this, AngelScriptElements.TEMPLATE_ARGUMENT_LIST);
        return list == null ? List.of() : AngelScriptPsiUtil.children(list, AngelScriptType.class);
    }

    @Override
    public @Nullable PsiReference getReference() {
        return getReferenceNameElement() == null ? null : new AngelScriptTypeNameReference(this);
    }
}
