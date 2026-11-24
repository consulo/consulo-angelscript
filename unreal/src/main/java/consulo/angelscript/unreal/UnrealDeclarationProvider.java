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

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.AngelScriptSourcePosition;
import consulo.angelscript.psi.resolve.AngelScriptDeclarationProvider;
import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.util.CachedValueProvider;
import consulo.application.util.CachedValuesManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFileFactory;
import consulo.language.psi.PsiModificationTracker;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.project.DumbService;
import consulo.project.Project;
import consulo.util.dataholder.Key;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The declarations Unreal Engine gives the Angelscript of a project: for a name, the entries of the
 * {@link UnrealScriptIndex} under it are written out as AngelScript - a class with its members, a namespace with its
 * functions, an enum - and parsed, once per change of PSI. Only what is asked for is written: an engine reflects
 * thousands of types. A declaration navigates to its C++.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class UnrealDeclarationProvider implements AngelScriptDeclarationProvider {
    /**
     * Marks a file this provider wrote: what it refers to - a base class, a parameter type - is Unreal's too.
     */
    private static final Key<Boolean> GENERATED = Key.create("UnrealDeclarationProvider.GENERATED");

    private static final CachedValueProvider<Map<String, Optional<AngelScriptFile>>> FILES =
        () -> CachedValueProvider.Result.create(new ConcurrentHashMap<>(), PsiModificationTracker.MODIFICATION_COUNT);

    @Override
    public List<PsiElement> find(AngelScriptFile from, String path, String name) {
        AngelScriptFile file = fileFor(from, path.isEmpty() ? name : firstSegment(path));
        return file == null ? List.of() : AngelScriptDeclarations.findInFile(file, path, name);
    }

    @Override
    public List<PsiElement> declarationsIn(AngelScriptFile from, String path) {
        // the global namespace of an engine is too large to write out
        if (path.isEmpty()) {
            return List.of();
        }
        AngelScriptFile file = fileFor(from, firstSegment(path));
        return file == null ? List.of() : AngelScriptDeclarations.declarationsInFile(file, path);
    }

    private static String firstSegment(String path) {
        int separator = path.indexOf("::");
        return separator < 0 ? path : path.substring(0, separator);
    }

    private static @Nullable AngelScriptFile fileFor(AngelScriptFile from, String key) {
        Project project = from.getProject();
        if (from.getUserData(GENERATED) == null && !AngelScriptDeclarations.seesAllScripts(from) || DumbService.isDumb(project)) {
            return null;
        }
        Map<String, Optional<AngelScriptFile>> files = CachedValuesManager.getManager(project).getCachedValue(project, FILES);
        return files.computeIfAbsent(key, it -> Optional.ofNullable(generate(project, it))).orElse(null);
    }

    private static AngelScriptSourcePosition position(Map<UnrealScriptEntry, String> sources, UnrealScriptEntry entry) {
        return new AngelScriptSourcePosition(Objects.requireNonNullElse(sources.get(entry), ""), entry.offset());
    }

    private static @Nullable AngelScriptFile generate(Project project, String key) {
        List<UnrealScriptEntry> types = new ArrayList<>();
        List<UnrealScriptEntry> members = new ArrayList<>();
        List<UnrealScriptEntry> namespaceMembers = new ArrayList<>();
        List<UnrealScriptEntry> globals = new ArrayList<>();
        Map<UnrealScriptEntry, String> sources = new IdentityHashMap<>();
        FileBasedIndex.getInstance().processValues(UnrealScriptIndex.NAME, key, null, (VirtualFile file, List<UnrealScriptEntry> entries) -> {
            for (UnrealScriptEntry entry : entries) {
                sources.put(entry, file.getUrl());
                switch (entry.kind()) {
                    case TYPE -> types.add(entry);
                    case MEMBER -> members.add(entry);
                    case NAMESPACE_MEMBER -> namespaceMembers.add(entry);
                    case GLOBAL -> globals.add(entry);
                }
            }
            return true;
        }, GlobalSearchScope.allScope(project));
        if (sources.isEmpty()) {
            return null;
        }

        StringBuilder text = new StringBuilder("// What Unreal Engine gives Angelscript as ").append(key).append(", written from its C++.\n");
        TreeMap<Integer, AngelScriptSourcePosition> positions = new TreeMap<>();
        if (!types.isEmpty() || !members.isEmpty()) {
            UnrealScriptEntry head = types.isEmpty() ? null : types.get(0);
            if (head != null) {
                positions.put(text.length(), position(sources, head));
            }
            text.append(head == null ? "class " + key : head.text()).append("\n{\n");
            for (UnrealScriptEntry member : members) {
                positions.put(text.length(), position(sources, member));
                text.append("    ").append(member.text()).append('\n');
            }
            text.append("}\n");
        }
        if (!namespaceMembers.isEmpty()) {
            text.append("namespace ").append(key).append("\n{\n");
            for (UnrealScriptEntry member : namespaceMembers) {
                positions.put(text.length(), position(sources, member));
                text.append("    ").append(member.text()).append('\n');
            }
            text.append("}\n");
        }
        for (UnrealScriptEntry global : globals) {
            positions.put(text.length(), position(sources, global));
            text.append(global.text()).append('\n');
        }

        if (!(PsiFileFactory.getInstance(project).createFileFromText(key + ".as", AngelScriptLanguage.INSTANCE, text) instanceof AngelScriptFile file)) {
            return null;
        }
        file.putUserData(GENERATED, Boolean.TRUE);
        file.putUserData(AngelScriptFile.SOURCE_POSITIONS, positions);
        return file;
    }
}
