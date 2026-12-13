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

import org.jspecify.annotations.Nullable;

/**
 * The messages of the Angelscript debug server of Hazelight's Unreal Engine, by their wire code - the ordinal: the order
 * is the protocol's and must not change.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public enum UnrealDebugMessageType {
    DIAGNOSTICS,
    REQUEST_DEBUG_DATABASE,
    DEBUG_DATABASE,

    START_DEBUGGING,
    STOP_DEBUGGING,
    PAUSE,
    CONTINUE,

    REQUEST_CALL_STACK,
    CALL_STACK,

    CLEAR_BREAKPOINTS,
    SET_BREAKPOINT,

    HAS_STOPPED,
    HAS_CONTINUED,

    STEP_OVER,
    STEP_IN,
    STEP_OUT,

    ENGINE_BREAK,

    REQUEST_VARIABLES,
    VARIABLES,

    REQUEST_EVALUATE,
    EVALUATE,
    GO_TO_DEFINITION,

    BREAK_OPTIONS,
    REQUEST_BREAK_FILTERS,
    BREAK_FILTERS,

    DISCONNECT,

    DEBUG_DATABASE_FINISHED,
    ASSET_DATABASE_INIT,
    ASSET_DATABASE,
    ASSET_DATABASE_FINISHED,
    FIND_ASSETS,
    DEBUG_DATABASE_SETTINGS,

    PING_ALIVE,

    DEBUG_SERVER_VERSION,
    CREATE_BLUEPRINT,

    REPLACE_ASSET_DEFINITION,

    SET_DATA_BREAKPOINTS,
    CLEAR_DATA_BREAKPOINTS,

    STOP_PIE;

    private static final UnrealDebugMessageType[] VALUES = values();

    public int getCode() {
        return ordinal();
    }

    public static @Nullable UnrealDebugMessageType of(int code) {
        return code >= 0 && code < VALUES.length ? VALUES[code] : null;
    }
}
