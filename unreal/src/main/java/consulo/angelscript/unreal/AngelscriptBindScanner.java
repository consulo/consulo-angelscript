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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Reads the binds of Hazelight's Angelscript, {@code Bind_*.cpp}, whose declarations are AngelScript already:
 * <pre>
 * auto FVector_ = FAngelscriptBinds::ValueClass&lt;FVector&gt;("FVector", Flags);
 * FVector_.Method("FVector opAdd(const FVector&amp; Other) const", ...);
 * FAngelscriptBinds::FNamespace ns("Math");
 * FAngelscriptBinds::BindGlobalFunction("float64 Sqrt(float64 Value)", ...);
 * </pre>
 * A variable is the class it was made of; a namespace holds the global binds after it, to the end of its block.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
final class AngelscriptBindScanner {
    private record Namespace(String name, int depth) {
    }

    /**
     * Words of a bind declaration which only the binder reads.
     */
    private static final Pattern BINDER_WORDS = Pattern.compile("\\b(no_discard|allow_discard|accept_temporary_this|__any_implicit_integer|handle_only|unresolved_object)\\b");

    private final CppTokens myTokens;
    private final Map<String, List<UnrealScriptEntry>> myEntries = new HashMap<>();

    private AngelscriptBindScanner(CharSequence text) {
        myTokens = new CppTokens(text);
    }

    static Map<String, List<UnrealScriptEntry>> scan(CharSequence text) {
        AngelscriptBindScanner scanner = new AngelscriptBindScanner(text);
        scanner.run();
        return scanner.myEntries;
    }

    private void run() {
        Map<String, String> classOfVariable = new HashMap<>();
        Deque<Namespace> namespaces = new ArrayDeque<>();
        int depth = 0;
        for (int i = 0; i < myTokens.size(); i++) {
            if (myTokens.is(i, CPsiTokens.LBRACE)) {
                depth++;
                continue;
            }
            if (myTokens.is(i, CPsiTokens.RBRACE)) {
                depth--;
                while (!namespaces.isEmpty() && namespaces.peek().depth() > depth) {
                    namespaces.pop();
                }
                continue;
            }
            if (!myTokens.isWord(i, "FAngelscriptBinds") || !myTokens.is(i + 1, CPsiTokens.DOUBLE_COLON)) {
                if (myTokens.is(i, CPsiTokens.IDENTIFIER) && myTokens.is(i + 1, CPsiTokens.DOT) && myTokens.is(i + 3, CPsiTokens.LPARENTH)
                    && myTokens.is(i + 4, CPsiTokens.STRING_LITERAL)) {
                    String owner = classOfVariable.get(myTokens.text(i));
                    String bind = myTokens.text(i + 2);
                    if (owner != null && (bind.equals("Method") || bind.equals("Property"))) {
                        add(owner, UnrealScriptEntry.Kind.MEMBER, declaration(literal(i + 4)), myTokens.offset(i + 4));
                    }
                }
                continue;
            }

            String call = myTokens.text(i + 2);
            if (call.equals("ValueClass") || call.equals("ReferenceClass") || call.equals("ExistingClass")) {
                int open = i + 3;
                if (myTokens.is(open, CPsiTokens.LT)) {
                    open = myTokens.skipBalanced(open);
                }
                if (!myTokens.is(open, CPsiTokens.LPARENTH) || !myTokens.is(open + 1, CPsiTokens.STRING_LITERAL)) {
                    continue;
                }
                String declared = unquote(myTokens.text(open + 1));
                String name = baseName(declared);
                // the variable it is assigned to: auto FVector_ = ..., or FAngelscriptBinds Binds = ...
                if (myTokens.is(i - 1, CPsiTokens.EQ) && myTokens.is(i - 2, CPsiTokens.IDENTIFIER)) {
                    classOfVariable.put(myTokens.text(i - 2), name);
                }
                if (!call.equals("ExistingClass")) {
                    add(name, UnrealScriptEntry.Kind.TYPE, "class " + declared, myTokens.offset(open + 1));
                }
            }
            else if (call.equals("FNamespace") && myTokens.is(i + 4, CPsiTokens.LPARENTH)) {
                namespaces.push(new Namespace(namespaceName(i + 4), depth));
            }
            else if ((call.equals("BindGlobalFunction") || call.equals("BindGlobalVariable") || call.equals("BindGlobalGenericFunction"))
                && myTokens.is(i + 3, CPsiTokens.LPARENTH) && myTokens.is(i + 4, CPsiTokens.STRING_LITERAL)) {
                String declaration = declaration(literal(i + 4));
                int offset = myTokens.offset(i + 4);
                if (!namespaces.isEmpty()) {
                    String namespace = namespaces.peek().name();
                    if (!namespace.isEmpty()) {
                        add(namespace, UnrealScriptEntry.Kind.NAMESPACE_MEMBER, declaration, offset);
                    }
                }
                else {
                    String name = declaredName(declaration);
                    if (!name.isEmpty()) {
                        add(name, UnrealScriptEntry.Kind.GLOBAL, declaration, offset);
                    }
                }
            }
        }
    }

    /**
     * The name of {@code FNamespace ns(...)} with its {@code (} at {@code open}: the first string in it - of
     * {@code ns(Setting ? "Math" : "FMath")}, the default one. Empty for a name made at run time, {@code ns(ClassName)}.
     */
    private String namespaceName(int open) {
        int close = myTokens.skipBalanced(open);
        for (int i = open + 1; i < close; i++) {
            if (myTokens.is(i, CPsiTokens.STRING_LITERAL)) {
                return unquote(myTokens.text(i));
            }
        }
        return "";
    }

    /**
     * The string at {@code index} with the literals right after it: C++ joins {@code "a" "b"}.
     */
    private String literal(int index) {
        StringBuilder text = new StringBuilder();
        for (int i = index; myTokens.is(i, CPsiTokens.STRING_LITERAL); i++) {
            text.append(unquote(myTokens.text(i)));
        }
        return text.toString();
    }

    private void add(String key, UnrealScriptEntry.Kind kind, String text, int offset) {
        myEntries.computeIfAbsent(key, it -> new ArrayList<>()).add(new UnrealScriptEntry(kind, text, offset));
    }

    /**
     * {@code TArray} of {@code TArray<class T>}.
     */
    private static String baseName(String declared) {
        int template = declared.indexOf('<');
        return (template < 0 ? declared : declared.substring(0, template)).trim();
    }

    private static String declaration(String declared) {
        String text = BINDER_WORDS.matcher(declared).replaceAll("").trim().replaceAll("\\s+", " ");
        return text.endsWith(";") ? text : text + ";";
    }

    /**
     * The name a global declaration declares: before its {@code (}, or its last word.
     */
    static String declaredName(String declaration) {
        int open = declaration.indexOf('(');
        String head = (open < 0 ? declaration.replace(";", "") : declaration.substring(0, open)).trim();
        int space = Math.max(head.lastIndexOf(' '), Math.max(head.lastIndexOf('&'), head.lastIndexOf('@')));
        return head.substring(space + 1);
    }

    private static String unquote(String text) {
        String inner = text.length() >= 2 && text.endsWith("\"") && text.indexOf('"') < text.length() - 1
            ? text.substring(text.indexOf('"') + 1, text.length() - 1)
            : text;
        return inner.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
