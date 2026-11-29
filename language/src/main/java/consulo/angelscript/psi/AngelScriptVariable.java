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
package consulo.angelscript.psi;

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.impl.AngelScriptElementImpl;
import consulo.angelscript.psi.impl.AngelScriptStubNamedElementImpl;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.angelscript.psi.stub.AngelScriptStubElementType;
import consulo.angelscript.psi.impl.AngelScriptElementImpl;
import consulo.angelscript.psi.impl.AngelScriptStubNamedElementImpl;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.angelscript.psi.stub.AngelScriptStubElementType;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import org.jspecify.annotations.Nullable;

/**
 * One name of a variable declaration - a global, a member or a local - with its initializer.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptVariable extends AngelScriptStubNamedElementImpl<AngelScriptDeclarationStub<AngelScriptVariable>> {
    public AngelScriptVariable(ASTNode node) {
        super(node);
    }

    public AngelScriptVariable(AngelScriptDeclarationStub<AngelScriptVariable> stub, AngelScriptStubElementType<AngelScriptVariable> type) {
        super(stub, type);
    }

    /**
     * The type of the declaration, which its variables share.
     */
    public @Nullable AngelScriptType getType() {
        return getParent() instanceof AngelScriptVariableDeclaration declaration ? declaration.getType() : null;
    }

    /**
     * The expression after {@code =}, or null - for {@code Foo f(1)} too.
     */
    public @Nullable PsiElement getInitializer() {
        boolean afterEq = false;
        for (PsiElement child = getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNode().getElementType() == AngelScriptTokens.EQ) {
                afterEq = true;
            }
            else if (afterEq && child instanceof AngelScriptElementImpl) {
                return child;
            }
        }
        return null;
    }
}
