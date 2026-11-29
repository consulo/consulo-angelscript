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
package consulo.angelscript.editor;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.psi.AngelScriptAccess;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptParameter;
import consulo.angelscript.psi.AngelScriptTemplateParameter;
import consulo.angelscript.psi.impl.AngelScriptStubElementImpl;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.AllIcons;
import consulo.language.ast.IElementType;
import consulo.language.icon.IconDescriptor;
import consulo.language.icon.IconDescriptorUpdater;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.ui.image.Image;
import org.jspecify.annotations.Nullable;

/**
 * The icons of declarations - a Go to Class item, a project view node - decided from the stub: the kind, the access
 * on the right, the final mark of what cannot change. Nothing here loads the tree of a file with stubs.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
@ExtensionImpl
public class AngelScriptIconDescriptorUpdater implements IconDescriptorUpdater {
    @RequiredReadAction
    @Override
    public void updateIcon(IconDescriptor descriptor, PsiElement element, int flags) {
        // a file has the icon of its type; asking its tree would switch it off its stubs
        if (element instanceof PsiFile || element.getLanguage() != AngelScriptLanguage.INSTANCE) {
            return;
        }
        if (element instanceof AngelScriptParameter) {
            descriptor.setMainIcon(AllIcons.Nodes.Parameter);
            return;
        }
        if (element instanceof AngelScriptTemplateParameter) {
            descriptor.setMainIcon(AllIcons.Nodes.TypeAlias);
            return;
        }
        if (!(element instanceof AngelScriptStubElementImpl<?> declaration)) {
            return;
        }

        // the element type, the parents and the flags are all of the stub while there is one
        boolean member = declaration.isMember();
        int declarationFlags = declaration.getDeclarationFlags();
        Image icon = iconOf(declaration.getElementType(), member, declarationFlags);
        if (icon != null) {
            descriptor.setMainIcon(icon);
        }
        AngelScriptAccess access = declaration.getAccess();
        if (access != null) {
            descriptor.setRightIcon(switch (access) {
                case PUBLIC -> AllIcons.Nodes.C_public;
                case PROTECTED -> AllIcons.Nodes.C_protected;
                case PRIVATE -> AllIcons.Nodes.C_private;
            });
        }
        if ((declarationFlags & AngelScriptDeclarationStub.CONSTANT) != 0) {
            descriptor.addLayerIcon(AllIcons.Nodes.FinalMark);
        }
    }

    private static @Nullable Image iconOf(IElementType type, boolean member, int flags) {
        if (type == AngelScriptElements.NAMESPACE_DECLARATION) {
            return AllIcons.Nodes.Package;
        }
        if (type == AngelScriptElements.CLASS_DECLARATION) {
            // a struct is a class
            return AllIcons.Nodes.Class;
        }
        if (type == AngelScriptElements.INTERFACE_DECLARATION) {
            return AllIcons.Nodes.Interface;
        }
        if (type == AngelScriptElements.ENUM_DECLARATION) {
            return AllIcons.Nodes.Enum;
        }
        if (type == AngelScriptElements.TYPEDEF_DECLARATION || type == AngelScriptElements.FUNCDEF_DECLARATION) {
            return AllIcons.Nodes.TypeAlias;
        }
        if (type == AngelScriptElements.FUNCTION_DECLARATION || type == AngelScriptElements.IMPORT_DECLARATION) {
            return member ? AllIcons.Nodes.Method : AllIcons.Nodes.Function;
        }
        if (type == AngelScriptElements.VIRTUAL_PROPERTY) {
            return AllIcons.Nodes.Property;
        }
        if (type == AngelScriptElements.ENUM_CONSTANT) {
            return AllIcons.Nodes.Field;
        }
        if (type == AngelScriptElements.VARIABLE) {
            return member ? AllIcons.Nodes.Field : AllIcons.Nodes.Variable;
        }
        return null;
    }
}
