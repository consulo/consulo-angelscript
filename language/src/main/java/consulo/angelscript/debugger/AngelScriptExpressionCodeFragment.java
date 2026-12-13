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
import consulo.angelscript.parser.AngelScriptExpressionFragmentElementType;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.language.file.light.LightVirtualFile;
import consulo.language.impl.file.SingleRootFileViewProvider;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiManager;
import consulo.project.Project;
import org.jspecify.annotations.Nullable;

/**
 * The text of a watch, of an evaluation, of a breakpoint condition: one expression, resolved in the code it is
 * evaluated at - the context.
 *
 * @author VISTALL
 * @since 2026-12-14
 */
public class AngelScriptExpressionCodeFragment extends AngelScriptFile {
    private final @Nullable PsiElement myContext;
    private final boolean myPhysical;

    public AngelScriptExpressionCodeFragment(Project project, CharSequence text, @Nullable PsiElement context, boolean physical) {
        super(new SingleRootFileViewProvider(
            PsiManager.getInstance(project),
            new LightVirtualFile("fragment.as", AngelScriptFileType.INSTANCE, text),
            physical
        ));
        init(AngelScriptExpressionFragmentElementType.INSTANCE, AngelScriptExpressionFragmentElementType.INSTANCE);
        ((SingleRootFileViewProvider) getViewProvider()).forceCachedPsi(this);
        myContext = context;
        myPhysical = physical;
    }

    @Override
    public @Nullable PsiElement getContext() {
        return myContext;
    }

    @Override
    public boolean isPhysical() {
        return myPhysical;
    }

    @Override
    public boolean isValid() {
        return super.isValid() && (myContext == null || myContext.isValid());
    }
}
