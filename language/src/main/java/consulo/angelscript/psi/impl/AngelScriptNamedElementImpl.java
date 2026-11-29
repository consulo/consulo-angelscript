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

import consulo.angelscript.psi.AngelScriptNamedElement;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.util.IncorrectOperationException;
import consulo.navigation.ItemPresentation;
import org.jspecify.annotations.Nullable;

/**
 * A declaration with a name and no stub - a parameter, a template parameter: the identifier is its first one.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public abstract class AngelScriptNamedElementImpl extends AngelScriptElementImpl implements AngelScriptNamedElement {
    protected AngelScriptNamedElementImpl(ASTNode node) {
        super(node);
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        return AngelScriptNamedElements.firstIdentifier(this);
    }

    @Override
    public @Nullable String getName() {
        PsiElement identifier = getNameIdentifier();
        return identifier == null ? null : identifier.getText();
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        return AngelScriptNamedElements.rename(this, name);
    }

    @Override
    public ItemPresentation getPresentation() {
        return AngelScriptNamedElements.presentation(this);
    }

    @Override
    public int getTextOffset() {
        PsiElement identifier = getNameIdentifier();
        return identifier == null ? super.getTextOffset() : identifier.getTextOffset();
    }
}
