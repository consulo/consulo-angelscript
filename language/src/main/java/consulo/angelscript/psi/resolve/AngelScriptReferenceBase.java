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

import consulo.document.util.TextRange;
import consulo.language.impl.ast.LeafElement;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementResolveResult;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.PsiPolyVariantReferenceBase;
import consulo.language.psi.ResolveResult;
import consulo.language.psi.resolve.ResolveCache;
import consulo.language.util.IncorrectOperationException;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A name: the identifier is its range, and what it means is computed once per change of PSI, in the
 * {@link ResolveCache}. Overloads are all results.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public abstract class AngelScriptReferenceBase<T extends PsiElement> extends PsiPolyVariantReferenceBase<T> {
    private static final ResolveCache.PolyVariantContextResolver<AngelScriptReferenceBase<?>> RESOLVER =
        (reference, file, incompleteCode) -> PsiElementResolveResult.createResults(reference.resolveTargets());

    protected AngelScriptReferenceBase(T element, PsiElement nameElement) {
        super(element, TextRange.from(nameElement.getStartOffsetInParent(), nameElement.getTextLength()), false);
    }

    /**
     * The declarations the name means, the one to navigate to first.
     */
    protected abstract List<PsiElement> resolveTargets();

    @Override
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        PsiFile file = getElement().getContainingFile();
        if (file == null) {
            return PsiElementResolveResult.createResults(resolveTargets());
        }
        return ResolveCache.getInstance(file.getProject()).resolveWithCaching(this, RESOLVER, true, incompleteCode, file);
    }

    @Override
    public @Nullable PsiElement resolve() {
        ResolveResult[] results = multiResolve(false);
        return results.length == 0 ? null : results[0].getElement();
    }

    @Override
    public boolean isReferenceTo(PsiElement element) {
        if (!(element instanceof PsiNamedElement named) || !getCanonicalText().equals(named.getName())) {
            return false;
        }
        for (ResolveResult result : multiResolve(false)) {
            if (getElement().getManager().areElementsEquivalent(result.getElement(), element)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        PsiElement identifier = getElement().findElementAt(getRangeInElement().getStartOffset());
        if (identifier == null || !(identifier.getNode() instanceof LeafElement leaf)) {
            throw new IncorrectOperationException("No identifier to rename at " + getRangeInElement());
        }
        leaf.replaceWithText(newElementName);
        return getElement();
    }

    @Override
    public Object[] getVariants() {
        return EMPTY_ARRAY;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof AngelScriptReferenceBase<?> that && getClass() == that.getClass() && getElement().equals(that.getElement())
            && getRangeInElement().equals(that.getRangeInElement());
    }

    @Override
    public int hashCode() {
        return getElement().hashCode() * 31 + getRangeInElement().hashCode();
    }
}
