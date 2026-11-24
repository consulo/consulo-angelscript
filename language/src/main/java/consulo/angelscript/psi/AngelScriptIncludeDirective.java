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
import consulo.angelscript.psi.resolve.AngelScriptIncludeReference;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiReference;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

/**
 * {@code #include "shared/geometry.as"}: the path is relative to the directory of the including file.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptIncludeDirective extends AngelScriptElementImpl {
    public AngelScriptIncludeDirective(ASTNode node) {
        super(node);
    }

    public @Nullable PsiElement getPathElement() {
        PsiElement path = findChildByType(AngelScriptTokens.STRING_LITERAL);
        return path == null ? findChildByType(AngelScriptTokens.CHARACTER_LITERAL) : path;
    }

    /**
     * The path without its quotes.
     */
    public @Nullable String getPath() {
        PsiElement element = getPathElement();
        if (element == null) {
            return null;
        }
        String text = element.getText();
        int end = text.length() > 1 && text.charAt(text.length() - 1) == text.charAt(0) ? text.length() - 1 : text.length();
        return text.substring(1, end);
    }

    public @Nullable PsiFile resolveFile() {
        String path = getPath();
        PsiFile file = getContainingFile().getOriginalFile();
        VirtualFile virtualFile = file.getVirtualFile();
        VirtualFile directory = virtualFile == null ? null : virtualFile.getParent();
        if (path == null || path.isEmpty() || directory == null) {
            return null;
        }
        VirtualFile target = directory.findFileByRelativePath(path.replace('\\', '/'));
        return target == null || target.isDirectory() ? null : getManager().findFile(target);
    }

    @Override
    public @Nullable PsiReference getReference() {
        return getPathElement() == null ? null : new AngelScriptIncludeReference(this);
    }
}
