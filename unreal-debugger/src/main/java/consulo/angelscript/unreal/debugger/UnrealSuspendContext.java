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

import consulo.annotation.access.RequiredReadAction;
import consulo.execution.debug.frame.XExecutionStack;
import consulo.execution.debug.frame.XSuspendContext;

import java.util.List;

/**
 * The engine stopped: it runs scripts on one thread, the game thread of the editor.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
class UnrealSuspendContext extends XSuspendContext {
    private final UnrealExecutionStack myStack;

    @RequiredReadAction
    UnrealSuspendContext(UnrealDebugProcess process, List<UnrealCallStackEntry> entries) {
        myStack = new UnrealExecutionStack(process, entries);
    }

    @Override
    public XExecutionStack getActiveExecutionStack() {
        return myStack;
    }

    @Override
    public XExecutionStack[] getExecutionStacks() {
        return new XExecutionStack[]{myStack};
    }
}
