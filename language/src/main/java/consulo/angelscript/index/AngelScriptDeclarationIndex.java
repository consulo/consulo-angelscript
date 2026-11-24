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
package consulo.angelscript.index;

import consulo.angelscript.fileType.AngelScriptFileType;
import consulo.angelscript.fileType.AngelScriptPredefinedFileType;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.angelscript.psi.resolve.AngelScriptResolver;
import consulo.annotation.component.ExtensionImpl;
import consulo.index.io.DataIndexer;
import consulo.index.io.EnumeratorStringDescriptor;
import consulo.index.io.ID;
import consulo.index.io.KeyDescriptor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.DefaultFileTypeSpecificInputFilter;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.language.psi.stub.FileContent;
import consulo.language.psi.stub.ScalarIndexExtension;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * The files declaring a name in a namespace, keyed as {@link AngelScriptDeclarations#key(String, String)}: the
 * declarations of the file and its namespaces, not the members of its classes. A declaration is under its name
 * alone too, for Go to Class and Go to Symbol: {@link #typeKey(String)} for a type, {@link #symbolKey(String)} for a
 * function, a variable, a property or an enum constant.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptDeclarationIndex extends ScalarIndexExtension<String> {
    public static final ID<String, Void> NAME = ID.create("AngelScriptDeclarationIndex");

    private static final DataIndexer<String, Void, FileContent> INDEXER = content -> {
        Map<String, Void> keys = new HashMap<>();
        if (content.getPsiFile() instanceof AngelScriptFile file) {
            for (String key : AngelScriptDeclarations.keysOf(file)) {
                keys.put(key, null);
                String name = AngelScriptDeclarations.nameOf(key);
                for (PsiElement element : AngelScriptDeclarations.findByKey(file, key)) {
                    if (AngelScriptResolver.isType(element)) {
                        keys.put(typeKey(name), null);
                    }
                    else if (AngelScriptResolver.isValue(element)) {
                        keys.put(symbolKey(name), null);
                    }
                }
            }
        }
        return keys;
    };

    private static final String TYPE_PREFIX = "@type:";
    private static final String SYMBOL_PREFIX = "@symbol:";

    public static String typeKey(String name) {
        return TYPE_PREFIX + name;
    }

    public static String symbolKey(String name) {
        return SYMBOL_PREFIX + name;
    }

    /**
     * {@code Name} of a type key, or null for another key.
     */
    public static @Nullable String typeName(String key) {
        return key.startsWith(TYPE_PREFIX) ? key.substring(TYPE_PREFIX.length()) : null;
    }

    /**
     * {@code Name} of a symbol key, or null for another key.
     */
    public static @Nullable String symbolName(String key) {
        return key.startsWith(SYMBOL_PREFIX) ? key.substring(SYMBOL_PREFIX.length()) : null;
    }

    @Override
    public ID<String, Void> getName() {
        return NAME;
    }

    @Override
    public DataIndexer<String, Void, FileContent> getIndexer() {
        return INDEXER;
    }

    @Override
    public KeyDescriptor<String> getKeyDescriptor() {
        return EnumeratorStringDescriptor.INSTANCE;
    }

    @Override
    public FileBasedIndex.InputFilter getInputFilter() {
        return new DefaultFileTypeSpecificInputFilter(AngelScriptFileType.INSTANCE, AngelScriptPredefinedFileType.INSTANCE);
    }

    @Override
    public boolean dependsOnFileContent() {
        return true;
    }

    @Override
    public int getVersion() {
        return 1;
    }
}
