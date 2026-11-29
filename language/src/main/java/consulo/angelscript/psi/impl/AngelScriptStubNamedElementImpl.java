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
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.IStubElementType;
import consulo.language.util.IncorrectOperationException;
import consulo.navigation.ItemPresentation;
import org.jspecify.annotations.Nullable;

/**
 * A declaration with a stub and a name, which the stub holds.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public abstract class AngelScriptStubNamedElementImpl<S extends AngelScriptDeclarationStub<?>> extends AngelScriptStubElementImpl<S>
    implements AngelScriptNamedElement {
    protected AngelScriptStubNamedElementImpl(ASTNode node) {
        super(node);
    }

    protected AngelScriptStubNamedElementImpl(S stub, IStubElementType<?, ?> type) {
        super(stub, type);
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        return AngelScriptNamedElements.firstIdentifier(this);
    }

    @Override
    public @Nullable String getName() {
        S stub = getGreenStub();
        if (stub != null) {
            return stub.getName();
        }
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

    /**
     * A generated declaration navigates to the C++ source it comes from.
     */
    @Override
    public PsiElement getNavigationElement() {
        PsiElement source = AngelScriptNamedElements.sourceElement(this);
        return source == null ? super.getNavigationElement() : source;
    }

    @Override
    public int getTextOffset() {
        PsiElement identifier = getNameIdentifier();
        return identifier == null ? super.getTextOffset() : identifier.getTextOffset();
    }
}
