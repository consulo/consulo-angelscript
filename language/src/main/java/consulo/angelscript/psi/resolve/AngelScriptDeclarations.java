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

import consulo.angelscript.fileType.AngelScriptPredefinedFileType;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptEnumConstant;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptIncludeDirective;
import consulo.angelscript.psi.AngelScriptNamespaceDeclaration;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.stub.index.AngelScriptIndexKeys;
import consulo.angelscript.psi.AngelScriptTypedefDeclaration;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVariableDeclaration;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.application.Application;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.PsiRecursiveElementWalkingVisitor;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.search.FileTypeIndex;
import consulo.language.psi.stub.StubIndex;
import consulo.language.psi.util.LanguageCachedValueUtil;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.project.DumbService;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The declarations of a file by namespace and name, and the files a script sees.
 * <p>
 * A namespace path is its names joined with {@code ::}, the global namespace the empty one. An enum constant is
 * declared both in the namespace of its enum and in the enum, as AngelScript reads {@code Red} and {@code Color::Red}
 * alike.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptDeclarations {
    private AngelScriptDeclarations() {
    }

    /**
     * The declarations named {@code name} in the namespace {@code path} which {@code from} sees: of the files it sees,
     * of every file the index finds declaring the name when it sees all scripts, and of the
     * {@link AngelScriptDeclarationProvider}s.
     */
    public static List<PsiElement> find(AngelScriptFile from, String path, String name) {
        List<PsiElement> result = new ArrayList<>();
        Set<AngelScriptFile> searched = new LinkedHashSet<>(visibleFiles(from));
        for (AngelScriptFile file : searched) {
            result.addAll(findInFile(file, path, name));
        }
        if (seesAllScripts(from)) {
            for (AngelScriptFile file : indexedFiles(from.getProject(), Set.of(key(path, name)))) {
                if (searched.add(file)) {
                    result.addAll(findInFile(file, path, name));
                }
            }
        }
        for (AngelScriptDeclarationProvider provider : Application.get().getExtensionPoint(AngelScriptDeclarationProvider.class).getExtensionList()) {
            result.addAll(provider.find(from, path, name));
        }
        return result;
    }

    /**
     * All declarations in the namespace {@code path} which {@code from} sees - its namespaces, those in it, too.
     */
    public static List<PsiElement> declarationsIn(AngelScriptFile from, String path) {
        List<PsiElement> result = new ArrayList<>();
        Set<AngelScriptFile> searched = new LinkedHashSet<>(visibleFiles(from));
        if (seesAllScripts(from)) {
            Project project = from.getProject();
            if (!DumbService.isDumb(project)) {
                String prefix = path + "#";
                Set<String> keys = new LinkedHashSet<>();
                StubIndex.getInstance().processAllKeys(AngelScriptIndexKeys.DECLARATION, project, key -> {
                    if (key.startsWith(prefix)) {
                        keys.add(key);
                    }
                    return true;
                });
                searched.addAll(indexedFiles(project, keys));
            }
        }
        for (AngelScriptFile file : searched) {
            for (PsiElement element : declarationsInFile(file, path)) {
                if (!result.contains(element)) {
                    result.add(element);
                }
            }
        }
        for (AngelScriptDeclarationProvider provider : Application.get().getExtensionPoint(AngelScriptDeclarationProvider.class).getExtensionList()) {
            result.addAll(provider.declarationsIn(from, path));
        }
        return result;
    }

    /**
     * Whether {@code file} sees every script of its module, as {@link AngelScriptVisibilityProvider} tells.
     */
    public static boolean seesAllScripts(AngelScriptFile file) {
        return LanguageCachedValueUtil.getProjectPsiDependentCache(file, it -> it.getViewProvider().isPhysical()
            && Application.get().getExtensionPoint(AngelScriptVisibilityProvider.class).anyMatchSafe(provider -> provider.seesAllScripts(it)));
    }

    /**
     * The files of {@code project} declaring any of {@code keys}, by the stub index.
     */
    public static List<AngelScriptFile> indexedFiles(Project project, Set<String> keys) {
        if (keys.isEmpty() || DumbService.isDumb(project)) {
            return List.of();
        }
        Set<AngelScriptFile> files = new LinkedHashSet<>();
        GlobalSearchScope scope = GlobalSearchScope.allScope(project);
        for (String key : keys) {
            StubIndex.getInstance().processElements(AngelScriptIndexKeys.DECLARATION, key, project, scope, PsiElement.class, element -> {
                if (element.getContainingFile() instanceof AngelScriptFile file) {
                    files.add(file);
                }
                return true;
            });
        }
        return List.copyOf(files);
    }

    /**
     * The declarations of {@code file} named {@code name} in the namespace {@code path}.
     */
    public static List<PsiElement> findInFile(AngelScriptFile file, String path, String name) {
        return declarationsOf(file).getOrDefault(key(path, name), List.of());
    }

    /**
     * All declarations of {@code file} in the namespace {@code path} - its namespaces, those in it, too.
     */
    public static List<PsiElement> declarationsInFile(AngelScriptFile file, String path) {
        String prefix = path + "#";
        List<PsiElement> result = new ArrayList<>();
        for (Map.Entry<String, List<PsiElement>> entry : declarationsOf(file).entrySet()) {
            if (entry.getKey().startsWith(prefix)) {
                for (PsiElement element : entry.getValue()) {
                    if (!result.contains(element)) {
                        result.add(element);
                    }
                }
            }
        }
        return result;
    }

    /**
     * {@code path::segment}
     */
    public static String childPath(String path, String segment) {
        return path.isEmpty() ? segment : path + "::" + segment;
    }

    /**
     * The path of the namespaces around {@code place}.
     */
    public static String namespacePath(PsiElement place) {
        List<String> segments = new ArrayList<>();
        for (PsiElement parent = place.getParent(); parent != null && !(parent instanceof PsiFile); parent = parent.getParent()) {
            if (parent instanceof AngelScriptNamespaceDeclaration namespace) {
                segments.addAll(0, namespace.getSegments());
            }
        }
        return String.join("::", segments);
    }

    /**
     * Where {@code declaration} is declared, for its presentation: the namespaces, classes and enums around it -
     * {@code geo::Point} - read through the parents of the stubs, without the tree.
     */
    public static String containerName(PsiElement declaration) {
        List<String> segments = new ArrayList<>();
        for (PsiElement parent = declaration.getParent(); parent != null && !(parent instanceof PsiFile); parent = parent.getParent()) {
            if (parent instanceof AngelScriptNamespaceDeclaration namespace) {
                segments.addAll(0, namespace.getSegments());
            }
            else if ((parent instanceof AngelScriptClassDeclaration || parent instanceof AngelScriptEnumDeclaration)
                && parent instanceof PsiNamedElement named && named.getName() != null) {
                segments.add(0, named.getName());
            }
        }
        return String.join("::", segments);
    }

    /**
     * What a script sees: itself, what it includes, transitively, and the predefined files of the project - the
     * declarations the host application registers.
     */
    public static List<AngelScriptFile> visibleFiles(AngelScriptFile file) {
        return LanguageCachedValueUtil.getProjectPsiDependentCache(file, AngelScriptDeclarations::computeVisibleFiles);
    }

    private static List<AngelScriptFile> computeVisibleFiles(AngelScriptFile file) {
        Set<AngelScriptFile> files = new LinkedHashSet<>();
        Deque<AngelScriptFile> queue = new ArrayDeque<>();
        files.add(file);
        queue.add(file);
        while (!queue.isEmpty()) {
            AngelScriptFile next = queue.poll();
            for (AngelScriptIncludeDirective include : PsiTreeUtil.findChildrenOfType(next, AngelScriptIncludeDirective.class)) {
                if (include.resolveFile() instanceof AngelScriptFile included && files.add(included)) {
                    queue.add(included);
                }
            }
        }

        Project project = file.getProject();
        // a file of no project, made from text, sees no other
        if (file.getViewProvider().isPhysical() && !DumbService.isDumb(project)) {
            PsiManager manager = PsiManager.getInstance(project);
            for (VirtualFile virtualFile : FileTypeIndex.getFiles(AngelScriptPredefinedFileType.INSTANCE, GlobalSearchScope.allScope(project))) {
                if (manager.findFile(virtualFile) instanceof AngelScriptFile predefined) {
                    files.add(predefined);
                }
            }
        }
        return List.copyOf(files);
    }

    /**
     * The namespaces of the {@code using namespace} lines of {@code file} - of its blocks and namespaces too.
     */
    public static List<String> usedNamespaces(AngelScriptFile file) {
        return LanguageCachedValueUtil.getProjectPsiDependentCache(file, it -> {
            List<String> used = new ArrayList<>();
            it.accept(new PsiRecursiveElementWalkingVisitor() {
                @Override
                public void visitElement(PsiElement element) {
                    if (element.getNode().getElementType() == AngelScriptElements.USING_NAMESPACE) {
                        used.add(String.join("::", AngelScriptPsiUtil.identifiers(element)));
                    }
                    super.visitElement(element);
                }
            });
            return used;
        });
    }

    private static Map<String, List<PsiElement>> declarationsOf(AngelScriptFile file) {
        return LanguageCachedValueUtil.getProjectPsiDependentCache(file, it -> {
            Map<String, List<PsiElement>> declarations = new HashMap<>();
            collect(it, "", declarations);
            return declarations;
        });
    }

    private static void collect(PsiElement container, String path, Map<String, List<PsiElement>> declarations) {
        // from the stubs while the file has no tree
        for (PsiElement child : AngelScriptPsiUtil.declarationChildren(container, PsiElement.class)) {
            if (child instanceof AngelScriptNamespaceDeclaration namespace) {
                String inner = path;
                for (String segment : namespace.getSegments()) {
                    add(declarations, inner, segment, namespace);
                    inner = childPath(inner, segment);
                }
                collect(namespace, inner, declarations);
            }
            else if (child instanceof AngelScriptEnumDeclaration enumDeclaration) {
                add(declarations, path, enumDeclaration);
                String name = enumDeclaration.getName();
                for (AngelScriptEnumConstant constant : enumDeclaration.getConstants()) {
                    add(declarations, path, constant);
                    if (name != null) {
                        add(declarations, childPath(path, name), constant);
                    }
                }
            }
            else if (child instanceof AngelScriptVariableDeclaration declaration) {
                for (AngelScriptVariable variable : declaration.getVariables()) {
                    add(declarations, path, variable);
                }
            }
            else if (child instanceof AngelScriptClassDeclaration
                || child instanceof AngelScriptFunctionDeclaration
                || child instanceof AngelScriptTypedefDeclaration
                || child instanceof AngelScriptVirtualProperty) {
                add(declarations, path, (PsiNamedElement) child);
            }
        }
    }

    private static void add(Map<String, List<PsiElement>> declarations, String path, PsiNamedElement element) {
        String name = element.getName();
        if (name != null) {
            add(declarations, path, name, element);
        }
    }

    private static void add(Map<String, List<PsiElement>> declarations, String path, String name, PsiElement element) {
        declarations.computeIfAbsent(key(path, name), it -> new ArrayList<>()).add(element);
    }

    /**
     * {@code a::b#Name}: the namespace path and the name.
     */
    public static String key(String path, String name) {
        return path + "#" + name;
    }

    /**
     * The name of a key, {@code Name} of {@code a::b#Name}.
     */
    public static String nameOf(String key) {
        return key.substring(key.indexOf('#') + 1);
    }

    /**
     * The namespace path of a key, {@code a::b} of {@code a::b#Name}.
     */
    public static String pathOf(String key) {
        return key.substring(0, key.indexOf('#'));
    }
}
