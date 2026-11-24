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
package consulo.angelscript.editor;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.BracePair;
import consulo.language.Language;
import consulo.language.PairedBraceMatcher;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptBraceMatcher implements PairedBraceMatcher {
    private static final BracePair[] PAIRS = {
        new BracePair(AngelScriptTokens.LPARENTH, AngelScriptTokens.RPARENTH, false),
        new BracePair(AngelScriptTokens.LBRACKET, AngelScriptTokens.RBRACKET, false),
        new BracePair(AngelScriptTokens.LBRACE, AngelScriptTokens.RBRACE, true),
    };

    @Override
    public BracePair[] getPairs() {
        return PAIRS;
    }

    @Override
    public Language getLanguage() {
        return AngelScriptLanguage.INSTANCE;
    }
}
