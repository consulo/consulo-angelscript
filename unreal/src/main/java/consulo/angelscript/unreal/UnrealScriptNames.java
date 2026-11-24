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
package consulo.angelscript.unreal;

import consulo.cpp.lang.psi.CPsiTokens;

import java.util.List;
import java.util.Set;

/**
 * How Hazelight's Angelscript names what Unreal Engine reflects, by the defaults of its settings: a C++ type in
 * script, and the namespace of the static functions of a class.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
final class UnrealScriptNames {
    /**
     * {@code BlueprintLibraryNamespacePrefixesToStrip}; a class matching none loses its {@code U}.
     */
    private static final List<String> NAMESPACE_PREFIXES = List.of("UKismet", "UBlueprint");

    /**
     * {@code BlueprintLibraryNamespaceSuffixesToStrip}, the longest first.
     */
    private static final List<String> NAMESPACE_SUFFIXES = List.of("BlueprintFunctionLibrary", "BlueprintLibrary", "FunctionLibrary", "Library",
        "Statics");

    /**
     * Words of C++ declarations which do not belong to a type.
     */
    private static final Set<String> SPECIFIERS = Set.of("class", "struct", "enum", "typename", "virtual", "static", "inline", "FORCEINLINE",
        "FORCENOINLINE", "explicit", "mutable", "constexpr");

    private UnrealScriptNames() {
    }

    /**
     * {@code System} of {@code UKismetSystemLibrary}, {@code Gameplay} of {@code UGameplayStatics}.
     */
    static String namespaceOf(String className) {
        String name = className;
        boolean stripped = false;
        for (String prefix : NAMESPACE_PREFIXES) {
            if (name.startsWith(prefix) && name.length() > prefix.length()) {
                name = name.substring(prefix.length());
                stripped = true;
                break;
            }
        }
        if (!stripped && name.length() > 1 && name.charAt(0) == 'U' && Character.isUpperCase(name.charAt(1))) {
            name = name.substring(1);
        }
        for (String suffix : NAMESPACE_SUFFIXES) {
            if (name.endsWith(suffix) && name.length() > suffix.length()) {
                return name.substring(0, name.length() - suffix.length());
            }
        }
        return name;
    }

    /**
     * Whether a word is a macro of an export or a deprecation in front of a declaration, {@code ENGINE_API}.
     */
    static boolean isDecoration(String word) {
        return word.endsWith("_API") || SPECIFIERS.contains(word);
    }

    /**
     * The script form of a C++ type: an object pointer is the object - {@code AActor*} and {@code TObjectPtr<AActor>}
     * are {@code AActor} - {@code float} is {@code float32} and {@code double} {@code float64}, as the
     * {@code float} of script is the double of C++.
     */
    static String scriptType(List<CppTokens.Token> tokens) {
        StringBuilder text = new StringBuilder();
        // a const after the type, FBox const& - or after the pointer, AActor* const - is the const before it
        boolean constType = false;
        for (CppTokens.Token token : tokens) {
            if (token.type() == CPsiTokens.CONST_KEYWORD) {
                constType = true;
            }
        }
        if (constType) {
            text.append("const");
        }
        for (int i = 0; i < tokens.size(); i++) {
            CppTokens.Token token = tokens.get(i);
            String word = token.text();
            if (token.type() == CPsiTokens.ASTERISK || token.type() == CPsiTokens.CONST_KEYWORD || SPECIFIERS.contains(word)
                || word.endsWith("_API")) {
                continue;
            }
            // TObjectPtr<X> and TEnumAsByte<X> are X
            if ((word.equals("TObjectPtr") || word.equals("TEnumAsByte")) && i + 1 < tokens.size() && tokens.get(i + 1).type() == CPsiTokens.LT) {
                int depth = 0;
                int end = i + 1;
                for (; end < tokens.size(); end++) {
                    if (tokens.get(end).type() == CPsiTokens.LT) {
                        depth++;
                    }
                    else if (tokens.get(end).type() == CPsiTokens.GT && --depth == 0) {
                        break;
                    }
                }
                append(text, scriptType(tokens.subList(i + 2, Math.min(end, tokens.size()))));
                i = end;
                continue;
            }
            if (word.equals("float")) {
                word = "float32";
            }
            else if (word.equals("double")) {
                word = "float64";
            }
            else if (word.equals("unsigned") && i + 1 < tokens.size() && tokens.get(i + 1).text().equals("int")) {
                word = "uint32";
                i++;
            }
            append(text, word);
        }
        // TObjectPtr<const UFoo> under a const has its const already
        return text.toString().replace("const const ", "const ");
    }

    private static void append(StringBuilder text, String word) {
        if (word.isEmpty()) {
            return;
        }
        char last = text.isEmpty() ? ' ' : text.charAt(text.length() - 1);
        char first = word.charAt(0);
        boolean glue = last == '<' || last == ':' || first == '<' || first == '>' || first == ',' || first == '&' || first == ':' || last == ' ';
        if (!glue) {
            text.append(' ');
        }
        text.append(word);
        if (first == ',') {
            text.append(' ');
        }
    }
}
