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

/**
 * A declaration the Angelscript of Unreal Engine sees, as AngelScript text, under the name of what holds it.
 *
 * @param kind   where the text goes
 * @param text   the declaration: {@code class AActor : UObject}, {@code FVector GetActorLocation() const;}
 * @param offset where in the C++ source it comes from
 * @author VISTALL
 * @since 2026-11-22
 */
public record UnrealScriptEntry(Kind kind, String text, int offset) {
    public enum Kind {
        /**
         * The head of a class or a struct, {@code class AActor : UObject}; the members go in its body.
         */
        TYPE,
        /**
         * A method or a property of the type the key names.
         */
        MEMBER,
        /**
         * A function or a variable of the namespace the key names - the static functions of a function library.
         */
        NAMESPACE_MEMBER,
        /**
         * A whole declaration of the global namespace: an enum, or a global function the key names.
         */
        GLOBAL
    }
}
