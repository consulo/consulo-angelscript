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
package consulo.angelscript.psi.resolve;

import consulo.angelscript.psi.AngelScriptType;
import consulo.language.psi.PsiElement;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The type of an expression: the declaration of a class, an enum or a funcdef, and the template arguments it is
 * given - {@code int} of {@code array<int>} - which stand for the template parameters of its members. {@code context}
 * is the type the arguments are written in: {@code T} of {@code TArrayIterator<T>}, which {@code Iterator()} of
 * {@code TArray<int>} returns, means the {@code int} of that array.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public record AngelScriptResolvedType(PsiElement declaration, List<AngelScriptType> arguments, @Nullable AngelScriptResolvedType context) {
    public AngelScriptResolvedType(PsiElement declaration, List<AngelScriptType> arguments) {
        this(declaration, arguments, null);
    }
}
