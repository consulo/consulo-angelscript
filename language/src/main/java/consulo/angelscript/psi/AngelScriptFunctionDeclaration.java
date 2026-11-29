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
import consulo.angelscript.psi.impl.AngelScriptStubNamedElementImpl;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.angelscript.psi.stub.AngelScriptStubElementType;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A function, a method, a constructor or a destructor - and the two which share its shape: an {@code import} of a
 * function from another module and a {@code funcdef}, the type of a function handle.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptFunctionDeclaration extends AngelScriptStubNamedElementImpl<AngelScriptDeclarationStub<AngelScriptFunctionDeclaration>> {
    public AngelScriptFunctionDeclaration(ASTNode node) {
        super(node);
    }

    public AngelScriptFunctionDeclaration(AngelScriptDeclarationStub<AngelScriptFunctionDeclaration> stub, AngelScriptStubElementType<AngelScriptFunctionDeclaration> type) {
        super(stub, type);
    }

    public boolean isFuncdef() {
        return getElementType() == AngelScriptElements.FUNCDEF_DECLARATION;
    }

    public boolean isImport() {
        return getElementType() == AngelScriptElements.IMPORT_DECLARATION;
    }

    public boolean isDestructor() {
        AngelScriptDeclarationStub<AngelScriptFunctionDeclaration> stub = getGreenStub();
        return stub == null ? AngelScriptPsiUtil.hasToken(this, AngelScriptTokens.TILDE) : stub.is(AngelScriptDeclarationStub.DESTRUCTOR);
    }

    /**
     * A function without a return type which is not a destructor: {@code Circle(float radius)}.
     */
    public boolean isConstructor() {
        AngelScriptDeclarationStub<AngelScriptFunctionDeclaration> stub = getGreenStub();
        return stub == null ? getReturnType() == null && !isDestructor() && !isFuncdef() : stub.is(AngelScriptDeclarationStub.CONSTRUCTOR);
    }

    public @Nullable AngelScriptType getReturnType() {
        return AngelScriptPsiUtil.child(this, AngelScriptType.class);
    }

    public List<AngelScriptParameter> getParameters() {
        PsiElement list = AngelScriptPsiUtil.child(this, AngelScriptElements.PARAMETER_LIST);
        return list == null ? List.of() : AngelScriptPsiUtil.children(list, AngelScriptParameter.class);
    }

    public @Nullable PsiElement getBody() {
        return AngelScriptPsiUtil.child(this, AngelScriptElements.BLOCK_STATEMENT);
    }
}
