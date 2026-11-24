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

import consulo.angelscript.fileType.AngelScriptFileType;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.file.LanguageFileType;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiReference;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A name after {@code /*ref:key*}{@code /} resolves to the declaration whose name follows {@code /*decl:key*}{@code /};
 * after {@code /*ref:none*}{@code /} it resolves to nothing. A test reads {@code resolve/<Name>.as}.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public class AngelScriptResolveTest extends SimpleParsingTest<Object> {
    private static final Pattern DECLARATION = Pattern.compile("/\\*decl:(\\w+)\\*/");
    private static final Pattern REFERENCE = Pattern.compile("/\\*ref:(\\w+)\\*/");

    public AngelScriptResolveTest() {
        super("resolve", "as");
    }

    @Test
    public void testResolve(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object testContext) {
        return AngelScriptFileType.INSTANCE;
    }

    @RequiredReadAction
    @Override
    protected void checkResult(Context context, @Nullable Object testContext, PsiFile file) {
        String text = file.getText();
        Map<String, Integer> declarations = new HashMap<>();
        Matcher declaration = DECLARATION.matcher(text);
        while (declaration.find()) {
            declarations.put(declaration.group(1), declaration.end());
        }

        List<String> failures = new ArrayList<>();
        Matcher reference = REFERENCE.matcher(text);
        while (reference.find()) {
            String key = reference.group(1);
            String where = "line " + text.substring(0, reference.end()).split("\n", -1).length + " (" + key + ")";
            PsiReference psiReference = file.findReferenceAt(reference.end());
            if (psiReference == null) {
                failures.add(where + ": no reference");
                continue;
            }
            PsiElement target = psiReference.resolve();
            if (key.equals("none")) {
                if (target != null) {
                    failures.add(where + ": resolved to " + target);
                }
            }
            else if (target == null) {
                failures.add(where + ": unresolved");
            }
            else if (!declarations.containsKey(key)) {
                failures.add(where + ": no /*decl:" + key + "*/");
            }
            else if (target.getTextOffset() != declarations.get(key)) {
                failures.add(where + ": resolved to " + target + " at " + target.getTextOffset());
            }
        }
        Assertions.assertEquals(List.of(), failures);
    }
}
