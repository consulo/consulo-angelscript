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
package consulo.angelscript.psi.impl;

import consulo.language.ast.ASTNode;
import consulo.language.impl.psi.ASTWrapperPsiElement;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptElementImpl extends ASTWrapperPsiElement {
    public AngelScriptElementImpl(ASTNode node) {
        super(node);
    }

    /**
     * The node type alone, so a tree dump does not change when a node gets a PSI class of its own.
     */
    @Override
    public String toString() {
        return getNode().getElementType().toString();
    }
}
