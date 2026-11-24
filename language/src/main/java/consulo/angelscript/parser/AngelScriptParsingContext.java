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

import consulo.language.parser.PsiBuilder;

/**
 * The builder and the parts of the grammar of one parse, and the count of errors reported, which a speculative
 * parse compares before and after.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptParsingContext {
    private final PsiBuilder myBuilder;
    private final AngelScriptTypeParsing myTypeParsing;
    private final AngelScriptDeclarationParsing myDeclarationParsing;
    private final AngelScriptStatementParsing myStatementParsing;
    private final AngelScriptExpressionParsing myExpressionParsing;

    private int myErrorCount;

    public AngelScriptParsingContext(PsiBuilder builder) {
        myBuilder = builder;
        myTypeParsing = new AngelScriptTypeParsing(this);
        myDeclarationParsing = new AngelScriptDeclarationParsing(this);
        myStatementParsing = new AngelScriptStatementParsing(this);
        myExpressionParsing = new AngelScriptExpressionParsing(this);
    }

    public PsiBuilder getBuilder() {
        return myBuilder;
    }

    public AngelScriptTypeParsing getTypeParsing() {
        return myTypeParsing;
    }

    public AngelScriptDeclarationParsing getDeclarationParsing() {
        return myDeclarationParsing;
    }

    public AngelScriptStatementParsing getStatementParsing() {
        return myStatementParsing;
    }

    public AngelScriptExpressionParsing getExpressionParsing() {
        return myExpressionParsing;
    }

    public int getErrorCount() {
        return myErrorCount;
    }

    void errorReported() {
        myErrorCount++;
    }
}
