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

import java.util.ArrayList;
import java.util.List;

/**
 * A class or an interface.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptClassDeclaration extends AngelScriptStubNamedElementImpl<AngelScriptDeclarationStub<AngelScriptClassDeclaration>> {
    public AngelScriptClassDeclaration(ASTNode node) {
        super(node);
    }

    public AngelScriptClassDeclaration(AngelScriptDeclarationStub<AngelScriptClassDeclaration> stub, AngelScriptStubElementType<AngelScriptClassDeclaration> type) {
        super(stub, type);
    }

    public boolean isInterface() {
        return getElementType() == AngelScriptElements.INTERFACE_DECLARATION;
    }

    /**
     * {@code struct FData} of Hazelight's Angelscript, a value type.
     */
    public boolean isStruct() {
        AngelScriptDeclarationStub<AngelScriptClassDeclaration> stub = getGreenStub();
        return stub == null ? AngelScriptPsiUtil.hasToken(this, AngelScriptTokens.STRUCT_KEYWORD) : stub.is(AngelScriptDeclarationStub.STRUCT);
    }

    /**
     * {@code : Base, IShape}
     */
    public List<AngelScriptTypeReference> getSuperTypeReferences() {
        PsiElement list = AngelScriptPsiUtil.child(this, AngelScriptElements.SUPER_TYPE_LIST);
        return list == null ? List.of() : AngelScriptPsiUtil.children(list, AngelScriptTypeReference.class);
    }

    /**
     * {@code <T>} of a template class a predefined file declares.
     */
    public List<AngelScriptTemplateParameter> getTemplateParameters() {
        PsiElement list = AngelScriptPsiUtil.child(this, AngelScriptElements.TEMPLATE_PARAMETER_LIST);
        return list == null ? List.of() : AngelScriptPsiUtil.children(list, AngelScriptTemplateParameter.class);
    }

    /**
     * The methods, constructors, fields, virtual properties and funcdefs declared here - not the inherited ones.
     */
    public List<PsiElement> getMembers() {
        List<PsiElement> members = new ArrayList<>();
        for (PsiElement child : stubOrPsiChildren(PsiElement.class)) {
            if (child instanceof AngelScriptVariableDeclaration declaration) {
                members.addAll(declaration.getVariables());
            }
            else if (child instanceof AngelScriptFunctionDeclaration || child instanceof AngelScriptVirtualProperty) {
                members.add(child);
            }
        }
        return members;
    }
}
