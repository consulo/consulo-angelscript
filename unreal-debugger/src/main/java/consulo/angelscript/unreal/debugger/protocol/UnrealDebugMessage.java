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
package consulo.angelscript.unreal.debugger.protocol;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * A message of the debug server: its type and its payload, read in order. Numbers are little endian; a string is its
 * length and its text with a trailing {@code \0} - an Unreal {@code FString}: ANSI bytes, or UTF-16 code units when the
 * length is negative.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public final class UnrealDebugMessage {
    private final UnrealDebugMessageType myType;
    private final ByteBuffer myBuffer;

    public UnrealDebugMessage(UnrealDebugMessageType type, byte[] payload) {
        myType = type;
        myBuffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
    }

    public UnrealDebugMessageType getType() {
        return myType;
    }

    public int readInt() {
        return myBuffer.getInt();
    }

    public int readByte() {
        return myBuffer.get();
    }

    public boolean readBool() {
        return readInt() != 0;
    }

    public long readAddress() {
        return myBuffer.getLong();
    }

    public String readString() {
        int length = readInt();
        String text;
        if (length < 0) {
            byte[] bytes = new byte[-length * 2];
            myBuffer.get(bytes);
            text = new String(bytes, StandardCharsets.UTF_16LE);
        }
        else {
            byte[] bytes = new byte[length];
            myBuffer.get(bytes);
            text = new String(bytes, StandardCharsets.ISO_8859_1);
        }
        return text.endsWith("\0") ? text.substring(0, text.length() - 1) : text;
    }

    @Override
    public String toString() {
        return myType + "[" + myBuffer.capacity() + "]";
    }
}
