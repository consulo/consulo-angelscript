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
import consulo.angelscript.psi.impl.AngelScriptElementImpl;
import consulo.language.ast.ASTNode;
import org.jspecify.annotations.Nullable;

/**
 * {@code const array<int>[]@}
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptType extends AngelScriptElementImpl {
    public AngelScriptType(ASTNode node) {
        super(node);
    }

    /**
     * The name of the type, or null for a built-in one - {@code int} - or {@code ?}.
     */
    public @Nullable AngelScriptTypeReference getTypeReference() {
        return AngelScriptPsiUtil.child(this, AngelScriptTypeReference.class);
    }

    /**
     * {@code auto}, whose type the initializer of its variable tells.
     */
    public boolean isAuto() {
        return AngelScriptPsiUtil.hasToken(this, AngelScriptTokens.AUTO_KEYWORD);
    }

    /**
     * {@code int[]}: the type is an array of what comes before.
     */
    public boolean isArray() {
        return AngelScriptPsiUtil.hasToken(this, AngelScriptTokens.LBRACKET);
    }
}
