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
package consulo.angelscript.parser;

import consulo.angelscript.fileType.AngelScriptFileType;
import consulo.angelscript.fileType.AngelScriptPredefinedFileType;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.file.LanguageFileType;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiErrorElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiRecursiveElementVisitor;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Scripts - of Hazelight's Angelscript for Unreal Engine too - and a predefined file parse without errors; {@code Errors.as} reports them. A test reads
 * {@code parsing/<Name>.as}, or {@code parsing/<Name>.as.predefined} for {@code testPredefined}.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptParsingTest extends SimpleParsingTest<Object> {
    public AngelScriptParsingTest() {
        super("parsing", "as");
    }

    @Test
    public void testDeclarations(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testStatements(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testUnreal(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testPredefined(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testErrors(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object testContext) {
        return isPredefined(context) ? AngelScriptPredefinedFileType.INSTANCE : AngelScriptFileType.INSTANCE;
    }

    @Override
    protected String loadText(Context context, Object testContext, String extension) throws Exception {
        return super.loadText(context, testContext, isPredefined(context) ? extension + ".predefined" : extension);
    }

    @RequiredReadAction
    @Override
    protected void checkResult(Context context, @Nullable Object testContext, PsiFile file) {
        List<String> errors = new ArrayList<>();
        file.accept(new PsiRecursiveElementVisitor() {
            @Override
            public void visitElement(PsiElement element) {
                if (element instanceof PsiErrorElement error) {
                    errors.add(file.getText().substring(0, error.getTextOffset()).split("\n", -1).length + ": "
                        + error.getErrorDescription());
                }
                super.visitElement(element);
            }
        });
        if (testName(context).equals("Errors")) {
            Assertions.assertFalse(errors.isEmpty(), "broken code parsed without errors");
        }
        else {
            Assertions.assertEquals(List.of(), errors);
        }
    }

    private static boolean isPredefined(Context context) {
        return testName(context).equals("Predefined");
    }

    private static String testName(Context context) {
        return context.testInfo().getTestMethod().orElseThrow().getName().substring("test".length());
    }
}
