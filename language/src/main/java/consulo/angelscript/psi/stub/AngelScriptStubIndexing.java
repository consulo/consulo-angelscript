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

import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.angelscript.psi.stub.index.AngelScriptIndexKeys;
import consulo.language.psi.stub.IStubElementType;
import consulo.language.psi.stub.IndexSink;
import consulo.language.psi.stub.PsiFileStub;
import consulo.language.psi.stub.StubElement;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/**
 * What a stub puts in the indexes: its name as a type or a symbol, and - for a declaration of a file or a
 * namespace - its {@code path#name} key, the same {@link AngelScriptDeclarations} gives a file's declarations.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
final class AngelScriptStubIndexing {
    private static final Set<IStubElementType> TYPES = Set.of(
        AngelScriptStubElements.CLASS_DECLARATION,
        AngelScriptStubElements.INTERFACE_DECLARATION,
        AngelScriptStubElements.ENUM_DECLARATION,
        AngelScriptStubElements.TYPEDEF_DECLARATION,
        AngelScriptStubElements.FUNCDEF_DECLARATION
    );

    private static final Set<IStubElementType> SYMBOLS = Set.of(
        AngelScriptStubElements.FUNCTION_DECLARATION,
        AngelScriptStubElements.IMPORT_DECLARATION,
        AngelScriptStubElements.VARIABLE,
        AngelScriptStubElements.VIRTUAL_PROPERTY,
        AngelScriptStubElements.ENUM_CONSTANT
    );

    private AngelScriptStubIndexing() {
    }

    static void index(AngelScriptDeclarationStub<?> stub, IndexSink sink) {
        IStubElementType type = stub.getStubType();
        String name = stub.getName();
        StubElement<?> parent = stub.getParentStub();
        if (name == null || name.isEmpty() || type == AngelScriptStubElements.VARIABLE_DECLARATION) {
            return;
        }

        if (type == AngelScriptStubElements.NAMESPACE_DECLARATION) {
            // namespace a::b declares a, and b in it
            String path = pathOf(parent);
            for (String segment : name.split("::")) {
                sink.occurrence(AngelScriptIndexKeys.DECLARATION, AngelScriptDeclarations.key(path, segment));
                path = AngelScriptDeclarations.childPath(path, segment);
            }
            return;
        }

        // a forward declaration keeps its stub, but leaves the names to its definition
        boolean forward = stub.is(AngelScriptDeclarationStub.FORWARD);
        if (TYPES.contains(type) && !forward) {
            sink.occurrence(AngelScriptIndexKeys.TYPE_NAME, name);
        }
        else if (SYMBOLS.contains(type) && !forward && !stub.is(AngelScriptDeclarationStub.CONSTRUCTOR | AngelScriptDeclarationStub.DESTRUCTOR)) {
            sink.occurrence(AngelScriptIndexKeys.SYMBOL_NAME, name);
        }

        if (type == AngelScriptStubElements.ENUM_CONSTANT) {
            // Red and Color::Red
            StubElement<?> container = parent == null ? null : parent.getParentStub();
            if (isNamespaceLevel(container) && parent instanceof AngelScriptDeclarationStub<?> enumStub && enumStub.getName() != null) {
                String path = pathOf(container);
                sink.occurrence(AngelScriptIndexKeys.DECLARATION, AngelScriptDeclarations.key(path, name));
                sink.occurrence(AngelScriptIndexKeys.DECLARATION,
                    AngelScriptDeclarations.key(AngelScriptDeclarations.childPath(path, enumStub.getName()), name));
            }
        }
        else if (type == AngelScriptStubElements.VARIABLE) {
            // under its declaration list
            StubElement<?> container = parent == null ? null : parent.getParentStub();
            if (isNamespaceLevel(container)) {
                sink.occurrence(AngelScriptIndexKeys.DECLARATION, AngelScriptDeclarations.key(pathOf(container), name));
            }
        }
        else if (isNamespaceLevel(parent)) {
            sink.occurrence(AngelScriptIndexKeys.DECLARATION, AngelScriptDeclarations.key(pathOf(parent), name));
        }
    }

    private static boolean isNamespaceLevel(@Nullable StubElement<?> container) {
        return container instanceof PsiFileStub || container != null && container.getStubType() == AngelScriptStubElements.NAMESPACE_DECLARATION;
    }

    /**
     * The path of the namespaces from the file down to {@code container}, itself included.
     */
    private static String pathOf(@Nullable StubElement<?> container) {
        String path = "";
        for (StubElement<?> stub = container; stub != null; stub = stub.getParentStub()) {
            if (stub.getStubType() == AngelScriptStubElements.NAMESPACE_DECLARATION && stub instanceof AngelScriptDeclarationStub<?> namespace
                && namespace.getName() != null) {
                path = path.isEmpty() ? namespace.getName() : namespace.getName() + "::" + path;
            }
        }
        return path;
    }
}
