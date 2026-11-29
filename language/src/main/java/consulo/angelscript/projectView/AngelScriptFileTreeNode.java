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
import consulo.project.Project;
import consulo.project.ui.view.tree.AbstractTreeNode;
import consulo.project.ui.view.tree.PsiFileNode;
import consulo.project.ui.view.tree.ViewSettings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A script, its declarations its children when members are shown.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public class AngelScriptFileTreeNode extends PsiFileNode {
    public AngelScriptFileTreeNode(Project project, AngelScriptFile file, ViewSettings settings) {
        super(project, file, settings);
    }

    @Override
    public Collection<AbstractTreeNode> getChildrenImpl() {
        List<AbstractTreeNode> children = new ArrayList<>();
        if (getValue() instanceof AngelScriptFile file && getSettings().isShowMembers()) {
            AngelScriptDeclarationTreeNode.addNodes(getProject(), getSettings(), file.getDeclarations(), children);
        }
        return children;
    }
}
