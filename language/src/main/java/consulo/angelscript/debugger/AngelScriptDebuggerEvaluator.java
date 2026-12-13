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
import consulo.angelscript.psi.AngelScriptReferenceExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.application.ReadAction;
import consulo.document.Document;
import consulo.document.util.TextRange;
import consulo.execution.debug.evaluation.XDebuggerEvaluator;
import consulo.language.ast.IElementType;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.project.Project;
import org.jspecify.annotations.Nullable;

/**
 * The evaluator of an AngelScript debugger: what the caret or the mouse is over - a variable, {@code this}, a member
 * chain {@code Owner.Ship.Speed} - but not the callee of a call, which evaluating would run.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public abstract class AngelScriptDebuggerEvaluator extends XDebuggerEvaluator {
    @Override
    public @Nullable TextRange getExpressionRangeAtOffset(Project project, Document document, int offset, boolean sideEffectsAllowed) {
        return ReadAction.compute(() -> {
            PsiFile file = PsiDocumentManager.getInstance(project).getPsiFile(document);
            PsiElement leaf = file == null ? null : file.findElementAt(offset);
            PsiElement expression = leaf == null ? null : expressionAt(leaf);
            return expression == null ? null : expression.getTextRange();
        });
    }

    @RequiredReadAction
    private static @Nullable PsiElement expressionAt(PsiElement leaf) {
        PsiElement parent = leaf.getParent();
        if (parent == null) {
            return null;
        }
        IElementType type = parent.getNode().getElementType();
        if (type == AngelScriptElements.THIS_EXPRESSION) {
            return parent;
        }
        if (!(parent instanceof AngelScriptReferenceExpression reference) || reference.getLastChild() != leaf) {
            return null;
        }
        PsiElement outer = reference.getParent();
        if (outer != null && outer.getNode().getElementType() == AngelScriptElements.CALL_EXPRESSION && outer.getFirstChild() == reference) {
            return null;
        }
        return reference;
    }
}
