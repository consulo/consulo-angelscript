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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads what a C++ header reflects to Unreal Engine - as UnrealHeaderTool does, from the text alone - in the shape
 * Hazelight's Angelscript binds it:
 * <ul>
 * <li>a {@code UCLASS} or a {@code USTRUCT} is a type of its name, with its first base;</li>
 * <li>a {@code UFUNCTION} is a method under its {@code ScriptName}; a static one a function of the namespace of its
 * class - or, in a {@code ScriptMixin} library, a method of the type its first parameter is; a Blueprint event loses
 * its {@code Receive}, as {@code ReceiveBeginPlay} is overridden as {@code BeginPlay}; {@code NotInAngelscript} and
 * {@code BlueprintInternalUseOnly} are left out, and the world context parameter is hidden;</li>
 * <li>a {@code UPROPERTY} is a property;</li>
 * <li>a {@code UENUM} is an enum, without its {@code Hidden} constants.</li>
 * </ul>
 *
 * @author VISTALL
 * @since 2026-11-22
 */
final class UnrealHeaderScanner {
    private record TypeContext(String name, int bodyDepth, UnrealSpecifiers specifiers) {
    }

    private static final Set<String> EVENT_FLAGS = Set.of("BlueprintImplementableEvent", "BlueprintNativeEvent");

    private final CppTokens myTokens;
    private final Map<String, List<UnrealScriptEntry>> myEntries = new HashMap<>();

    private UnrealHeaderScanner(CharSequence text) {
        myTokens = new CppTokens(text);
    }

    /**
     * The entries of {@code text}, by the name of what holds them.
     */
    static Map<String, List<UnrealScriptEntry>> scan(CharSequence text) {
        UnrealHeaderScanner scanner = new UnrealHeaderScanner(text);
        scanner.run();
        return scanner.myEntries;
    }

    private void run() {
        Deque<TypeContext> types = new ArrayDeque<>();
        int depth = 0;
        int i = 0;
        while (i < myTokens.size()) {
            if (myTokens.is(i, CPsiTokens.LBRACE)) {
                depth++;
                i++;
                continue;
            }
            if (myTokens.is(i, CPsiTokens.RBRACE)) {
                depth--;
                if (!types.isEmpty() && depth < types.peek().bodyDepth()) {
                    types.pop();
                }
                i++;
                continue;
            }
            if (!myTokens.is(i + 1, CPsiTokens.LPARENTH)) {
                i++;
                continue;
            }

            String word = myTokens.text(i);
            int[] end = new int[1];
            if (word.equals("UCLASS") || word.equals("USTRUCT")) {
                UnrealSpecifiers specifiers = UnrealSpecifiers.read(myTokens, i + 1, end);
                int body = readTypeHead(end[0], word.equals("USTRUCT"), specifiers);
                if (body >= 0) {
                    depth++;
                    types.push(new TypeContext(typeName(end[0]), depth, specifiers));
                    i = body + 1;
                }
                else {
                    i = end[0];
                }
            }
            else if (word.equals("UENUM")) {
                UnrealSpecifiers.read(myTokens, i + 1, end);
                i = readEnum(end[0]);
            }
            else if (word.equals("UFUNCTION") && !types.isEmpty()) {
                UnrealSpecifiers specifiers = UnrealSpecifiers.read(myTokens, i + 1, end);
                i = readFunction(end[0], specifiers, types.peek());
            }
            else if (word.equals("UPROPERTY") && !types.isEmpty()) {
                UnrealSpecifiers specifiers = UnrealSpecifiers.read(myTokens, i + 1, end);
                i = readProperty(end[0], specifiers, types.peek());
            }
            else {
                i++;
            }
        }
    }

    private void add(String key, UnrealScriptEntry.Kind kind, String text, int offset) {
        myEntries.computeIfAbsent(key, it -> new ArrayList<>()).add(new UnrealScriptEntry(kind, text, offset));
    }

    /**
     * The name of {@code class ENGINE_API AActor : public UObject} starting at {@code from}.
     */
    private String typeName(int from) {
        String name = "";
        for (int i = from; i < myTokens.size(); i++) {
            if (myTokens.is(i, CPsiTokens.COLON) || myTokens.is(i, CPsiTokens.LBRACE) || myTokens.is(i, CPsiTokens.SEMICOLON)) {
                break;
            }
            if (myTokens.is(i, CPsiTokens.IDENTIFIER) && !UnrealScriptNames.isDecoration(myTokens.text(i)) && !myTokens.isWord(i, "final")) {
                name = myTokens.text(i);
            }
            if (myTokens.is(i, CPsiTokens.LPARENTH)) {
                // UE_DEPRECATED(...)
                i = myTokens.skipBalanced(i) - 1;
            }
        }
        return name;
    }

    /**
     * Reads the head of the type at {@code from} and adds it; returns the index of its {@code {}, or -1 for a forward
     * declaration.
     */
    private int readTypeHead(int from, boolean struct, UnrealSpecifiers specifiers) {
        String name = typeName(from);
        String base = null;
        int i = from;
        for (; i < myTokens.size() && !myTokens.is(i, CPsiTokens.LBRACE); i++) {
            if (myTokens.is(i, CPsiTokens.SEMICOLON)) {
                return -1;
            }
            if (myTokens.is(i, CPsiTokens.COLON) && base == null) {
                // the first base: public UObject
                int j = i + 1;
                while (j < myTokens.size() && (myTokens.is(j, CPsiTokens.PUBLIC_KEYWORD) || myTokens.isWord(j, "protected")
                    || myTokens.isWord(j, "private") || myTokens.is(j, CPsiTokens.VIRTUAL_KEYWORD))) {
                    j++;
                }
                if (myTokens.is(j, CPsiTokens.IDENTIFIER)) {
                    base = myTokens.text(j);
                }
            }
        }
        if (name.isEmpty() || i >= myTokens.size()) {
            return -1;
        }
        // a mixin library is a namespace of functions, not a type of script
        if (specifiers.value("ScriptMixin") == null) {
            add(name, UnrealScriptEntry.Kind.TYPE, (struct ? "struct " : "class ") + name + (base == null ? "" : " : " + base), myTokens.offset(from));
            if (!struct && base != null && base.endsWith("Subsystem")) {
                addSubsystemGetters(name, base, myTokens.offset(from));
            }
        }
        return i;
    }

    /**
     * {@code UMySubsystem::Get()}, which Hazelight binds for each subsystem; one header tells only the first base, so a
     * class of any base named {@code ...Subsystem} is taken for one.
     */
    private void addSubsystemGetters(String name, String base, int offset) {
        if (base.equals("ULocalPlayerSubsystem")) {
            add(name, UnrealScriptEntry.Kind.NAMESPACE_MEMBER, name + " Get(ULocalPlayer LocalPlayer);", offset);
            add(name, UnrealScriptEntry.Kind.NAMESPACE_MEMBER, name + " Get(APlayerController LocalPlayer);", offset);
        }
        else {
            add(name, UnrealScriptEntry.Kind.NAMESPACE_MEMBER, name + " Get();", offset);
        }
    }

    /**
     * Reads the function after a {@code UFUNCTION(...)}; returns the index after it.
     */
    private int readFunction(int from, UnrealSpecifiers specifiers, TypeContext type) {
        int open = from;
        while (open < myTokens.size() && !myTokens.is(open, CPsiTokens.LPARENTH) && !myTokens.is(open, CPsiTokens.SEMICOLON)) {
            open++;
        }
        if (!myTokens.is(open, CPsiTokens.LPARENTH) || open == from) {
            return open + 1;
        }
        int close = myTokens.skipBalanced(open) - 1;
        int end = close + 1;
        boolean constMethod = false;
        while (end < myTokens.size() && !myTokens.is(end, CPsiTokens.SEMICOLON) && !myTokens.is(end, CPsiTokens.LBRACE)) {
            if (myTokens.is(end, CPsiTokens.CONST_KEYWORD)) {
                constMethod = true;
            }
            end = myTokens.is(end, CPsiTokens.LPARENTH) ? myTokens.skipBalanced(end) : end + 1;
        }
        int next = myTokens.is(end, CPsiTokens.LBRACE) ? myTokens.skipBalanced(end) : end + 1;

        if (specifiers.has("NotInAngelscript")
            || specifiers.has("BlueprintInternalUseOnly") && !specifiers.has("UsableInAngelscript")) {
            return next;
        }

        String cppName = myTokens.text(open - 1);
        boolean isStatic = false;
        List<CppTokens.Token> returnType = new ArrayList<>();
        for (CppTokens.Token token : myTokens.slice(from, open - 1)) {
            if (token.text().equals("static")) {
                isStatic = true;
            }
            returnType.add(token);
        }

        // ScriptName="Name;Alias" binds under each
        String scriptName = specifiers.value("ScriptName");
        List<String> names = new ArrayList<>();
        if (scriptName != null) {
            for (String alias : scriptName.split(";")) {
                if (!alias.isBlank()) {
                    names.add(alias.trim());
                }
            }
        }
        if (names.isEmpty()) {
            String name = cppName;
            boolean event = EVENT_FLAGS.stream().anyMatch(specifiers::has);
            if (event && name.startsWith("Receive") && name.length() > "Receive".length()) {
                name = name.substring("Receive".length());
            }
            names.add(name);
        }

        List<String> parameters = parameters(open + 1, close, specifiers.value("WorldContext"));
        String returnText = UnrealScriptNames.scriptType(returnType);
        if (returnText.isEmpty()) {
            return next;
        }

        for (String name : names) {
            addFunction(type, name, returnText, parameters, isStatic, constMethod, myTokens.offset(open - 1));
        }
        return next;
    }

    private void addFunction(TypeContext type, String name, String returnText, List<String> parameters, boolean isStatic, boolean constMethod,
                             int offset) {
        String mixin = type.specifiers().value("ScriptMixin");
        if (isStatic && mixin != null && !parameters.isEmpty()) {
            // a method of each type the library mixes into, its first parameter the object
            String self = parameters.get(0);
            for (String target : mixin.split("\\s+")) {
                if (self.startsWith(target + " ") || self.startsWith("const " + target) || self.startsWith(target + "&")) {
                    List<String> rest = parameters.subList(1, parameters.size());
                    add(target, UnrealScriptEntry.Kind.MEMBER, declaration(returnText, name, rest, false), offset);
                    addAccessor(target, returnText, name, rest, offset);
                }
            }
            return;
        }
        if (isStatic) {
            String namespace = type.specifiers().value("ScriptName");
            add(namespace == null ? UnrealScriptNames.namespaceOf(type.name()) : UnrealScriptNames.namespaceOfScriptName(namespace), UnrealScriptEntry.Kind.NAMESPACE_MEMBER,
                declaration(returnText, name, parameters, false), offset);
            return;
        }
        add(type.name(), UnrealScriptEntry.Kind.MEMBER, declaration(returnText, name, parameters, constMethod), offset);
        addAccessor(type.name(), returnText, name, parameters, offset);
    }

    /**
     * {@code GetCollisionEnabled()} and {@code SetCollisionEnabled(Value)} are also read and written as the property
     * {@code CollisionEnabled}, as Hazelight binds them; the accessors of a script property are {@code get_} and
     * {@code set_} methods.
     */
    private void addAccessor(String type, String returnText, String name, List<String> parameters, int offset) {
        String property = accessorProperty(name);
        if (property == null) {
            return;
        }
        if (name.startsWith("Get") && parameters.isEmpty() && !returnText.equals("void")) {
            add(type, UnrealScriptEntry.Kind.MEMBER, declaration(returnText, "get_" + property, parameters, true), offset);
        }
        else if (name.startsWith("Set") && parameters.size() == 1) {
            add(type, UnrealScriptEntry.Kind.MEMBER, declaration("void", "set_" + property, parameters, false), offset);
        }
    }

    /**
     * {@code CollisionEnabled} of {@code GetCollisionEnabled}, {@code bHidden} of {@code SetbHidden}.
     */
    private static @Nullable String accessorProperty(String name) {
        if (name.length() <= 3 || !(name.startsWith("Get") || name.startsWith("Set"))) {
            return null;
        }
        char first = name.charAt(3);
        if (Character.isUpperCase(first) || first == 'b' && name.length() > 4 && Character.isUpperCase(name.charAt(4))) {
            return name.substring(3);
        }
        return null;
    }

    private static String declaration(String returnType, String name, List<String> parameters, boolean constMethod) {
        return returnType + " " + name + "(" + String.join(", ", parameters) + ")" + (constMethod ? " const" : "") + ";";
    }

    /**
     * The parameters between {@code from} and {@code to}, as script; {@code hidden} names the world context one.
     */
    private List<String> parameters(int from, int to, @Nullable String hidden) {
        List<String> parameters = new ArrayList<>();
        int start = from;
        int depth = 0;
        for (int i = from; i <= to; i++) {
            boolean last = i == to;
            if (!last) {
                if (myTokens.is(i, CPsiTokens.LPARENTH) || myTokens.is(i, CPsiTokens.LT)) {
                    depth++;
                }
                else if (myTokens.is(i, CPsiTokens.RPARENTH) || myTokens.is(i, CPsiTokens.GT)) {
                    depth--;
                }
            }
            if (last || depth == 0 && myTokens.is(i, CPsiTokens.COMMA)) {
                String parameter = parameter(start, i, hidden);
                if (parameter != null) {
                    parameters.add(parameter);
                }
                start = i + 1;
            }
        }
        return parameters;
    }

    private @Nullable String parameter(int from, int to, @Nullable String hidden) {
        List<CppTokens.Token> tokens = new ArrayList<>();
        for (int i = from; i < to; i++) {
            if (myTokens.isWord(i, "UPARAM") && myTokens.is(i + 1, CPsiTokens.LPARENTH)) {
                i = myTokens.skipBalanced(i + 1) - 1;
                continue;
            }
            if (myTokens.is(i, CPsiTokens.EQ)) {
                // the default is C++, left out
                break;
            }
            tokens.add(myTokens.get(i));
        }
        if (tokens.isEmpty() || tokens.size() == 1 && tokens.get(0).text().equals("void")) {
            return null;
        }
        CppTokens.Token last = tokens.get(tokens.size() - 1);
        if (last.type() == CPsiTokens.IDENTIFIER && tokens.size() > 1) {
            if (last.text().equals(hidden)) {
                return null;
            }
            return UnrealScriptNames.scriptType(tokens.subList(0, tokens.size() - 1)) + " " + last.text();
        }
        return UnrealScriptNames.scriptType(tokens);
    }

    /**
     * Reads the property after a {@code UPROPERTY(...)}; returns the index after it.
     */
    private int readProperty(int from, UnrealSpecifiers specifiers, TypeContext type) {
        int end = from;
        int nameIndex = -1;
        boolean bitfield = false;
        while (end < myTokens.size() && !myTokens.is(end, CPsiTokens.SEMICOLON)) {
            if (myTokens.is(end, CPsiTokens.EQ) || myTokens.is(end, CPsiTokens.LBRACE) || myTokens.is(end, CPsiTokens.LBRACKET)) {
                // an initializer or a fixed array: the name is before
                if (nameIndex < 0) {
                    nameIndex = end - 1;
                }
            }
            else if (myTokens.is(end, CPsiTokens.COLON) && nameIndex < 0) {
                nameIndex = end - 1;
                bitfield = true;
            }
            end++;
        }
        if (nameIndex < 0) {
            nameIndex = end - 1;
        }
        if (specifiers.has("NotInAngelscript") || nameIndex <= from || !myTokens.is(nameIndex, CPsiTokens.IDENTIFIER)) {
            return end + 1;
        }

        String propertyType = bitfield ? "bool" : UnrealScriptNames.scriptType(myTokens.slice(from, nameIndex));
        String name = myTokens.text(nameIndex);
        add(type.name(), UnrealScriptEntry.Kind.MEMBER, propertyType + " " + name + ";", myTokens.offset(nameIndex));
        return end + 1;
    }

    /**
     * Reads {@code enum class EFoo : uint8 { A UMETA(...), B = 2 }}; returns the index after it.
     */
    private int readEnum(int from) {
        if (myTokens.is(from, CPsiTokens.NAMESPACE_KEYWORD) && myTokens.is(from + 1, CPsiTokens.IDENTIFIER)
            && myTokens.is(from + 2, CPsiTokens.LBRACE) && myTokens.is(from + 3, CPsiTokens.ENUM_KEYWORD)) {
            // namespace ECollisionEnabled { enum Type { ... } }, an enum of the name of its namespace
            int end = myTokens.skipBalanced(from + 2);
            readEnum(from + 3, from + 1);
            return end;
        }
        return readEnum(from, -1);
    }

    /**
     * {@code nameOverride}, when not -1, is the index of the name the enum takes instead of its own.
     */
    private int readEnum(int from, int nameOverride) {
        if (!myTokens.is(from, CPsiTokens.ENUM_KEYWORD)) {
            return from;
        }
        int i = from + 1;
        if (myTokens.is(i, CPsiTokens.CLASS_KEYWORD) || myTokens.is(i, CPsiTokens.STRUCT_KEYWORD)) {
            i++;
        }
        // the name is the last word before the base or the body: enum class UE_DEPRECATED(5.1, "...") EOld
        int nameIndex = -1;
        while (i < myTokens.size() && !myTokens.is(i, CPsiTokens.LBRACE) && !myTokens.is(i, CPsiTokens.SEMICOLON)) {
            if (myTokens.is(i, CPsiTokens.LPARENTH)) {
                i = myTokens.skipBalanced(i);
                continue;
            }
            if (myTokens.is(i, CPsiTokens.COLON)) {
                while (i < myTokens.size() && !myTokens.is(i, CPsiTokens.LBRACE) && !myTokens.is(i, CPsiTokens.SEMICOLON)) {
                    i++;
                }
                break;
            }
            if (myTokens.is(i, CPsiTokens.IDENTIFIER) && !myTokens.is(i + 1, CPsiTokens.LPARENTH)) {
                nameIndex = i;
            }
            i++;
        }
        if (!myTokens.is(i, CPsiTokens.LBRACE) || !myTokens.is(nameIndex, CPsiTokens.IDENTIFIER)) {
            return i + 1;
        }
        if (nameOverride >= 0) {
            nameIndex = nameOverride;
        }
        String name = myTokens.text(nameIndex);

        int close = myTokens.skipBalanced(i) - 1;
        List<String> constants = new ArrayList<>();
        int j = i + 1;
        while (j < close) {
            if (!myTokens.is(j, CPsiTokens.IDENTIFIER)) {
                j++;
                continue;
            }
            String constant = myTokens.text(j);
            String value = null;
            boolean hidden = false;
            j++;
            while (j < close && !myTokens.is(j, CPsiTokens.COMMA)) {
                if (myTokens.is(j, CPsiTokens.EQ) && myTokens.get(j + 1) != null && myTokens.is(j + 2, CPsiTokens.COMMA) || myTokens.is(j, CPsiTokens.EQ) && j + 2 == close) {
                    value = myTokens.text(j + 1);
                }
                if (myTokens.isWord(j, "UMETA") && myTokens.is(j + 1, CPsiTokens.LPARENTH)) {
                    int[] end = new int[1];
                    hidden = UnrealSpecifiers.read(myTokens, j + 1, end).has("Hidden");
                    j = end[0];
                    continue;
                }
                j++;
            }
            j++;
            if (!hidden) {
                constants.add(value != null && Character.isDigit(value.charAt(0)) ? constant + " = " + value : constant);
            }
        }
        add(name, UnrealScriptEntry.Kind.GLOBAL, "enum " + name + " { " + String.join(", ", constants) + " }", myTokens.offset(nameIndex));
        return close + 1;
    }
}
