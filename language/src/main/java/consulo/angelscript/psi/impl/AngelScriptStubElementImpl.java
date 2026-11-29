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

import consulo.angelscript.psi.AngelScriptAccess;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.AngelScriptVariableDeclaration;
import consulo.angelscript.psi.stub.AngelScriptDeclarationFlags;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.language.ast.ASTNode;
import consulo.language.impl.psi.stub.StubBasedPsiElementBase;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.IStubElementType;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A declaration with a stub: read from the stub until the tree is needed.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public abstract class AngelScriptStubElementImpl<S extends AngelScriptDeclarationStub<?>> extends StubBasedPsiElementBase<S> {
    protected AngelScriptStubElementImpl(ASTNode node) {
        super(node);
    }

    protected AngelScriptStubElementImpl(S stub, IStubElementType<?, ?> type) {
        super(stub, type);
    }

    /**
     * The flags of {@link AngelScriptDeclarationStub}: of the stub, or - with no stub - of the tree, by the same
     * {@link AngelScriptDeclarationFlags} which made the stub.
     */
    public int getDeclarationFlags() {
        S stub = getGreenStub();
        return stub == null ? AngelScriptDeclarationFlags.compute(this) : stub.getFlags();
    }

    public boolean hasDeclarationFlag(int flag) {
        return (getDeclarationFlags() & flag) != 0;
    }

    /**
     * Whether this is a member of a class or an interface - a variable through its declaration list.
     */
    public boolean isMember() {
        PsiElement parent = getParent();
        if (parent instanceof AngelScriptVariableDeclaration declaration) {
            parent = declaration.getParent();
        }
        return parent instanceof AngelScriptClassDeclaration;
    }

    /**
     * The access of a member, or null for what is no member.
     */
    public @Nullable AngelScriptAccess getAccess() {
        if (!isMember()) {
            return null;
        }
        int flags = getDeclarationFlags();
        if ((flags & AngelScriptDeclarationStub.PRIVATE) != 0) {
            return AngelScriptAccess.PRIVATE;
        }
        if ((flags & AngelScriptDeclarationStub.PROTECTED) != 0) {
            return AngelScriptAccess.PROTECTED;
        }
        return AngelScriptAccess.PUBLIC;
    }

    /**
     * The children of this element of class {@code type}: from the stubs while there is no tree.
     */
    protected <T extends PsiElement> List<T> stubOrPsiChildren(Class<T> type) {
        return AngelScriptPsiUtil.declarationChildren(this, type);
    }

    /**
     * The node type alone, so a tree dump does not change between a stub and a tree.
     */
    @Override
    public String toString() {
        return getElementType().toString();
    }
}
