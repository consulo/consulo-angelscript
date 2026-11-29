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
package consulo.angelscript.projectView;

import consulo.angelscript.psi.AngelScriptFile;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.dumb.DumbAware;
import consulo.language.psi.PsiElement;
import consulo.project.ui.view.tree.AbstractTreeNode;
import consulo.project.ui.view.tree.SelectableTreeStructureProvider;
import consulo.project.ui.view.tree.ViewSettings;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A script in the project view lists its declarations, from its stubs, when it is expanded.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
@ExtensionImpl
public class AngelScriptProjectViewProvider implements SelectableTreeStructureProvider, DumbAware {
    /**
     * The file itself: a node is chosen without its tree.
     */
    @Override
    public @Nullable PsiElement getTopLevelElement(PsiElement element) {
        return element instanceof AngelScriptFile ? element : null;
    }

    @Override
    public Collection<AbstractTreeNode> modify(AbstractTreeNode parent, Collection<AbstractTreeNode> children, ViewSettings settings) {
        List<AbstractTreeNode> result = new ArrayList<>(children.size());
        for (AbstractTreeNode<?> child : children) {
            // listing a folder parses none of its scripts
            if (child.getValue() instanceof AngelScriptFile file) {
                result.add(new AngelScriptFileTreeNode(file.getProject(), file, settings));
            }
            else {
                result.add(child);
            }
        }
        return result;
    }
}
