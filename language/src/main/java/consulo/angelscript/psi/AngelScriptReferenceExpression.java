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
import consulo.angelscript.psi.resolve.AngelScriptExpressionReference;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A name in an expression: {@code a}, {@code ns::a} - its qualifier a reference expression of its own - or
 * {@code obj.a}, a member of what the qualifier expression is.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptReferenceExpression extends AngelScriptElementImpl {
    public AngelScriptReferenceExpression(ASTNode node) {
        super(node);
    }

    /**
     * The expression before the {@code .} or the {@code ::}, or null.
     */
    public @Nullable PsiElement getQualifier() {
        PsiElement first = getFirstChild();
        return first instanceof AngelScriptElementImpl ? first : null;
    }

    /**
     * {@code obj.a}: a member of the qualifier's type.
     */
    public boolean isMemberAccess() {
        return AngelScriptPsiUtil.hasToken(this, AngelScriptTokens.DOT);
    }

    /**
     * {@code ::a}, of the global namespace.
     */
    public boolean isGlobal() {
        PsiElement first = getFirstChild();
        return first != null && first.getNode().getElementType() == AngelScriptTokens.COLONCOLON;
    }

    /**
     * {@code [a, b]} of {@code a::b::name}; none for a member access, {@code obj.name}.
     */
    public List<String> getScopeSegments() {
        List<String> segments = new ArrayList<>();
        if (!isMemberAccess()) {
            for (PsiElement segment = getQualifier(); segment instanceof AngelScriptReferenceExpression reference && !reference.isMemberAccess();
                 segment = reference.getQualifier()) {
                segments.add(0, Objects.requireNonNullElse(reference.getReferenceName(), ""));
            }
        }
        return segments;
    }

    /**
     * {@code ::a::b::name}: the innermost scope qualifier, or the reference itself, starts at the global namespace.
     */
    public boolean isQualifiedFromGlobal() {
        AngelScriptReferenceExpression innermost = this;
        while (!innermost.isMemberAccess() && innermost.getQualifier() instanceof AngelScriptReferenceExpression qualifier
            && !qualifier.isMemberAccess()) {
            innermost = qualifier;
        }
        return innermost.isGlobal();
    }

    public @Nullable PsiElement getReferenceNameElement() {
        return AngelScriptPsiUtil.lastIdentifier(this);
    }

    public @Nullable String getReferenceName() {
        PsiElement name = getReferenceNameElement();
        return name == null ? null : name.getText();
    }

    @Override
    public @Nullable PsiReference getReference() {
        return getReferenceNameElement() == null ? null : new AngelScriptExpressionReference(this);
    }
}
