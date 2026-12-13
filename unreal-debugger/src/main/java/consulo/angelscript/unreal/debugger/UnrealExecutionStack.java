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

import consulo.angelscript.unreal.debugger.localize.UnrealDebuggerLocalize;
import consulo.annotation.access.RequiredReadAction;
import consulo.execution.debug.frame.XExecutionStack;
import consulo.execution.debug.frame.XStackFrame;
import consulo.execution.debug.icon.ExecutionDebugIconGroup;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author VISTALL
 * @since 2026-12-13
 */
class UnrealExecutionStack extends XExecutionStack {
    private final List<UnrealStackFrame> myFrames;

    @RequiredReadAction
    UnrealExecutionStack(UnrealDebugProcess process, List<UnrealCallStackEntry> entries) {
        super(UnrealDebuggerLocalize.threadName().get(), ExecutionDebugIconGroup.threadThreadcurrent());
        myFrames = new ArrayList<>(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            UnrealCallStackEntry entry = entries.get(i);
            myFrames.add(new UnrealStackFrame(process, i, entry, process.findPosition(entry)));
        }
    }

    @Override
    public @Nullable XStackFrame getTopFrame() {
        for (UnrealStackFrame frame : myFrames) {
            if (frame.getSourcePosition() != null) {
                return frame;
            }
        }
        return myFrames.isEmpty() ? null : myFrames.get(0);
    }

    @Override
    public void computeStackFrames(XStackFrameContainer container) {
        container.addStackFrames(myFrames, true);
    }
}
