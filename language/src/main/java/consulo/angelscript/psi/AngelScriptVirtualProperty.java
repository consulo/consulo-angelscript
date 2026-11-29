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
import org.jspecify.annotations.Nullable;

/**
 * {@code float Radius { get const { ... } set { ... } }}
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptVirtualProperty extends AngelScriptStubNamedElementImpl<AngelScriptDeclarationStub<AngelScriptVirtualProperty>> {
    public AngelScriptVirtualProperty(ASTNode node) {
        super(node);
    }

    public AngelScriptVirtualProperty(AngelScriptDeclarationStub<AngelScriptVirtualProperty> stub, AngelScriptStubElementType<AngelScriptVirtualProperty> type) {
        super(stub, type);
    }

    public @Nullable AngelScriptType getType() {
        return AngelScriptPsiUtil.child(this, AngelScriptType.class);
    }
}
