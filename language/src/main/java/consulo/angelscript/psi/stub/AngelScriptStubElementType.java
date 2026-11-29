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
import consulo.language.ast.ASTNode;
import consulo.language.ast.IElementTypeAsPsiFactory;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.stub.IStubElementType;
import consulo.language.psi.stub.IndexSink;
import consulo.language.psi.stub.StubElement;
import consulo.language.psi.stub.StubInputStream;
import consulo.language.psi.stub.StubOutputStream;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * The element type of a declaration with a stub: the stub holds its name and flags, which the indexes read.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public class AngelScriptStubElementType<P extends PsiElement> extends IStubElementType<AngelScriptDeclarationStub<P>, P>
    implements IElementTypeAsPsiFactory {
    private final Function<ASTNode, P> myAstFactory;
    private final BiFunction<AngelScriptDeclarationStub<P>, AngelScriptStubElementType<P>, P> myStubFactory;
    private final ToIntFunction<P> myFlags;
    private final Function<P, @Nullable String> myStubName;

    public AngelScriptStubElementType(String debugName,
                                      Function<ASTNode, P> astFactory,
                                      BiFunction<AngelScriptDeclarationStub<P>, AngelScriptStubElementType<P>, P> stubFactory,
                                      ToIntFunction<P> flags) {
        this(debugName, astFactory, stubFactory, flags, psi -> psi instanceof PsiNamedElement named ? named.getName() : null);
    }

    /**
     * @param stubName the name the stub holds - {@code a::b} of a namespace, whose PSI name is {@code b}
     */
    public AngelScriptStubElementType(String debugName,
                                      Function<ASTNode, P> astFactory,
                                      BiFunction<AngelScriptDeclarationStub<P>, AngelScriptStubElementType<P>, P> stubFactory,
                                      ToIntFunction<P> flags,
                                      Function<P, @Nullable String> stubName) {
        super(debugName, AngelScriptLanguage.INSTANCE);
        myAstFactory = astFactory;
        myStubFactory = stubFactory;
        myFlags = flags;
        myStubName = stubName;
    }

    @Override
    public PsiElement createElement(ASTNode node) {
        return myAstFactory.apply(node);
    }

    @Override
    public P createPsi(AngelScriptDeclarationStub<P> stub) {
        return myStubFactory.apply(stub, this);
    }

    @Override
    public AngelScriptDeclarationStub<P> createStub(P psi, StubElement parentStub) {
        return new AngelScriptDeclarationStub<>(parentStub, this, myStubName.apply(psi), myFlags.applyAsInt(psi));
    }

    @Override
    public String getExternalId() {
        return "angelscript." + this;
    }

    @Override
    public void serialize(AngelScriptDeclarationStub<P> stub, StubOutputStream dataStream) throws IOException {
        dataStream.writeName(stub.getName());
        dataStream.writeVarInt(stub.getFlags());
    }

    @Override
    public AngelScriptDeclarationStub<P> deserialize(StubInputStream dataStream, @Nullable StubElement parentStub) throws IOException {
        String name = dataStream.readNameString();
        int flags = dataStream.readVarInt();
        return new AngelScriptDeclarationStub<>(parentStub, this, name, flags);
    }

    @Override
    public void indexStub(AngelScriptDeclarationStub<P> stub, IndexSink sink) {
        AngelScriptStubIndexing.index(stub, sink);
    }
}
