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
package consulo.angelscript.fileType;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.icon.AngelScriptIconGroup;
import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.language.file.LanguageFileType;
import consulo.localize.LocalizeValue;
import consulo.ui.image.Image;

/**
 * A script, {@code .as}.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptFileType extends LanguageFileType {
    public static final AngelScriptFileType INSTANCE = new AngelScriptFileType();

    private AngelScriptFileType() {
        super(AngelScriptLanguage.INSTANCE);
    }

    @Override
    public String getId() {
        return "ANGELSCRIPT";
    }

    @Override
    public LocalizeValue getDescription() {
        return AngelScriptLocalize.angelscriptFileTypeDescription();
    }

    @Override
    public String getDefaultExtension() {
        return "as";
    }

    @Override
    public Image getIcon() {
        return AngelScriptIconGroup.filetypeAngelscript();
    }
}
