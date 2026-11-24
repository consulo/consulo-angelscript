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

import consulo.angelscript.psi.AngelScriptIncludeDirective;
import consulo.document.util.TextRange;
import consulo.language.impl.ast.LeafElement;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReferenceBase;
import consulo.language.util.IncorrectOperationException;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * The path of an {@code #include}, to the file it names.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptIncludeReference extends PsiReferenceBase<AngelScriptIncludeDirective> {
    public AngelScriptIncludeReference(AngelScriptIncludeDirective element) {
        super(element, pathRange(element), false);
    }

    private static TextRange pathRange(AngelScriptIncludeDirective element) {
        PsiElement path = Objects.requireNonNull(element.getPathElement());
        int start = path.getStartOffsetInParent();
        int length = path.getTextLength();
        // without the quotes
        return length < 2 ? TextRange.from(start, length) : new TextRange(start + 1, start + length - 1);
    }

    @Override
    public @Nullable PsiElement resolve() {
        return getElement().resolveFile();
    }

    /**
     * The file renamed: the last part of the path becomes its new name.
     */
    @Override
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        PsiElement path = getElement().getPathElement();
        String oldPath = getElement().getPath();
        if (path == null || oldPath == null || !(path.getNode() instanceof LeafElement leaf)) {
            throw new IncorrectOperationException("No path to rename in " + getElement());
        }
        int separator = Math.max(oldPath.lastIndexOf('/'), oldPath.lastIndexOf('\\'));
        String text = path.getText();
        leaf.replaceWithText(text.charAt(0) + oldPath.substring(0, separator + 1) + newElementName + text.charAt(0));
        return getElement();
    }

    @Override
    public Object[] getVariants() {
        return EMPTY_ARRAY;
    }
}
