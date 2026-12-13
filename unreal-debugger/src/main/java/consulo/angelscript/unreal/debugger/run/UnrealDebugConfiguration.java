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
import consulo.execution.DefaultExecutionResult;
import consulo.execution.RuntimeConfigurationException;
import consulo.execution.configuration.ConfigurationFactory;
import consulo.execution.configuration.RunConfigurationBase;
import consulo.execution.configuration.RunConfigurationOptions;
import consulo.execution.configuration.RunConfigurationWithSuppressedDefaultRunAction;
import consulo.execution.configuration.RunProfileState;
import consulo.execution.configuration.RuntimeConfigurationError;
import consulo.execution.configuration.fragment.RunConfigurationFragment;
import consulo.execution.debug.DefaultDebugProcessHandler;
import consulo.execution.executor.Executor;
import consulo.execution.runner.ExecutionEnvironment;
import consulo.execution.ui.console.ConsoleView;
import consulo.execution.ui.console.TextConsoleBuilderFactory;
import consulo.project.Project;

import java.util.List;

/**
 * Attaches to an editor that already runs - it starts nothing, so it has no Run, only Debug.
 *
 * @author VISTALL
 * @since 2026-12-13
 */
public class UnrealDebugConfiguration extends RunConfigurationBase implements RunConfigurationWithSuppressedDefaultRunAction {
    public UnrealDebugConfiguration(Project project, ConfigurationFactory factory) {
        super(project, factory, UnrealDebuggerLocalize.configurationTypeName().get());
    }

    @Override
    protected Class<? extends RunConfigurationOptions> getOptionsClass() {
        return UnrealDebugConfigurationOptions.class;
    }

    @Override
    public UnrealDebugConfigurationOptions getOptions() {
        return (UnrealDebugConfigurationOptions) super.getOptions();
    }

    @Override
    public List<RunConfigurationFragment<?>> createFragments() {
        return List.of(new UnrealDebugServerFragment());
    }

    @Override
    public boolean excludeCompileBeforeLaunchOption() {
        return true;
    }

    @Override
    public void checkConfiguration() throws RuntimeConfigurationException {
        UnrealDebugConfigurationOptions options = getOptions();
        if (options.getHost().isBlank()) {
            throw new RuntimeConfigurationError(UnrealDebuggerLocalize.errorEmptyHost());
        }
        if (options.getPort() < 1 || options.getPort() > 65535) {
            throw new RuntimeConfigurationError(UnrealDebuggerLocalize.errorBadPort());
        }
    }

    @Override
    public RunProfileState getState(Executor executor, ExecutionEnvironment environment) {
        return (stateExecutor, runner) -> {
            ConsoleView console = TextConsoleBuilderFactory.getInstance().createBuilder(getProject()).getConsole();
            DefaultDebugProcessHandler processHandler = new DefaultDebugProcessHandler();
            console.attachToProcess(processHandler);
            return new DefaultExecutionResult(console, processHandler);
        };
    }
}
