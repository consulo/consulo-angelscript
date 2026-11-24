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
import consulo.cpp.lang.CHeaderFileType;
import consulo.cpp.lang.CPPHeaderFileType;
import consulo.cpp.lang.CPPSourceFileType;
import consulo.index.io.DataIndexer;
import consulo.index.io.EnumeratorStringDescriptor;
import consulo.index.io.ID;
import consulo.index.io.KeyDescriptor;
import consulo.index.io.data.DataExternalizer;
import consulo.index.io.data.IOUtil;
import consulo.language.psi.stub.DefaultFileTypeSpecificInputFilter;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.language.psi.stub.FileBasedIndexExtension;
import consulo.language.psi.stub.FileContent;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What the C++ of an Unreal Engine project gives its Angelscript, by the name of what holds it: the reflected types,
 * functions and properties of the headers, and the binds of Hazelight's {@code Bind_*.cpp}. The text is read, not
 * parsed: an engine has thousands of headers.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class UnrealScriptIndex extends FileBasedIndexExtension<String, List<UnrealScriptEntry>> {
    public static final ID<String, List<UnrealScriptEntry>> NAME = ID.create("AngelScriptUnrealIndex");

    private static final DataIndexer<String, List<UnrealScriptEntry>, FileContent> INDEXER = content -> {
        CharSequence text = content.getContentAsText();
        Map<String, List<UnrealScriptEntry>> entries = new HashMap<>();
        if (contains(text, "UCLASS") || contains(text, "USTRUCT") || contains(text, "UENUM")) {
            merge(entries, UnrealHeaderScanner.scan(text));
        }
        if (contains(text, "FAngelscriptBinds")) {
            merge(entries, AngelscriptBindScanner.scan(text));
        }
        return entries;
    };

    private static final DataExternalizer<List<UnrealScriptEntry>> EXTERNALIZER = new DataExternalizer<>() {
        @Override
        public void save(DataOutput out, List<UnrealScriptEntry> value) throws IOException {
            out.writeInt(value.size());
            for (UnrealScriptEntry entry : value) {
                out.writeByte(entry.kind().ordinal());
                IOUtil.writeUTF(out, entry.text());
                out.writeInt(entry.offset());
            }
        }

        @Override
        public List<UnrealScriptEntry> read(DataInput in) throws IOException {
            int size = in.readInt();
            List<UnrealScriptEntry> entries = new ArrayList<>(size);
            UnrealScriptEntry.Kind[] kinds = UnrealScriptEntry.Kind.values();
            for (int i = 0; i < size; i++) {
                UnrealScriptEntry.Kind kind = kinds[in.readByte()];
                entries.add(new UnrealScriptEntry(kind, IOUtil.readUTF(in), in.readInt()));
            }
            return entries;
        }
    };

    private static boolean contains(CharSequence text, String word) {
        return text.toString().contains(word);
    }

    private static void merge(Map<String, List<UnrealScriptEntry>> into, Map<String, List<UnrealScriptEntry>> entries) {
        for (Map.Entry<String, List<UnrealScriptEntry>> entry : entries.entrySet()) {
            into.computeIfAbsent(entry.getKey(), it -> new ArrayList<>()).addAll(entry.getValue());
        }
    }

    @Override
    public ID<String, List<UnrealScriptEntry>> getName() {
        return NAME;
    }

    @Override
    public DataIndexer<String, List<UnrealScriptEntry>, FileContent> getIndexer() {
        return INDEXER;
    }

    @Override
    public KeyDescriptor<String> getKeyDescriptor() {
        return EnumeratorStringDescriptor.INSTANCE;
    }

    @Override
    public DataExternalizer<List<UnrealScriptEntry>> getValueExternalizer() {
        return EXTERNALIZER;
    }

    @Override
    public FileBasedIndex.InputFilter getInputFilter() {
        return new DefaultFileTypeSpecificInputFilter(CHeaderFileType.INSTANCE, CPPHeaderFileType.INSTANCE, CPPSourceFileType.INSTANCE);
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
