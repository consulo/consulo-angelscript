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
package consulo.angelscript.psi.resolve;

import consulo.angelscript.psi.AngelScriptFile;
import consulo.annotation.component.ExtensionImpl;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

/**
 * The layout of Hazelight's Angelscript for Unreal Engine: the scripts of a project or a plugin are under a
 * {@code Script} directory beside its {@code .uproject} or {@code .uplugin}, and all see each other.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class UnrealScriptVisibilityProvider implements AngelScriptVisibilityProvider {
    @Override
    public boolean seesAllScripts(AngelScriptFile file) {
        VirtualFile virtualFile = file.getOriginalFile().getVirtualFile();
        return virtualFile != null && findScriptRoot(virtualFile) != null;
    }

    /**
     * The {@code Script} directory {@code file} is under, beside a {@code .uproject} or a {@code .uplugin} - the root the
     * engine names its script modules from: {@code Script/Ships/Ship.as} is the module {@code Ships.Ship}.
     */
    public static @Nullable VirtualFile findScriptRoot(VirtualFile file) {
        for (VirtualFile directory = file.getParent(); directory != null; directory = directory.getParent()) {
            if (isScriptRoot(directory)) {
                return directory;
            }
        }
        return null;
    }

    public static boolean isScriptRoot(VirtualFile directory) {
        VirtualFile parent = directory.getParent();
        return directory.isDirectory() && directory.getName().equals("Script") && parent != null && hasDescriptor(parent);
    }

    private static boolean hasDescriptor(VirtualFile directory) {
        VirtualFile[] children = directory.getChildren();
        if (children == null) {
            return false;
        }
        for (VirtualFile child : children) {
            String extension = child.getExtension();
            if (!child.isDirectory() && ("uproject".equals(extension) || "uplugin".equals(extension))) {
                return true;
            }
        }
        return false;
    }
}
