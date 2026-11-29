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
import consulo.angelscript.lexer.AngelScriptLexer;
import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.stub.AngelScriptStubElements;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.ast.IElementTypeAsPsiFactory;
import consulo.language.ast.IFileElementType;
import consulo.language.ast.TokenSet;
import consulo.language.file.FileViewProvider;
import consulo.language.lexer.Lexer;
import consulo.language.parser.ParserDefinition;
import consulo.language.parser.PsiParser;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.util.LanguageUtil;
import consulo.language.version.LanguageVersion;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptParserDefinition implements ParserDefinition {
    public static final IFileElementType FILE = AngelScriptStubElements.FILE;

    @Override
    public Language getLanguage() {
        return AngelScriptLanguage.INSTANCE;
    }

    @Override
    public Lexer createLexer(LanguageVersion languageVersion) {
        return new AngelScriptLexer();
    }

    @Override
    public PsiParser createParser(LanguageVersion languageVersion) {
        return new AngelScriptParser();
    }

    @Override
    public IFileElementType getFileNodeType() {
        return FILE;
    }

    @Override
    public TokenSet getCommentTokens(LanguageVersion languageVersion) {
        return AngelScriptTokens.COMMENTS;
    }

    @Override
    public TokenSet getStringLiteralElements(LanguageVersion languageVersion) {
        return AngelScriptTokens.STRINGS;
    }

    @Override
    public PsiElement createElement(ASTNode node) {
        if (node.getElementType() instanceof IElementTypeAsPsiFactory factory) {
            return factory.createElement(node);
        }
        throw new IllegalArgumentException("Unknown element type: " + node.getElementType());
    }

    @Override
    public PsiFile createFile(FileViewProvider viewProvider) {
        return new AngelScriptFile(viewProvider);
    }

    @Override
    public SpaceRequirements spaceExistenceTypeBetweenTokens(ASTNode left, ASTNode right) {
        return LanguageUtil.canStickTokensTogetherByLexer(left, right, new AngelScriptLexer());
    }
}
