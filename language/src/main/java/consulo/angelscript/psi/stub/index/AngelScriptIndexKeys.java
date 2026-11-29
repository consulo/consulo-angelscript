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
package consulo.angelscript.psi.stub.index;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.stub.StubIndexKey;

/**
 * @author VISTALL
 * @since 2026-11-28
 */
public interface AngelScriptIndexKeys {
    /**
     * Classes, interfaces, structs, enums, typedefs and funcdefs by name.
     */
    StubIndexKey<String, PsiNamedElement> TYPE_NAME = StubIndexKey.createIndexKey("angelscript.type.name");

    /**
     * Functions, methods, variables, fields, properties and enum constants by name - no locals.
     */
    StubIndexKey<String, PsiNamedElement> SYMBOL_NAME = StubIndexKey.createIndexKey("angelscript.symbol.name");

    /**
     * The declarations of files and namespaces by {@code path#name} - see
     * {@link consulo.angelscript.psi.resolve.AngelScriptDeclarations#key(String, String)}; an enum constant is under
     * its namespace and under its enum, a namespace {@code a::b} under {@code #a} and {@code a#b}.
     */
    StubIndexKey<String, PsiElement> DECLARATION = StubIndexKey.createIndexKey("angelscript.declaration");
}
