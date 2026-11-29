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
package consulo.angelscript.navigation;

import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.angelscript.psi.stub.index.AngelScriptIndexKeys;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.util.function.Processor;
import consulo.project.content.scope.ProjectAwareSearchScope;
import consulo.content.scope.SearchScope;
import consulo.ide.navigation.GotoClassOrTypeContributor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.search.FindSymbolParameters;
import consulo.language.psi.stub.IdFilter;
import consulo.language.psi.stub.StubIndex;
import consulo.navigation.NavigationItem;
import org.jspecify.annotations.Nullable;

/**
 * Classes, interfaces, structs, enums, funcdefs and typedefs, by the stub index of type names.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptGotoClassContributor implements GotoClassOrTypeContributor {
    @Override
    public void processNames(Processor<String> processor, SearchScope scope, @Nullable IdFilter filter) {
        StubIndex.getInstance().processAllKeys(AngelScriptIndexKeys.TYPE_NAME, processor, (ProjectAwareSearchScope) scope, filter);
    }

    @Override
    public void processElementsWithName(String name, Processor<NavigationItem> processor, FindSymbolParameters parameters) {
        StubIndex.getInstance().processElements(AngelScriptIndexKeys.TYPE_NAME, name, parameters.getProject(), parameters.getSearchScope(),
            parameters.getIdFilter(), PsiNamedElement.class, element -> !(element instanceof NavigationItem item) || processor.process(item));
    }

    @Override
    public @Nullable String getQualifiedName(NavigationItem item) {
        if (!(item instanceof PsiNamedElement named) || named.getName() == null) {
            return null;
        }
        String path = AngelScriptDeclarations.namespacePath((PsiElement) item);
        return path.isEmpty() ? named.getName() : path + "::" + named.getName();
    }

    @Override
    public @Nullable String getQualifiedNameSeparator() {
        return "::";
    }
}
