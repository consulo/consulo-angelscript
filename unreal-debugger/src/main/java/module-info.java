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
import org.jspecify.annotations.NullMarked;

/**
 * @author VISTALL
 * @since 2026-12-13
 */
@NullMarked
module consulo.angelscript.unreal.debugger {
    requires consulo.angelscript;
    requires consulo.execution.api;
    requires consulo.execution.debug.api;
    requires consulo.language.api;

    exports consulo.angelscript.unreal.debugger;
    exports consulo.angelscript.unreal.debugger.localize;
    exports consulo.angelscript.unreal.debugger.protocol;
    exports consulo.angelscript.unreal.debugger.run;

    opens consulo.angelscript.unreal.debugger.run to consulo.util.xml.serializer, consulo.execution.api;
}
