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
package consulo.angelscript.debugger;

import consulo.angelscript.psi.AngelScriptElements;
import consulo.annotation.access.RequiredReadAction;
import consulo.document.Document;
import consulo.document.FileDocumentManager;
import consulo.language.ast.IElementType;
import consulo.language.psi.PsiComment;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.language.psi.PsiWhiteSpace;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;

/**
 * The lines a script can stop at: those with code of a function body, or of a {@code default} statement - the engine
 * moves a breakpoint to the next line it has code for, or rejects it.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public final class AngelScriptBreakpointLines {
    private AngelScriptBreakpointLines() {
    }

    @RequiredReadAction
    public static boolean canStopAt(Project project, VirtualFile virtualFile, int line) {
        Document document = FileDocumentManager.getInstance().getDocument(virtualFile);
        if (document == null || line < 0 || line >= document.getLineCount()) {
            return false;
        }
        PsiFile file = PsiManager.getInstance(project).findFile(virtualFile);
        if (file == null) {
            return false;
        }
        PsiDocumentManager documentManager = PsiDocumentManager.getInstance(project);
        if (documentManager.isUncommited(document)) {
            documentManager.commitDocument(document);
        }
        int end = document.getLineEndOffset(line);
        for (int offset = document.getLineStartOffset(line); offset < end; ) {
            PsiElement leaf = file.findElementAt(offset);
            if (leaf == null) {
                return false;
            }
            if (!(leaf instanceof PsiWhiteSpace) && !(leaf instanceof PsiComment) && isInCode(leaf)) {
                return true;
            }
            offset = Math.max(offset + 1, leaf.getTextRange().getEndOffset());
        }
        return false;
    }

    private static boolean isInCode(PsiElement leaf) {
        for (PsiElement element = leaf.getParent(); element != null && !(element instanceof PsiFile); element = element.getParent()) {
            IElementType type = element.getNode().getElementType();
            if (type == AngelScriptElements.BLOCK_STATEMENT || type == AngelScriptElements.DEFAULT_STATEMENT) {
                return true;
            }
        }
        return false;
    }
}
