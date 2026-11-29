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
package consulo.angelscript.psi.stub;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.language.ast.ASTNode;
import consulo.language.psi.stub.DefaultStubBuilder;
import consulo.language.psi.stub.IStubFileElementType;
import consulo.language.psi.stub.PsiFileStub;
import consulo.language.psi.stub.StubBuilder;

/**
 * The file: its stubs are the declarations of the file, its namespaces and its classes - never those of a body, whose
 * locals no index wants.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public class AngelScriptFileStubElementType extends IStubFileElementType<PsiFileStub<?>> {
    public AngelScriptFileStubElementType() {
        super("ANGELSCRIPT_FILE", AngelScriptLanguage.INSTANCE);
    }

    @Override
    public StubBuilder getBuilder() {
        return new DefaultStubBuilder() {
            @Override
            public boolean skipChildProcessingWhenBuildingStubs(ASTNode parent, ASTNode node) {
                return node.getElementType() == AngelScriptElements.BLOCK_STATEMENT;
            }
        };
    }

    @Override
    public int getStubVersion() {
        return 2;
    }

    @Override
    public String getExternalId() {
        return "angelscript.FILE";
    }
}
