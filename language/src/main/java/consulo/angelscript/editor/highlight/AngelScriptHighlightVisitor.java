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

import consulo.angelscript.psi.AngelScriptReferenceExpression;
import consulo.angelscript.psi.AngelScriptTypeReference;
import consulo.angelscript.psi.impl.AngelScriptNamedElementImpl;
import consulo.colorScheme.TextAttributesKey;
import consulo.language.editor.rawHighlight.HighlightInfo;
import consulo.language.editor.rawHighlight.HighlightInfoHolder;
import consulo.language.editor.rawHighlight.HighlightInfoType;
import consulo.language.editor.rawHighlight.HighlightVisitor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiReference;
import org.jspecify.annotations.Nullable;

/**
 * Colors the name of every declaration by what it declares, and of every reference by what it resolves to.
 *
 * @author VISTALL
 * @since 2026-11-24
 */
public class AngelScriptHighlightVisitor implements HighlightVisitor {
    private @Nullable HighlightInfoHolder myHolder;

    @Override
    public void visit(PsiElement element) {
        if (element instanceof AngelScriptNamedElementImpl named) {
            PsiElement identifier = named.getNameIdentifier();
            String name = named.getName();
            if (identifier != null && name != null) {
                highlight(identifier, AngelScriptSemanticHighlighting.keyOf(named, name, true));
            }
        }
        else if (element instanceof AngelScriptReferenceExpression reference) {
            highlightReference(reference.getReferenceNameElement(), reference.getReference());
        }
        else if (element instanceof AngelScriptTypeReference reference) {
            highlightReference(reference.getReferenceNameElement(), reference.getReference());
        }
    }

    private void highlightReference(@Nullable PsiElement nameElement, @Nullable PsiReference reference) {
        PsiElement target = reference == null ? null : reference.resolve();
        if (nameElement != null && target != null) {
            highlight(nameElement, AngelScriptSemanticHighlighting.keyOf(target, nameElement.getText(), false));
        }
    }

    private void highlight(PsiElement nameElement, @Nullable TextAttributesKey key) {
        if (key != null && myHolder != null) {
            myHolder.add(HighlightInfo.newHighlightInfo(HighlightInfoType.INFORMATION).range(nameElement).textAttributes(key).create());
        }
    }

    @Override
    public boolean analyze(PsiFile file, boolean updateWholeFile, HighlightInfoHolder holder, Runnable action) {
        myHolder = holder;
        try {
            action.run();
        }
        finally {
            myHolder = null;
        }
        return true;
    }
}
