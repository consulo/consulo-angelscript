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
package consulo.angelscript.psi.impl;

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.AngelScriptSourcePosition;
import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.language.ast.ASTNode;
import consulo.language.impl.ast.LeafElement;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNameIdentifierOwner;
import consulo.language.util.IncorrectOperationException;
import consulo.localize.LocalizeValue;
import consulo.navigation.ItemPresentation;
import consulo.ui.image.Image;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.VirtualFileManager;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.NavigableMap;

/**
 * What the declarations share, with a stub and without: the name, rename, presentation and navigation.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
final class AngelScriptNamedElements {
    private AngelScriptNamedElements() {
    }

    /**
     * The first identifier among the children - the name of most declarations.
     */
    static @Nullable PsiElement firstIdentifier(PsiElement element) {
        ASTNode identifier = element.getNode().findChildByType(AngelScriptTokens.IDENTIFIER);
        return identifier == null ? null : identifier.getPsi();
    }

    static PsiElement rename(PsiNameIdentifierOwner element, String name) throws IncorrectOperationException {
        PsiElement identifier = element.getNameIdentifier();
        if (identifier == null || !(identifier.getNode() instanceof LeafElement leaf)) {
            throw new IncorrectOperationException("No name to rename in " + element);
        }
        leaf.replaceWithText(name);
        return element;
    }

    /**
     * The name, and where it is declared: its namespaces and classes, or its file in the global namespace - from the
     * stubs, as the icon is.
     */
    static ItemPresentation presentation(PsiNameIdentifierOwner element) {
        return new ItemPresentation() {
            @Override
            public LocalizeValue getPresentableText() {
                String name = element.getName();
                return name == null ? LocalizeValue.empty() : LocalizeValue.of(name);
            }

            @Override
            public @Nullable String getLocationString() {
                String container = AngelScriptDeclarations.containerName(element);
                PsiFile file = element.getContainingFile();
                return !container.isEmpty() || file == null ? container : file.getName();
            }

            @Override
            public @Nullable Image getIcon() {
                return null;
            }
        };
    }

    /**
     * Where a generated declaration comes from in C++, or null for one written in a script.
     */
    static @Nullable PsiElement sourceElement(PsiElement element) {
        PsiFile containingFile = element.getContainingFile();
        NavigableMap<Integer, AngelScriptSourcePosition> positions = containingFile == null ? null : containingFile.getUserData(AngelScriptFile.SOURCE_POSITIONS);
        Map.Entry<Integer, AngelScriptSourcePosition> entry = positions == null ? null : positions.floorEntry(element.getTextOffset());
        if (entry == null) {
            return null;
        }
        VirtualFile source = VirtualFileManager.getInstance().findFileByUrl(entry.getValue().fileUrl());
        PsiFile file = source == null ? null : element.getManager().findFile(source);
        return file == null ? null : file.findElementAt(entry.getValue().offset());
    }
}
