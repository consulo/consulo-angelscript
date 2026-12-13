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
import consulo.execution.debug.XSourcePosition;
import consulo.execution.debug.evaluation.XDebuggerEvaluator;
import consulo.execution.debug.frame.XCompositeNode;
import consulo.execution.debug.frame.XStackFrame;
import consulo.execution.debug.frame.XValueChildrenList;
import consulo.localize.LocalizeValue;
import consulo.ui.ex.ColoredTextContainer;
import consulo.ui.ex.SimpleTextAttributes;
import org.jspecify.annotations.Nullable;

/**
 * A frame of the call stack: its locals, and the groups of {@code this} and of the globals of its module. A Blueprint or
 * a C++ frame has no source and no variables.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
class UnrealStackFrame extends XStackFrame {
    private final UnrealDebugProcess myProcess;
    private final int myIndex;
    private final UnrealCallStackEntry myEntry;
    private final @Nullable XSourcePosition myPosition;

    UnrealStackFrame(UnrealDebugProcess process, int index, UnrealCallStackEntry entry, @Nullable XSourcePosition position) {
        myProcess = process;
        myIndex = index;
        myEntry = entry;
        myPosition = position;
    }

    @Override
    public Object getEqualityObject() {
        return myEntry.name() + "@" + myEntry.sourcePath();
    }

    @Override
    public @Nullable XSourcePosition getSourcePosition() {
        return myPosition;
    }

    @Override
    public XDebuggerEvaluator getEvaluator() {
        return new UnrealEvaluator(myProcess, myIndex);
    }

    @Override
    public void customizePresentation(ColoredTextContainer component) {
        if (!myEntry.isScript()) {
            component.append(myEntry.getPresentableName(), SimpleTextAttributes.GRAYED_ITALIC_ATTRIBUTES);
            return;
        }
        component.append(myEntry.getPresentableName(), SimpleTextAttributes.REGULAR_ATTRIBUTES);
        component.append(":" + myEntry.line(), SimpleTextAttributes.GRAYED_ATTRIBUTES);
        String file = myPosition == null ? myEntry.sourcePath() : myPosition.getFile().getName();
        component.append(", " + file, SimpleTextAttributes.GRAYED_ITALIC_ATTRIBUTES);
    }

    @Override
    public void computeChildren(XCompositeNode node) {
        if (!myEntry.isScript()) {
            node.addChildren(XValueChildrenList.EMPTY, true);
            return;
        }
        myProcess.requestVariables(myIndex + ":%local%").whenComplete((variables, error) -> {
            if (node.isObsolete()) {
                return;
            }
            XValueChildrenList children = new XValueChildrenList();
            if (variables != null) {
                for (UnrealVariable variable : variables) {
                    children.add(new UnrealValue(myProcess, variable));
                }
            }
            children.addBottomGroup(new UnrealScopeGroup(myProcess, UnrealDebuggerLocalize.scopeThis(), myIndex + ":%this%"));
            children.addBottomGroup(new UnrealScopeGroup(myProcess, UnrealDebuggerLocalize.scopeGlobals(), myIndex + ":%module%"));
            node.addChildren(children, true);
        });
    }

    private static class UnrealScopeGroup extends consulo.execution.debug.frame.XValueGroup {
        private final UnrealDebugProcess myProcess;
        private final String myPath;

        UnrealScopeGroup(UnrealDebugProcess process, LocalizeValue name, String path) {
            super(name);
            myProcess = process;
            myPath = path;
        }

        @Override
        public void computeChildren(XCompositeNode node) {
            UnrealValue.computeChildren(myProcess, myPath, node);
        }
    }
}
