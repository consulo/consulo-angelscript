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

import consulo.angelscript.psi.AngelScriptFile;
import consulo.annotation.component.ComponentScope;
import consulo.annotation.component.ExtensionAPI;
import consulo.language.psi.PsiElement;

import java.util.List;

/**
 * Declarations which no script holds - those the host application registers, read from its C++ source. A provider
 * answers in AngelScript PSI, which it may generate: resolve, members and types then work on them as on any other.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionAPI(ComponentScope.APPLICATION)
public interface AngelScriptDeclarationProvider {
    /**
     * The declarations named {@code name} in the namespace {@code path} which {@code from} sees.
     */
    List<PsiElement> find(AngelScriptFile from, String path, String name);

    /**
     * All declarations in the namespace {@code path} which {@code from} sees, for completion; a provider of very many
     * may leave the global namespace out.
     */
    default List<PsiElement> declarationsIn(AngelScriptFile from, String path) {
        return List.of();
    }
}
