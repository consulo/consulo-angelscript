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

import consulo.angelscript.AngelScriptLanguage;
import consulo.language.file.FileViewProvider;
import consulo.language.impl.psi.PsiFileBase;
import consulo.language.psi.PsiElement;
import consulo.util.dataholder.Key;
import consulo.virtualFileSystem.fileType.FileType;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;

/**
 * A script or a predefined file - which one its file type tells.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptFile extends PsiFileBase {
    /**
     * Of a file a {@link consulo.angelscript.psi.resolve.AngelScriptDeclarationProvider} generates: the start offsets
     * of its declarations, and where in C++ source each comes from, which navigation goes to.
     */
    public static final Key<NavigableMap<Integer, AngelScriptSourcePosition>> SOURCE_POSITIONS = Key.create("AngelScriptFile.SOURCE_POSITIONS");

    public AngelScriptFile(FileViewProvider viewProvider) {
        super(viewProvider, AngelScriptLanguage.INSTANCE);
    }

    @Override
    public FileType getFileType() {
        return getViewProvider().getFileType();
    }

    /**
     * The declarations of the file - not of its namespaces - from its stubs while it has no tree.
     */
    public List<AngelScriptNamedElement> getDeclarations() {
        List<AngelScriptNamedElement> declarations = new ArrayList<>();
        for (PsiElement child : AngelScriptPsiUtil.declarationChildren(this, PsiElement.class)) {
            if (child instanceof AngelScriptVariableDeclaration variables) {
                declarations.addAll(variables.getVariables());
            }
            else if (child instanceof AngelScriptNamedElement named) {
                declarations.add(named);
            }
        }
        return declarations;
    }

    @Override
    public String toString() {
        return "AngelScriptFile:" + getName();
    }
}
