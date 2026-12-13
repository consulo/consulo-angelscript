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

import consulo.application.AllIcons;
import consulo.execution.debug.frame.XCompositeNode;
import consulo.execution.debug.frame.XNamedValue;
import consulo.execution.debug.frame.XValueChildrenList;
import consulo.execution.debug.frame.XValueNode;
import consulo.execution.debug.frame.XValuePlace;
import consulo.execution.debug.icon.ExecutionDebugIconGroup;
import consulo.localize.LocalizeValue;
import consulo.ui.image.Image;

/**
 * A variable, a member or an element; its members are asked for by its path when it is expanded.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
class UnrealValue extends XNamedValue {
    private final UnrealDebugProcess myProcess;
    private final UnrealVariable myVariable;

    UnrealValue(UnrealDebugProcess process, UnrealVariable variable) {
        super(variable.getPresentableName());
        myProcess = process;
        myVariable = variable;
    }

    @Override
    public void computePresentation(XValueNode node, XValuePlace place) {
        Image icon;
        if (myVariable.isGetter()) {
            icon = AllIcons.Nodes.Property;
        }
        else {
            icon = myVariable.hasMembers() ? ExecutionDebugIconGroup.nodeValue() : ExecutionDebugIconGroup.nodePrimitive();
        }
        node.setPresentation(icon, myVariable.type(), myVariable.value(), myVariable.hasMembers());
    }

    @Override
    public void computeChildren(XCompositeNode node) {
        computeChildren(myProcess, myVariable.path(), node);
    }

    @Override
    public String getEvaluationExpression() {
        return myVariable.getExpression();
    }

    static void computeChildren(UnrealDebugProcess process, String path, XCompositeNode node) {
        process.requestVariables(path).whenComplete((variables, error) -> {
            if (node.isObsolete()) {
                return;
            }
            if (variables == null) {
                node.setErrorMessage(LocalizeValue.of(String.valueOf(error == null ? null : error.getMessage())));
                return;
            }
            XValueChildrenList children = new XValueChildrenList(variables.size());
            for (UnrealVariable variable : variables) {
                children.add(new UnrealValue(process, variable));
            }
            node.addChildren(children, true);
        });
    }
}
