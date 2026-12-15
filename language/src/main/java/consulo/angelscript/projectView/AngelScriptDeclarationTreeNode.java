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

import consulo.annotation.access.RequiredReadAction;
import consulo.util.concurrent.coroutine.Coroutine;
import consulo.navigation.NavigationResult;
import consulo.navigation.NavigationRequest;
import consulo.navigation.NavigateOptions;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptNamedElement;
import consulo.angelscript.psi.AngelScriptNamespaceDeclaration;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.AngelScriptVariableDeclaration;
import consulo.language.icon.IconDescriptorUpdaters;
import consulo.language.psi.PsiElement;
import consulo.navigation.Navigatable;
import consulo.project.Project;
import consulo.project.ui.view.tree.AbstractTreeNode;
import consulo.project.ui.view.tree.ProjectViewNode;
import consulo.project.ui.view.tree.ViewSettings;
import consulo.ui.ex.tree.PresentationData;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A declaration of a script: a namespace, a class or an enum lists what it declares. Name, icon and children come
 * from the stubs.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public class AngelScriptDeclarationTreeNode extends ProjectViewNode<AngelScriptNamedElement> {
    public AngelScriptDeclarationTreeNode(@Nullable Project project, AngelScriptNamedElement declaration, ViewSettings settings) {
        super(project, declaration, settings);
    }

    static void addNodes(@Nullable Project project, ViewSettings settings, List<? extends AngelScriptNamedElement> declarations,
                         List<AbstractTreeNode> nodes) {
        for (AngelScriptNamedElement declaration : declarations) {
            nodes.add(new AngelScriptDeclarationTreeNode(project, declaration, settings));
        }
    }

    @Override
    public Collection<? extends AbstractTreeNode<?>> getChildren() {
        AngelScriptNamedElement declaration = getValue();
        if (!(declaration instanceof AngelScriptNamespaceDeclaration || declaration instanceof AngelScriptClassDeclaration
            || declaration instanceof AngelScriptEnumDeclaration)) {
            return List.of();
        }
        List<AngelScriptNamedElement> members = new ArrayList<>();
        for (PsiElement child : AngelScriptPsiUtil.declarationChildren(declaration, PsiElement.class)) {
            if (child instanceof AngelScriptVariableDeclaration variables) {
                members.addAll(variables.getVariables());
            }
            else if (child instanceof AngelScriptNamedElement named) {
                members.add(named);
            }
        }
        List<AbstractTreeNode> nodes = new ArrayList<>();
        addNodes(getProject(), getSettings(), members, nodes);
        List<AbstractTreeNode<?>> children = new ArrayList<>();
        for (AbstractTreeNode node : nodes) {
            children.add(node);
        }
        return children;
    }

    @Override
    public boolean contains(VirtualFile file) {
        return false;
    }

    @Override
    public Coroutine<NavigationRequest, NavigationResult> navigateAsync() {
        return getValue() instanceof Navigatable navigatable ? navigatable.navigateAsync() : Navigatable.noNavigation();
    }

    @Override
    @RequiredReadAction
    public NavigateOptions calcNavigateOptions() {
        return getValue() instanceof Navigatable navigatable ? navigatable.calcNavigateOptions() : NavigateOptions.NONE;
    }

    @Override
    protected void update(PresentationData presentation) {
        AngelScriptNamedElement declaration = getValue();
        if (declaration == null || !declaration.isValid()) {
            return;
        }
        presentation.setPresentableText(declaration.getName());
        presentation.setIcon(IconDescriptorUpdaters.getIcon(declaration, 0));
    }
}
