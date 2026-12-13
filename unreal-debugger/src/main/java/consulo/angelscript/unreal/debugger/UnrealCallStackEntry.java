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
package consulo.angelscript.unreal.debugger;

/**
 * A frame of the engine's call stack: a script function at a line of its file, or - its path starting with {@code ::} -
 * a Blueprint or C++ frame between them, with no source.
 *
 * @param line 1-based, as the server counts
 * @param moduleName {@code Ships.Ship} of {@code Script/Ships/Ship.as}; empty from a server before version 1
 * @author VISTALL
 * @since 2026-12-13
 */
public record UnrealCallStackEntry(String name, String sourcePath, int line, String moduleName) {
    public boolean isScript() {
        return !sourcePath.isEmpty() && !sourcePath.startsWith("::");
    }

    public String getPresentableName() {
        String name = name().endsWith("_Implementation") ? name().substring(0, name().length() - "_Implementation".length()) : name();
        return sourcePath.startsWith("::") ? name + " (" + sourcePath.substring(2) + ")" : name;
    }
}
