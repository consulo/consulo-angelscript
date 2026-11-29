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
import consulo.language.ast.IElementType;
import consulo.language.impl.psi.PsiFileImpl;
import consulo.language.impl.psi.stub.StubBasedPsiElementBase;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.StubElement;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptPsiUtil {
    private AngelScriptPsiUtil() {
    }

    /**
     * Whether the modifier list of {@code declaration} holds {@code modifier} - {@code shared}, {@code private}.
     */
    public static boolean hasModifier(PsiElement declaration, IElementType modifier) {
        for (PsiElement child = declaration.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNode().getElementType() == AngelScriptElements.MODIFIER_LIST) {
                return child.getNode().findChildByType(modifier) != null;
            }
        }
        return false;
    }

    /**
     * Whether a direct child of {@code element} is the token {@code type}.
     */
    public static boolean hasToken(PsiElement element, IElementType type) {
        return element.getNode().findChildByType(type) != null;
    }

    /**
     * The last identifier among the direct children of {@code element}.
     */
    public static @Nullable PsiElement lastIdentifier(PsiElement element) {
        PsiElement last = null;
        for (PsiElement child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNode().getElementType() == AngelScriptTokens.IDENTIFIER) {
                last = child;
            }
        }
        return last;
    }

    /**
     * The texts of the identifiers among the direct children of {@code element}, in order.
     */
    public static List<String> identifiers(PsiElement element) {
        List<String> result = new ArrayList<>();
        for (PsiElement child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNode().getElementType() == AngelScriptTokens.IDENTIFIER) {
                result.add(child.getText());
            }
        }
        return result;
    }

    /**
     * The first direct child of {@code element} of class {@code type}.
     */
    public static <T extends PsiElement> @Nullable T child(PsiElement element, Class<T> type) {
        for (PsiElement child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
        }
        return null;
    }

    /**
     * The direct children of {@code element} of class {@code type}, in order.
     */
    public static <T extends PsiElement> List<T> children(PsiElement element, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (PsiElement child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (type.isInstance(child)) {
                result.add(type.cast(child));
            }
        }
        return result;
    }

    /**
     * The children of a file, a namespace, a class or an enum of class {@code type}: from its stubs while it has no
     * tree, which an index lookup does not load.
     */
    public static <T extends PsiElement> List<T> declarationChildren(PsiElement container, Class<T> type) {
        StubElement<?> stub = null;
        if (container instanceof StubBasedPsiElementBase<?> stubBased) {
            stub = stubBased.getGreenStub();
        }
        else if (container instanceof PsiFileImpl file) {
            // the stub tree of the index, while the file has no tree
            stub = file.getStub();
        }
        if (stub == null) {
            return children(container, type);
        }

        List<T> result = new ArrayList<>();
        for (StubElement<?> child : stub.getChildrenStubs()) {
            PsiElement psi = child.getPsi();
            if (type.isInstance(psi)) {
                result.add(type.cast(psi));
            }
        }
        return result;
    }

    /**
     * The direct child of {@code element} of node type {@code type}.
     */
    public static @Nullable PsiElement child(PsiElement element, IElementType type) {
        for (PsiElement child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNode().getElementType() == type) {
                return child;
            }
        }
        return null;
    }
}
