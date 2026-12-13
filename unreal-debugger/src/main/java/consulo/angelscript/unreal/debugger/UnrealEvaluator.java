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

import consulo.angelscript.debugger.AngelScriptDebuggerEvaluator;
import consulo.angelscript.unreal.debugger.localize.UnrealDebuggerLocalize;
import consulo.execution.debug.XSourcePosition;
import org.jspecify.annotations.Nullable;

/**
 * Evaluates in a frame: the engine reads variables and members - it calls no functions.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
class UnrealEvaluator extends AngelScriptDebuggerEvaluator {
    private final UnrealDebugProcess myProcess;
    private final int myFrameIndex;

    UnrealEvaluator(UnrealDebugProcess process, int frameIndex) {
        myProcess = process;
        myFrameIndex = frameIndex;
    }

    @Override
    public void evaluate(String expression, XEvaluationCallback callback, @Nullable XSourcePosition expressionPosition) {
        myProcess.requestEvaluate(expression.trim(), myFrameIndex).whenComplete((variable, error) -> {
            if (variable != null) {
                callback.evaluated(new UnrealValue(myProcess, variable));
            }
            else {
                callback.errorOccurred(UnrealDebuggerLocalize.cannotEvaluate(expression));
            }
        });
    }
}
