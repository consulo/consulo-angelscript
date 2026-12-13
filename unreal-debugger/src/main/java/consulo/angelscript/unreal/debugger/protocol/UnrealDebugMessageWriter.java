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

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Builds a message for the debug server: a 4 byte length counting the type byte and the payload, the type byte, the
 * payload. The messages of the server count their payload only.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public final class UnrealDebugMessageWriter {
    private final UnrealDebugMessageType myType;
    private final ByteArrayOutputStream myPayload = new ByteArrayOutputStream();

    public UnrealDebugMessageWriter(UnrealDebugMessageType type) {
        myType = type;
    }

    public UnrealDebugMessageWriter writeInt(int value) {
        myPayload.write(value);
        myPayload.write(value >>> 8);
        myPayload.write(value >>> 16);
        myPayload.write(value >>> 24);
        return this;
    }

    public UnrealDebugMessageWriter writeByte(int value) {
        myPayload.write(value);
        return this;
    }

    public UnrealDebugMessageWriter writeAddress(long value) {
        writeInt((int) value);
        return writeInt((int) (value >>> 32));
    }

    /**
     * An Unreal {@code FString}: its length with the trailing {@code \0}, then ASCII bytes - or, for any other text,
     * the negated length and UTF-16 code units.
     */
    public UnrealDebugMessageWriter writeString(String value) {
        String text = value + "\0";
        if (isAscii(text)) {
            writeInt(text.length());
            myPayload.writeBytes(text.getBytes(StandardCharsets.US_ASCII));
        }
        else {
            writeInt(-text.length());
            myPayload.writeBytes(text.getBytes(StandardCharsets.UTF_16LE));
        }
        return this;
    }

    private static boolean isAscii(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) > 0x7F) {
                return false;
            }
        }
        return true;
    }

    public byte[] toBytes() {
        int length = myPayload.size() + 1;
        ByteArrayOutputStream message = new ByteArrayOutputStream(length + 4);
        message.write(length);
        message.write(length >>> 8);
        message.write(length >>> 16);
        message.write(length >>> 24);
        message.write(myType.getCode());
        message.writeBytes(myPayload.toByteArray());
        return message.toByteArray();
    }
}
