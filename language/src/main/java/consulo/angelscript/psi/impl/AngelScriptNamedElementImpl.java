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
 * A declaration with a name: the identifier is its first one, which the subclass may choose otherwise.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public abstract class AngelScriptNamedElementImpl extends AngelScriptElementImpl implements PsiNameIdentifierOwner {
    protected AngelScriptNamedElementImpl(ASTNode node) {
        super(node);
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        return findChildByType(AngelScriptTokens.IDENTIFIER);
    }

    @Override
    public @Nullable String getName() {
        PsiElement identifier = getNameIdentifier();
        return identifier == null ? null : identifier.getText();
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        PsiElement identifier = getNameIdentifier();
        if (identifier == null || !(identifier.getNode() instanceof LeafElement leaf)) {
            throw new IncorrectOperationException("No name to rename in " + this);
        }
        leaf.replaceWithText(name);
        return this;
    }

    /**
     * The name, and where it is declared: its namespace, or its file in the global one.
     */
    @Override
    public ItemPresentation getPresentation() {
        return new ItemPresentation() {
            @Override
            public LocalizeValue getPresentableText() {
                String name = getName();
                return name == null ? LocalizeValue.empty() : LocalizeValue.of(name);
            }

            @Override
            public @Nullable String getLocationString() {
                String path = AngelScriptDeclarations.namespacePath(AngelScriptNamedElementImpl.this);
                return path.isEmpty() ? getContainingFile().getName() : path;
            }

            @Override
            public @Nullable Image getIcon() {
                return null;
            }
        };
    }

    /**
     * A generated declaration navigates to the C++ source it comes from.
     */
    @Override
    public PsiElement getNavigationElement() {
        NavigableMap<Integer, AngelScriptSourcePosition> positions = getContainingFile().getUserData(AngelScriptFile.SOURCE_POSITIONS);
        Map.Entry<Integer, AngelScriptSourcePosition> entry = positions == null ? null : positions.floorEntry(getTextOffset());
        if (entry != null) {
            VirtualFile source = VirtualFileManager.getInstance().findFileByUrl(entry.getValue().fileUrl());
            PsiFile file = source == null ? null : getManager().findFile(source);
            PsiElement element = file == null ? null : file.findElementAt(entry.getValue().offset());
            if (element != null) {
                return element;
            }
        }
        return super.getNavigationElement();
    }

    @Override
    public int getTextOffset() {
        PsiElement identifier = getNameIdentifier();
        return identifier == null ? super.getTextOffset() : identifier.getTextOffset();
    }
}
