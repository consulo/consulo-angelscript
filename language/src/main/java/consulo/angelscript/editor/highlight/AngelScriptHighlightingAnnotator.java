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
package consulo.angelscript.editor.highlight;

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.language.editor.annotation.AnnotationHolder;
import consulo.language.editor.annotation.Annotator;
import consulo.language.editor.annotation.HighlightSeverity;
import consulo.language.psi.PsiElement;

/**
 * Colors the words the lexer leaves names and the parser reads as keywords: {@code get} and {@code set} of an
 * accessor, {@code from} of an import, and {@code struct}, {@code event}, {@code delegate} and {@code access} of
 * Hazelight's Angelscript - and the macro of a specifier list, {@code UPROPERTY}.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptHighlightingAnnotator implements Annotator {
    private static final TokenSet PARSER_KEYWORDS = TokenSet.create(
        AngelScriptTokens.GET_KEYWORD,
        AngelScriptTokens.SET_KEYWORD,
        AngelScriptTokens.FROM_KEYWORD,
        AngelScriptTokens.STRUCT_KEYWORD,
        AngelScriptTokens.EVENT_KEYWORD,
        AngelScriptTokens.DELEGATE_KEYWORD,
        AngelScriptTokens.ACCESS_KEYWORD
    );

    @Override
    public void annotate(PsiElement element, AnnotationHolder holder) {
        IElementType type = element.getNode().getElementType();
        if (PARSER_KEYWORDS.contains(type)) {
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION).textAttributes(AngelScriptSyntaxHighlighter.KEYWORD).create();
        }
        else if (type == AngelScriptElements.SPECIFIER_LIST) {
            PsiElement macro = element.getFirstChild();
            if (macro != null) {
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION).range(macro).textAttributes(AngelScriptSyntaxHighlighter.SPECIFIER).create();
            }
        }
    }
}
