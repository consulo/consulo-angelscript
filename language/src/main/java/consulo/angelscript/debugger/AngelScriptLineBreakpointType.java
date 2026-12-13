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
package consulo.angelscript.debugger;

import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.annotation.component.ExtensionImpl;
import consulo.execution.debug.breakpoint.XLineBreakpointTypeBase;

/**
 * A line breakpoint of an AngelScript file - one for every debugger of the scripts: each engine embeds AngelScript and
 * debugs it its own way, and its debug process handles the breakpoints of this type.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
@ExtensionImpl
public class AngelScriptLineBreakpointType extends XLineBreakpointTypeBase {
    public static final String ID = "angelscript-line";

    public AngelScriptLineBreakpointType() {
        super(ID, AngelScriptLocalize.angelscriptLineBreakpointsTitle().get(), AngelScriptDebuggerEditorsProvider.INSTANCE);
    }
}
