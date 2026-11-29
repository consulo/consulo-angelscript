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

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVariableDeclaration;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.language.psi.PsiElement;

/**
 * The flags of a declaration, read from its tree: what its stub holds, and what an element without a stub - its
 * tree loaded - answers alike, so the two never disagree.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public final class AngelScriptDeclarationFlags {
    private AngelScriptDeclarationFlags() {
    }

    public static int compute(PsiElement element) {
        if (element instanceof AngelScriptVariable variable) {
            // a variable has the access and the const of its declaration
            PsiElement declaration = variable.getParent();
            return declaration instanceof AngelScriptVariableDeclaration ? compute(declaration) : 0;
        }

        int flags = access(element);
        if (element instanceof AngelScriptClassDeclaration classDeclaration) {
            if (classDeclaration.isStruct()) {
                flags |= AngelScriptDeclarationStub.STRUCT;
            }
            if (AngelScriptPsiUtil.hasModifier(element, AngelScriptTokens.FINAL_KEYWORD)) {
                flags |= AngelScriptDeclarationStub.CONSTANT;
            }
            if (!AngelScriptPsiUtil.hasToken(element, AngelScriptTokens.LBRACE) || isExternal(element)) {
                flags |= AngelScriptDeclarationStub.FORWARD;
            }
        }
        else if (element instanceof AngelScriptEnumDeclaration) {
            if (!AngelScriptPsiUtil.hasToken(element, AngelScriptTokens.LBRACE) || isExternal(element)) {
                flags |= AngelScriptDeclarationStub.FORWARD;
            }
        }
        else if (element instanceof AngelScriptFunctionDeclaration function) {
            if (function.isFuncdef()) {
                if (isExternal(element)) {
                    flags |= AngelScriptDeclarationStub.FORWARD;
                }
                return flags;
            }
            if (AngelScriptPsiUtil.hasToken(element, AngelScriptTokens.TILDE)) {
                flags |= AngelScriptDeclarationStub.DESTRUCTOR;
            }
            else if (function.getReturnType() == null) {
                flags |= AngelScriptDeclarationStub.CONSTRUCTOR;
            }
            // float Area() const, or final after the parameters or in front
            if (AngelScriptPsiUtil.hasToken(element, AngelScriptTokens.CONST_KEYWORD) || AngelScriptPsiUtil.hasToken(element, AngelScriptTokens.FINAL_KEYWORD)
                || AngelScriptPsiUtil.hasModifier(element, AngelScriptTokens.FINAL_KEYWORD)) {
                flags |= AngelScriptDeclarationStub.CONSTANT;
            }
            if (function.isImport() || isExternal(element)) {
                flags |= AngelScriptDeclarationStub.FORWARD;
            }
        }
        else if (element instanceof AngelScriptVariableDeclaration) {
            if (AngelScriptPsiUtil.hasModifier(element, AngelScriptTokens.CONST_KEYWORD) || isConstType(element)) {
                flags |= AngelScriptDeclarationStub.CONSTANT;
            }
            if (isExternal(element)) {
                flags |= AngelScriptDeclarationStub.FORWARD;
            }
        }
        else if (element instanceof AngelScriptVirtualProperty && isExternal(element)) {
            flags |= AngelScriptDeclarationStub.FORWARD;
        }
        return flags;
    }

    private static int access(PsiElement element) {
        if (AngelScriptPsiUtil.hasModifier(element, AngelScriptTokens.PRIVATE_KEYWORD)) {
            return AngelScriptDeclarationStub.PRIVATE;
        }
        if (AngelScriptPsiUtil.hasModifier(element, AngelScriptTokens.PROTECTED_KEYWORD)) {
            return AngelScriptDeclarationStub.PROTECTED;
        }
        return 0;
    }

    private static boolean isExternal(PsiElement element) {
        return AngelScriptPsiUtil.hasModifier(element, AngelScriptTokens.EXTERNAL_KEYWORD);
    }

    /**
     * {@code const int Max = 10;}: the const of the type.
     */
    private static boolean isConstType(PsiElement declaration) {
        PsiElement type = AngelScriptPsiUtil.child(declaration, AngelScriptElements.TYPE);
        PsiElement first = type == null ? null : type.getFirstChild();
        return first != null && first.getNode().getElementType() == AngelScriptTokens.CONST_KEYWORD;
    }
}
