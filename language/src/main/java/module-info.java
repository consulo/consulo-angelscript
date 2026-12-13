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
import org.jspecify.annotations.NullMarked;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
@NullMarked
module consulo.angelscript {
    requires consulo.language.api;
    requires consulo.language.impl;
    requires consulo.language.editor.api;
    requires consulo.ide.api;
    requires consulo.project.ui.view.api;
    requires consulo.execution.debug.api;

    exports consulo.angelscript;
    exports consulo.angelscript.debugger;
    exports consulo.angelscript.editor;
    exports consulo.angelscript.editor.completion;
    exports consulo.angelscript.editor.findUsage;
    exports consulo.angelscript.editor.highlight;
    exports consulo.angelscript.fileType;
    exports consulo.angelscript.icon;
    exports consulo.angelscript.lexer;
    exports consulo.angelscript.localize;
    exports consulo.angelscript.navigation;
    exports consulo.angelscript.parser;
    exports consulo.angelscript.projectView;
    exports consulo.angelscript.psi;
    exports consulo.angelscript.psi.impl;
    exports consulo.angelscript.psi.resolve;
    exports consulo.angelscript.psi.stub;
    exports consulo.angelscript.psi.stub.index;
}
