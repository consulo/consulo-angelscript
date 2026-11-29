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
package consulo.angelscript.it;

import consulo.angelscript.psi.AngelScriptAccess;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.AngelScriptNamedElement;
import consulo.angelscript.psi.impl.AngelScriptStubElementImpl;
import consulo.angelscript.psi.resolve.AngelScriptDeclarations;
import consulo.angelscript.psi.stub.AngelScriptDeclarationFlags;
import consulo.angelscript.psi.stub.AngelScriptDeclarationStub;
import consulo.angelscript.psi.stub.index.AngelScriptIndexKeys;
import consulo.application.Application;
import consulo.application.ReadAction;
import consulo.application.WriteAction;
import consulo.it.AllowLogError;
import consulo.it.HeadlessApplicationExtension;
import consulo.language.icon.IconDescriptorUpdaters;
import consulo.language.impl.psi.PsiFileImpl;
import consulo.language.psi.PsiManager;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.stub.StubIndex;
import consulo.module.ModifiableModuleModel;
import consulo.navigation.NavigationItem;
import consulo.module.Module;
import consulo.module.ModuleManager;
import consulo.module.content.ModuleRootManager;
import consulo.module.content.layer.ModifiableRootModel;
import consulo.project.DumbService;
import consulo.project.Project;
import consulo.project.ProjectManager;
import consulo.project.ProjectOpenContext;
import consulo.virtualFileSystem.LocalFileSystem;
import consulo.virtualFileSystem.VirtualFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The stubs of a script answer the indexes, the names, the containers, the icons and the declarations of the file
 * without parsing it - and the tree, once parsed, gives the same flags. The messages of the assertions are suppliers:
 * an eager message would build itself from the elements, and parse the file.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
@ExtendWith(HeadlessApplicationExtension.class)
@AllowLogError({
    "consulo.virtualFileSystem.internal.BaseVirtualFileManager",
    "consulo.application.impl.internal.BaseApplication",
    "consulo.ui.ex.impl.internal.action.ActionManagerImpl"
})
public class AngelScriptStubIndexTest {
    private static final long TIMEOUT_SECONDS = 60;

    private static final String SOURCE = """
        namespace geo
        {
            class Point;

            class Point
            {
                private int hidden;
                protected int guarded;
                int x;

                float Length() const { return 0; }
                void Move(int dx) { int local = dx; }
                void Locked() final {}
            }

            final class Sealed {}
            const int Limit = 3;
            int Counter = 0;
            enum Color { Red, Green }
            typedef float real;
            funcdef void Callback(int);
        }

        external shared class Remote;
        import void Imported() from "other";

        void Main()
        {
            int local = 0;
        }
        """;

    @Test
    public void declarationsAreIndexedWithoutParsing(Application application, ProjectManager projectManager) throws Exception {
        Path directory = Files.createTempDirectory("consulo-angelscript-it-stubs");
        Path source = directory.resolve("shapes.as");
        Files.writeString(source, SOURCE);

        Project project = openProject(application, projectManager, directory);
        VirtualFile virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(source);
        assertNotNull(virtualFile);

        ReadAction.run(() -> {
            GlobalSearchScope scope = GlobalSearchScope.fileScope(project, virtualFile);
            AngelScriptFile file = (AngelScriptFile) PsiManager.getInstance(project).findFile(virtualFile);
            assertNotNull(file);
            assertFalse(isLoaded(file), "nothing has parsed the file yet");

            Collection<String> types = StubIndex.getInstance().getAllKeys(AngelScriptIndexKeys.TYPE_NAME, project);
            assertTrue(types.containsAll(List.of("Point", "Sealed", "Color", "real", "Callback")), types::toString);
            Collection<String> symbols = StubIndex.getInstance().getAllKeys(AngelScriptIndexKeys.SYMBOL_NAME, project);
            assertTrue(symbols.containsAll(List.of("hidden", "x", "Length", "Move", "Limit", "Counter", "Red", "Main")), symbols::toString);

            // a forward declaration keeps a stub, but the names are its definition's
            assertTrue(elements(AngelScriptIndexKeys.TYPE_NAME, "Remote", project, scope).isEmpty(), "external shared class Remote;");
            assertTrue(elements(AngelScriptIndexKeys.SYMBOL_NAME, "Imported", project, scope).isEmpty(), "an import");
            assertTrue(elements(AngelScriptIndexKeys.SYMBOL_NAME, "local", project, scope).isEmpty(), "a local has no stub");
            AngelScriptStubElementImpl<?> point = single(AngelScriptIndexKeys.TYPE_NAME, "Point", project, scope);
            assertFalse(isLoaded(file), "the index answers from the stubs");

            // the presentation
            assertEquals("Point", ((PsiNamedElement) point).getName());
            assertEquals("geo", AngelScriptDeclarations.containerName(point));
            AngelScriptStubElementImpl<?> move = single(AngelScriptIndexKeys.SYMBOL_NAME, "Move", project, scope);
            assertEquals("geo::Point", AngelScriptDeclarations.containerName(move));
            assertEquals("geo", ((NavigationItem) point).getPresentation().getLocationString());
            assertFalse(isLoaded(file), "the name and the container come of the stubs");

            // the declarations of the file
            List<String> declared = new ArrayList<>();
            for (AngelScriptNamedElement declaration : file.getDeclarations()) {
                declared.add(String.valueOf(declaration.getName()));
            }
            assertEquals(List.of("geo", "Remote", "Imported", "Main"), declared);
            assertFalse(isLoaded(file), "the declarations of the file come of its stubs");

            // the icons of a Go to Class item, a project view node and the file
            assertNotNull(IconDescriptorUpdaters.getIcon(point, 0));
            assertNotNull(IconDescriptorUpdaters.getIcon(move, 0));
            IconDescriptorUpdaters.getIcon(file, 0);
            assertFalse(isLoaded(file), "the icons come of the stubs");

            // the access of a member, and none of what is no member
            assertEquals(AngelScriptAccess.PRIVATE, single(AngelScriptIndexKeys.SYMBOL_NAME, "hidden", project, scope).getAccess());
            assertEquals(AngelScriptAccess.PROTECTED, single(AngelScriptIndexKeys.SYMBOL_NAME, "guarded", project, scope).getAccess());
            assertEquals(AngelScriptAccess.PUBLIC, single(AngelScriptIndexKeys.SYMBOL_NAME, "x", project, scope).getAccess());
            assertEquals(null, single(AngelScriptIndexKeys.SYMBOL_NAME, "Limit", project, scope).getAccess());
            assertEquals(null, single(AngelScriptIndexKeys.SYMBOL_NAME, "Main", project, scope).getAccess());
            assertFalse(isLoaded(file), "the access comes of the stubs");

            // the final mark of what cannot change
            assertTrue(isConstant(single(AngelScriptIndexKeys.SYMBOL_NAME, "Length", project, scope)), "a const method");
            assertTrue(isConstant(single(AngelScriptIndexKeys.SYMBOL_NAME, "Locked", project, scope)), "a final method");
            assertTrue(isConstant(single(AngelScriptIndexKeys.TYPE_NAME, "Sealed", project, scope)), "a final class");
            assertTrue(isConstant(single(AngelScriptIndexKeys.SYMBOL_NAME, "Limit", project, scope)), "a const variable");
            assertFalse(isConstant(single(AngelScriptIndexKeys.SYMBOL_NAME, "Counter", project, scope)));
            assertFalse(isConstant(move));
            assertFalse(isLoaded(file), "the marks come of the stubs");

            // the tree, parsed now, is bound to the elements of the stubs and gives the same flags
            int offset = point.getTextOffset();
            assertTrue(isLoaded(file));
            assertEquals(SOURCE.indexOf("Point\n    {"), offset);
            for (String name : List.of("hidden", "guarded", "x", "Length", "Move", "Locked", "Limit", "Counter", "Red", "Main")) {
                AngelScriptStubElementImpl<?> element = single(AngelScriptIndexKeys.SYMBOL_NAME, name, project, scope);
                AngelScriptDeclarationStub<?> stub = element.getGreenStub();
                assertNotNull(stub, name);
                assertEquals(stub.getFlags(), AngelScriptDeclarationFlags.compute(element), name);
            }
            assertEquals(declared.size(), file.getDeclarations().size(), declared::toString);
        });
    }

    private static boolean isLoaded(AngelScriptFile file) {
        return ((PsiFileImpl) file).isContentsLoaded();
    }

    private static boolean isConstant(AngelScriptStubElementImpl<?> element) {
        return element.hasDeclarationFlag(AngelScriptDeclarationStub.CONSTANT);
    }

    private static Collection<PsiNamedElement> elements(consulo.language.psi.stub.StubIndexKey<String, PsiNamedElement> key, String name,
                                                        Project project, GlobalSearchScope scope) {
        return StubIndex.getElements(key, name, project, scope, PsiNamedElement.class);
    }

    private static AngelScriptStubElementImpl<?> single(consulo.language.psi.stub.StubIndexKey<String, PsiNamedElement> key, String name,
                                                       Project project, GlobalSearchScope scope) {
        Collection<PsiNamedElement> elements = elements(key, name, project, scope);
        assertEquals(1, elements.size(), () -> name + ": " + elements.size() + " elements");
        return (AngelScriptStubElementImpl<?>) elements.iterator().next();
    }

    private static Project openProject(Application application, ProjectManager projectManager, Path directory) throws Exception {
        Project project = projectManager.openProjectAsync(directory, application.getLastUIAccess(), new ProjectOpenContext())
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        assertNotNull(project);
        VirtualFile directoryFile = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(directory);
        assertNotNull(directoryFile);
        WriteAction.run(() -> {
            ModifiableModuleModel moduleModel = ModuleManager.getInstance(project).getModifiableModel();
            Module module = moduleModel.newModule("main", directory.toString());
            moduleModel.commit();
            ModifiableRootModel rootModel = ModuleRootManager.getInstance(module).getModifiableModel();
            rootModel.addContentEntry(directoryFile);
            rootModel.commit();
        });
        CountDownLatch smart = new CountDownLatch(1);
        DumbService.getInstance(project).runWhenSmart(smart::countDown);
        assertTrue(smart.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "project must reach smart mode");
        return project;
    }
}
