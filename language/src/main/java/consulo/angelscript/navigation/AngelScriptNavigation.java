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

import consulo.angelscript.index.AngelScriptDeclarationIndex;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.application.util.function.Processor;
import consulo.content.scope.SearchScope;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiManager;
import consulo.language.psi.search.FindSymbolParameters;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.language.psi.stub.IdFilter;
import consulo.navigation.NavigationItem;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Go to Class and Go to Symbol over the {@link AngelScriptDeclarationIndex}: the names come from its keys, the
 * declarations from the files under them.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
final class AngelScriptNavigation {
    private AngelScriptNavigation() {
    }

    static void processNames(Function<String, @Nullable String> nameOfKey, Processor<String> processor, SearchScope scope,
                             @Nullable IdFilter filter) {
        FileBasedIndex.getInstance().processAllKeys(AngelScriptDeclarationIndex.NAME, key -> {
            String name = nameOfKey.apply(key);
            return name == null || processor.process(name);
        }, scope, filter);
    }

    static void processElements(String key, String name, Predicate<PsiElement> kind, Processor<NavigationItem> processor,
                                FindSymbolParameters parameters) {
        PsiManager manager = PsiManager.getInstance(parameters.getProject());
        FileBasedIndex.getInstance().getFilesWithKey(AngelScriptDeclarationIndex.NAME, Set.of(key), virtualFile -> {
            if (!(manager.findFile(virtualFile) instanceof AngelScriptFile file)) {
                return true;
            }
            for (PsiElement element : AngelScriptDeclarations.findNamed(file, name)) {
                if (kind.test(element) && element instanceof NavigationItem item && !processor.process(item)) {
                    return false;
                }
            }
            return true;
        }, parameters.getSearchScope());
    }
}
