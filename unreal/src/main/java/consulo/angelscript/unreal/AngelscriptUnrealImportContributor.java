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
package consulo.angelscript.unreal;

import consulo.annotation.component.ExtensionImpl;
import consulo.unreal.project.UnrealEnginePlugin;
import consulo.unreal.project.UnrealImportContributor;

/**
 * Keeps the {@code Private} sources of Hazelight's Angelscript engine plugin in the project: its {@code Bind_*.cpp}
 * declare what Angelscript adds itself - {@code TArray}, {@code TMap}, {@code FString}, {@code FName}, {@code Math}.
 *
 * @author VISTALL
 * @since 2026-12-16
 */
@ExtensionImpl
public class AngelscriptUnrealImportContributor implements UnrealImportContributor {
    @Override
    public boolean isPrivateSourceIndexed(UnrealEnginePlugin plugin) {
        return plugin.name().equals("Angelscript");
    }
}
