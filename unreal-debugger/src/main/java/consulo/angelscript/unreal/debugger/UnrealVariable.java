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

import consulo.angelscript.unreal.debugger.protocol.UnrealDebugMessage;

/**
 * A variable as the server sends it, by its path: {@code 0:%local%.Ship.Speed} - the frame, the scope ({@code %local%},
 * {@code %this%}, {@code %module%}) and the members; an element is {@code [3]}, a getter's name ends with {@code $}.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public record UnrealVariable(String path, String name, String value, String type, boolean hasMembers) {
    public static UnrealVariable read(UnrealDebugMessage message, String parentPath, int serverVersion) {
        String name = message.readString();
        String value = message.readString();
        String type = message.readString();
        boolean hasMembers = message.readBool();
        if (serverVersion >= 2) {
            // the address and the size of the value, for data breakpoints
            message.readAddress();
            message.readByte();
        }
        return new UnrealVariable(childPath(parentPath, name), name, value, type, hasMembers);
    }

    public static String childPath(String parentPath, String name) {
        return name.startsWith("[") && name.endsWith("]") ? parentPath + name : parentPath + "." + name;
    }

    public boolean isGetter() {
        return name.endsWith("$");
    }

    public String getPresentableName() {
        return isGetter() ? name.substring(0, name.length() - 1) : name;
    }

    /**
     * The path without its frame and scope - what a watch of the variable evaluates.
     */
    public String getExpression() {
        return path.replaceFirst("^[0-9]+:%[^%]*%\\.", "");
    }
}
