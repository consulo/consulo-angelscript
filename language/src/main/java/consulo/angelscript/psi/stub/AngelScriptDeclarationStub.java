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

import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.IStubElementType;
import consulo.language.psi.stub.StubBase;
import consulo.language.psi.stub.StubElement;
import org.jspecify.annotations.Nullable;

/**
 * The stub of a declaration: its name - {@code a::b} for a namespace, none for a variable declaration list - and its
 * flags.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public class AngelScriptDeclarationStub<P extends PsiElement> extends StubBase<P> {
    /**
     * {@code struct FData} of Hazelight's Angelscript.
     */
    public static final int STRUCT = 1;
    public static final int CONSTRUCTOR = 1 << 1;
    public static final int DESTRUCTOR = 1 << 2;
    /**
     * {@code private} - with {@link #PROTECTED} the two bits of the access; neither is public, or no member.
     */
    public static final int PRIVATE = 1 << 3;
    public static final int PROTECTED = 1 << 4;
    /**
     * What cannot change: a const variable, a const method, a final class or method.
     */
    public static final int CONSTANT = 1 << 5;
    /**
     * What only names a declaration made elsewhere - {@code class A;}, an {@code external} one, an {@code import} -
     * which the name indexes leave out, so Go to Class lands on the definition.
     */
    public static final int FORWARD = 1 << 6;

    private final @Nullable String myName;
    private final int myFlags;

    public AngelScriptDeclarationStub(@Nullable StubElement parent, IStubElementType elementType, @Nullable String name, int flags) {
        super(parent, elementType);
        myName = name;
        myFlags = flags;
    }

    public @Nullable String getName() {
        return myName;
    }

    public int getFlags() {
        return myFlags;
    }

    public boolean is(int flag) {
        return (myFlags & flag) != 0;
    }
}
