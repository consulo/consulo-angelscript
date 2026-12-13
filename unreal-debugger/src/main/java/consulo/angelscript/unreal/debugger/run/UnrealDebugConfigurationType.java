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

import consulo.angelscript.icon.AngelScriptIconGroup;
import consulo.angelscript.unreal.debugger.localize.UnrealDebuggerLocalize;
import consulo.annotation.component.ExtensionImpl;
import consulo.execution.configuration.ConfigurationFactory;
import consulo.execution.configuration.ConfigurationTypeBase;
import consulo.execution.configuration.RunConfiguration;
import consulo.project.Project;

/**
 * Attaching to the Angelscript debug server of a running Unreal editor.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
@ExtensionImpl
public class UnrealDebugConfigurationType extends ConfigurationTypeBase {
    public UnrealDebugConfigurationType() {
        super("UnrealAngelscriptDebug",
            UnrealDebuggerLocalize.configurationTypeName(),
            UnrealDebuggerLocalize.configurationTypeDescription(),
            AngelScriptIconGroup.filetypeAngelscript());
        addFactory(new ConfigurationFactory(this) {
            @Override
            public RunConfiguration createTemplateConfiguration(Project project) {
                return new UnrealDebugConfiguration(project, this);
            }
        });
    }
}
