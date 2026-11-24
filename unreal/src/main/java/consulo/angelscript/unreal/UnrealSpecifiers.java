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
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * The specifiers of a {@code UCLASS(...)}, {@code UFUNCTION(...)} or {@code UPROPERTY(...)}: the flags,
 * {@code BlueprintCallable}, and the values, {@code Category = "Transformation"} - those of {@code meta = (...)} with
 * them.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
final class UnrealSpecifiers {
    private final Set<String> myFlags = new HashSet<>();
    private final Map<String, String> myValues = new HashMap<>();

    /**
     * Reads the list whose {@code (} is at {@code open}; {@link #end} is the index after its {@code )}.
     */
    static UnrealSpecifiers read(CppTokens tokens, int open, int[] end) {
        UnrealSpecifiers specifiers = new UnrealSpecifiers();
        int close = tokens.skipBalanced(open) - 1;
        specifiers.readList(tokens, open + 1, close);
        end[0] = close + 1;
        return specifiers;
    }

    private void readList(CppTokens tokens, int from, int to) {
        int i = from;
        while (i < to) {
            if (!tokens.is(i, CPsiTokens.IDENTIFIER) && tokens.get(i) != null && !Character.isLetter(tokens.text(i).charAt(0))) {
                i++;
                continue;
            }
            String key = tokens.text(i);
            if (tokens.is(i + 1, CPsiTokens.EQ)) {
                if (tokens.is(i + 2, CPsiTokens.LPARENTH)) {
                    // meta = (ScriptName = "X", ...)
                    int close = tokens.skipBalanced(i + 2) - 1;
                    readList(tokens, i + 3, close);
                    i = close + 1;
                    continue;
                }
                myValues.put(key, unquote(tokens.text(i + 2)));
                i += 3;
                continue;
            }
            myFlags.add(key);
            i++;
        }
    }

    private static String unquote(String text) {
        if (text.length() >= 2 && text.charAt(0) == '"' && text.charAt(text.length() - 1) == '"') {
            return text.substring(1, text.length() - 1);
        }
        return text;
    }

    boolean has(String name) {
        return myFlags.contains(name) || myValues.containsKey(name);
    }

    @Nullable String value(String name) {
        return myValues.get(name);
    }
}
