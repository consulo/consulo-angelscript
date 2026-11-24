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
package consulo.angelscript.editor.findUsage;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.lexer.AngelScriptLexer;
import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptEnumConstant;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptNamespaceDeclaration;
import consulo.angelscript.psi.AngelScriptParameter;
import consulo.angelscript.psi.AngelScriptTemplateParameter;
import consulo.angelscript.psi.AngelScriptTypedefDeclaration;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.angelscript.psi.impl.AngelScriptNamedElementImpl;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.ast.TokenSet;
import consulo.language.cacheBuilder.DefaultWordsScanner;
import consulo.language.cacheBuilder.WordsScanner;
import consulo.language.findUsage.FindUsagesProvider;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import org.jspecify.annotations.Nullable;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptFindUsagesProvider implements FindUsagesProvider {
    @Override
    public @Nullable WordsScanner getWordsScanner() {
        return new DefaultWordsScanner(new AngelScriptLexer(), TokenSet.create(AngelScriptTokens.IDENTIFIER), AngelScriptTokens.COMMENTS,
            AngelScriptTokens.STRINGS);
    }

    @Override
    public boolean canFindUsagesFor(PsiElement element) {
        return element instanceof AngelScriptNamedElementImpl named && named.getNameIdentifier() != null;
    }

    @Override
    public String getType(PsiElement element) {
        return kindOf(element).get();
    }

    private static LocalizeValue kindOf(PsiElement element) {
        boolean member = PsiTreeUtil.getParentOfType(element, AngelScriptClassDeclaration.class) != null;
        if (element instanceof AngelScriptClassDeclaration classDeclaration) {
            return classDeclaration.isInterface() ? AngelScriptLocalize.kindInterface() : AngelScriptLocalize.kindClass();
        }
        if (element instanceof AngelScriptEnumDeclaration) {
            return AngelScriptLocalize.kindEnum();
        }
        if (element instanceof AngelScriptEnumConstant) {
            return AngelScriptLocalize.kindEnumConstant();
        }
        if (element instanceof AngelScriptNamespaceDeclaration) {
            return AngelScriptLocalize.kindNamespace();
        }
        if (element instanceof AngelScriptTypedefDeclaration) {
            return AngelScriptLocalize.kindTypedef();
        }
        if (element instanceof AngelScriptTemplateParameter) {
            return AngelScriptLocalize.kindTemplateParameter();
        }
        if (element instanceof AngelScriptFunctionDeclaration function) {
            if (function.isFuncdef()) {
                return AngelScriptLocalize.kindFuncdef();
            }
            return member ? AngelScriptLocalize.kindMethod() : AngelScriptLocalize.kindFunction();
        }
        if (element instanceof AngelScriptVirtualProperty) {
            return AngelScriptLocalize.kindProperty();
        }
        if (element instanceof AngelScriptParameter) {
            return AngelScriptLocalize.kindParameter();
        }
        if (element instanceof AngelScriptVariable) {
            if (PsiTreeUtil.getParentOfType(element, AngelScriptFunctionDeclaration.class) != null) {
                return AngelScriptLocalize.kindLocalVariable();
            }
            return member ? AngelScriptLocalize.kindField() : AngelScriptLocalize.kindGlobalVariable();
        }
        return LocalizeValue.empty();
    }

    @Override
    public String getDescriptiveName(PsiElement element) {
        String name = element instanceof PsiNamedElement named ? named.getName() : null;
        return name == null ? "" : name;
    }

    @Override
    public String getNodeText(PsiElement element, boolean useFullName) {
        return getDescriptiveName(element);
    }

    @Override
    public Language getLanguage() {
        return AngelScriptLanguage.INSTANCE;
    }
}
