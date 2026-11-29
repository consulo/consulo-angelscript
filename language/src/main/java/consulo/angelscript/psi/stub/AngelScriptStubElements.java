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

import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptEnumConstant;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptNamespaceDeclaration;
import consulo.angelscript.psi.AngelScriptTypedefDeclaration;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVariableDeclaration;
import consulo.angelscript.psi.AngelScriptVirtualProperty;

/**
 * The file and the declarations with stubs - every public field here is registered by
 * {@link AngelScriptStubElementsHolder}. The flags of every stub are those of {@link AngelScriptDeclarationFlags}.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public interface AngelScriptStubElements {
    AngelScriptFileStubElementType FILE = new AngelScriptFileStubElementType();

    AngelScriptStubElementType<AngelScriptNamespaceDeclaration> NAMESPACE_DECLARATION = new AngelScriptStubElementType<>(
        "NAMESPACE_DECLARATION", AngelScriptNamespaceDeclaration::new, AngelScriptNamespaceDeclaration::new, AngelScriptDeclarationFlags::compute,
        it -> String.join("::", it.getSegments()));

    AngelScriptStubElementType<AngelScriptClassDeclaration> CLASS_DECLARATION = new AngelScriptStubElementType<>(
        "CLASS_DECLARATION", AngelScriptClassDeclaration::new, AngelScriptClassDeclaration::new,
        AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptClassDeclaration> INTERFACE_DECLARATION = new AngelScriptStubElementType<>(
        "INTERFACE_DECLARATION", AngelScriptClassDeclaration::new, AngelScriptClassDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptEnumDeclaration> ENUM_DECLARATION = new AngelScriptStubElementType<>(
        "ENUM_DECLARATION", AngelScriptEnumDeclaration::new, AngelScriptEnumDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptEnumConstant> ENUM_CONSTANT = new AngelScriptStubElementType<>(
        "ENUM_CONSTANT", AngelScriptEnumConstant::new, AngelScriptEnumConstant::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptFunctionDeclaration> FUNCTION_DECLARATION = new AngelScriptStubElementType<>(
        "FUNCTION_DECLARATION", AngelScriptFunctionDeclaration::new, AngelScriptFunctionDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptFunctionDeclaration> FUNCDEF_DECLARATION = new AngelScriptStubElementType<>(
        "FUNCDEF_DECLARATION", AngelScriptFunctionDeclaration::new, AngelScriptFunctionDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptFunctionDeclaration> IMPORT_DECLARATION = new AngelScriptStubElementType<>(
        "IMPORT_DECLARATION", AngelScriptFunctionDeclaration::new, AngelScriptFunctionDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptTypedefDeclaration> TYPEDEF_DECLARATION = new AngelScriptStubElementType<>(
        "TYPEDEF_DECLARATION", AngelScriptTypedefDeclaration::new, AngelScriptTypedefDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptVariableDeclaration> VARIABLE_DECLARATION = new AngelScriptStubElementType<>(
        "VARIABLE_DECLARATION", AngelScriptVariableDeclaration::new, AngelScriptVariableDeclaration::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptVariable> VARIABLE = new AngelScriptStubElementType<>(
        "VARIABLE", AngelScriptVariable::new, AngelScriptVariable::new, AngelScriptDeclarationFlags::compute);

    AngelScriptStubElementType<AngelScriptVirtualProperty> VIRTUAL_PROPERTY = new AngelScriptStubElementType<>(
        "VIRTUAL_PROPERTY", AngelScriptVirtualProperty::new, AngelScriptVirtualProperty::new, AngelScriptDeclarationFlags::compute);
}
