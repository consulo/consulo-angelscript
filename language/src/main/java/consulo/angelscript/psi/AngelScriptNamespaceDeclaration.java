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

import consulo.angelscript.psi.impl.AngelScriptStubNamedElementImpl;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.angelscript.psi.stub.AngelScriptStubElementType;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * {@code namespace a::b { ... }}: it declares {@code b} in {@code a}, and {@code a} where it stands.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptNamespaceDeclaration extends AngelScriptStubNamedElementImpl<AngelScriptDeclarationStub<AngelScriptNamespaceDeclaration>> {
    public AngelScriptNamespaceDeclaration(ASTNode node) {
        super(node);
    }

    public AngelScriptNamespaceDeclaration(AngelScriptDeclarationStub<AngelScriptNamespaceDeclaration> stub, AngelScriptStubElementType<AngelScriptNamespaceDeclaration> type) {
        super(stub, type);
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        return AngelScriptPsiUtil.lastIdentifier(this);
    }

    /**
     * {@code b} of {@code namespace a::b}; the stub holds the whole {@code a::b}.
     */
    @Override
    public @Nullable String getName() {
        AngelScriptDeclarationStub<AngelScriptNamespaceDeclaration> stub = getGreenStub();
        if (stub == null) {
            return super.getName();
        }
        String path = stub.getName();
        if (path == null) {
            return null;
        }
        int separator = path.lastIndexOf("::");
        return separator < 0 ? path : path.substring(separator + 2);
    }

    /**
     * {@code [a, b]} of {@code namespace a::b}.
     */
    public List<String> getSegments() {
        AngelScriptDeclarationStub<AngelScriptNamespaceDeclaration> stub = getGreenStub();
        if (stub == null) {
            return AngelScriptPsiUtil.identifiers(this);
        }
        String path = stub.getName();
        return path == null || path.isEmpty() ? List.of() : List.of(path.split("::"));
    }
}
