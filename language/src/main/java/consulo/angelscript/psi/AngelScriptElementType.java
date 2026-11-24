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

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.psi.impl.AngelScriptElementImpl;
import consulo.language.ast.ASTNode;
import consulo.language.ast.IElementType;
import consulo.language.ast.IElementTypeAsPsiFactory;
import consulo.language.psi.PsiElement;

import java.util.function.Function;

/**
 * A node of the tree, which builds its own PSI.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptElementType extends IElementType implements IElementTypeAsPsiFactory {
    private final Function<ASTNode, ? extends PsiElement> myFactory;

    public AngelScriptElementType(String debugName) {
        this(debugName, AngelScriptElementImpl::new);
    }

    public AngelScriptElementType(String debugName, Function<ASTNode, ? extends PsiElement> factory) {
        super(debugName, AngelScriptLanguage.INSTANCE);
        myFactory = factory;
    }

    @Override
    public PsiElement createElement(ASTNode node) {
        return myFactory.apply(node);
    }
}
