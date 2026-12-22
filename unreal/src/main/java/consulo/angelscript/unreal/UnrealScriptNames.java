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
     * {@code BlueprintLibraryNamespacePrefixesToStrip}.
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
     * {@code System} of {@code UKismetSystemLibrary}, {@code Gameplay} of {@code UGameplayStatics},
     * {@code UGameUserSettings} of {@code UGameUserSettings} - as {@code GetScriptNamespaceForClass}: a prefix and a
     * suffix are stripped, and the {@code U} only when a suffix was but no prefix.
     */
    static String namespaceOf(String className) {
        return namespaceOf(className, false);
    }

    /**
     * The namespace of the {@code ScriptName} of a class, which keeps its {@code U}.
     */
    static String namespaceOfScriptName(String scriptName) {
        return namespaceOf(scriptName, true);
    }

    private static String namespaceOf(String className, boolean scriptName) {
        String name = className;
        boolean foundPrefix = false;
        for (String prefix : NAMESPACE_PREFIXES) {
            if (name.startsWith(prefix) && name.length() > prefix.length()) {
                name = name.substring(prefix.length());
                foundPrefix = true;
                break;
            }
        }
        boolean foundSuffix = false;
        for (String suffix : NAMESPACE_SUFFIXES) {
            if (name.endsWith(suffix) && name.length() > suffix.length()) {
                name = name.substring(0, name.length() - suffix.length());
                foundSuffix = true;
                break;
            }
        }
        if (!scriptName && !foundPrefix && foundSuffix && name.startsWith("U")) {
            name = name.substring(1);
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
            // ECollisionEnabled::Type, the enum of an old namespace enum, is ECollisionEnabled
            if (token.type() == CPsiTokens.DOUBLE_COLON && i + 1 < tokens.size() && tokens.get(i + 1).text().equals("Type")) {
                i++;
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
