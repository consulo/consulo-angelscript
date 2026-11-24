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
 * The declarations the host application registers with the engine - {@code as.predefined} or
 * {@code *.as.predefined}: AngelScript without bodies, which every script of the project sees.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptPredefinedFileType extends LanguageFileType {
    public static final AngelScriptPredefinedFileType INSTANCE = new AngelScriptPredefinedFileType();

    public static final String FILE_NAME = "as.predefined";

    private AngelScriptPredefinedFileType() {
        super(AngelScriptLanguage.INSTANCE);
    }

    @Override
    public String getId() {
        return "ANGELSCRIPT_PREDEFINED";
    }

    @Override
    public LocalizeValue getDescription() {
        return AngelScriptLocalize.angelscriptPredefinedFileTypeDescription();
    }

    @Override
    public String getDefaultExtension() {
        return "";
    }

    @Override
    public Image getIcon() {
        return AngelScriptIconGroup.filetypePredefined();
    }
}
