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
package consulo.angelscript.unreal.debugger.run;

import consulo.angelscript.unreal.debugger.localize.UnrealDebuggerLocalize;
import consulo.disposer.Disposable;
import consulo.execution.configuration.fragment.RunConfigurationFragment;
import consulo.execution.configuration.fragment.RunConfigurationFragmentEditor;
import consulo.execution.configuration.fragment.RunConfigurationFragmentLayout;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.ui.IntBox;
import consulo.ui.TextBox;
import consulo.ui.annotation.RequiredUIAccess;

/**
 * The host and the port of the editor's debug server.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
class UnrealDebugServerFragment implements RunConfigurationFragment<UnrealDebugConfiguration> {
    @Override
    public String getId() {
        return "unrealDebugServer";
    }

    @Override
    public LocalizeValue getName() {
        return UnrealDebuggerLocalize.fragmentDebugServer();
    }

    @Override
    public boolean isRemovable() {
        return false;
    }

    @RequiredUIAccess
    @Override
    public RunConfigurationFragmentEditor<UnrealDebugConfiguration> createEditor(Project project, Disposable parent) {
        TextBox hostBox = TextBox.create();
        IntBox portBox = IntBox.create().withRange(1, 65535);
        return new RunConfigurationFragmentEditor<>() {
            @RequiredUIAccess
            @Override
            public void addRows(RunConfigurationFragmentLayout layout) {
                layout.addLabeled(UnrealDebuggerLocalize.labelHost(), hostBox);
                layout.addLabeled(UnrealDebuggerLocalize.labelPort(), portBox);
            }

            @RequiredUIAccess
            @Override
            public void reset(UnrealDebugConfiguration target) {
                hostBox.setValue(target.getOptions().getHost());
                portBox.setValue(target.getOptions().getPort());
            }

            @RequiredUIAccess
            @Override
            public void apply(UnrealDebugConfiguration target) {
                String host = hostBox.getValue();
                target.getOptions().setHost(host == null ? "" : host.trim());
                Integer port = portBox.getValue();
                target.getOptions().setPort(port == null ? UnrealDebugConfigurationOptions.DEFAULT_PORT : port);
            }
        };
    }
}
