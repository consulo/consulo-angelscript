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

import consulo.angelscript.fileType.AngelScriptFileType;
import consulo.execution.debug.evaluation.XDebuggerEditorsProviderBase;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.project.Project;
import consulo.virtualFileSystem.fileType.FileType;
import org.jspecify.annotations.Nullable;

/**
 * The editors of breakpoint conditions, watches and evaluated expressions: the text is AngelScript.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public class AngelScriptDebuggerEditorsProvider extends XDebuggerEditorsProviderBase {
    public static final AngelScriptDebuggerEditorsProvider INSTANCE = new AngelScriptDebuggerEditorsProvider();

    @Override
    public FileType getFileType() {
        return AngelScriptFileType.INSTANCE;
    }

    @Override
    protected PsiFile createExpressionCodeFragment(Project project, String text, @Nullable PsiElement context, boolean isPhysical) {
        return new AngelScriptExpressionCodeFragment(project, text, context, isPhysical);
    }
}
