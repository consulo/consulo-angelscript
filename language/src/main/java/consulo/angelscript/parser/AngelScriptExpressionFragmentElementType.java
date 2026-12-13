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
package consulo.angelscript.parser;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.ast.ASTNode;
import consulo.language.ast.IFileElementType;
import consulo.language.parser.PsiBuilder;
import consulo.language.parser.PsiBuilderFactory;
import consulo.language.psi.PsiElement;
import consulo.language.version.LanguageVersion;
import org.jspecify.annotations.Nullable;

/**
 * The tree of an expression code fragment - the text of a watch, of an evaluation, of a breakpoint condition: one
 * expression, where a file has declarations.
 *
 * @author VISTALL
 * @since 2026-12-14
 */
public class AngelScriptExpressionFragmentElementType extends IFileElementType {
    public static final AngelScriptExpressionFragmentElementType INSTANCE = new AngelScriptExpressionFragmentElementType();

    private AngelScriptExpressionFragmentElementType() {
        super("ANGELSCRIPT_EXPRESSION_FRAGMENT", AngelScriptLanguage.INSTANCE);
    }

    @Override
    @RequiredReadAction
    protected @Nullable ASTNode doParseContents(ASTNode chameleon, PsiElement psi) {
        LanguageVersion languageVersion = psi.getLanguageVersion();
        PsiBuilder builder = PsiBuilderFactory.getInstance()
            .createBuilder(psi.getProject(), chameleon, null, getLanguage(), languageVersion, chameleon.getChars());
        PsiBuilder.Marker root = builder.mark();
        if (!new AngelScriptParsingContext(builder).getExpressionParsing().parseExpression()) {
            builder.error(AngelScriptLocalize.parserExpectedExpression());
        }
        if (!builder.eof()) {
            PsiBuilder.Marker rest = builder.mark();
            while (!builder.eof()) {
                builder.advanceLexer();
            }
            rest.error(AngelScriptLocalize.parserExpectedEndOfExpression());
        }
        root.done(this);
        return builder.getTreeBuilt().getFirstChildNode();
    }
}
