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

import consulo.angelscript.lexer.AngelScriptTokens;
import consulo.angelscript.psi.AngelScriptClassDeclaration;
import consulo.angelscript.psi.AngelScriptElements;
import consulo.angelscript.psi.AngelScriptEnumConstant;
import consulo.angelscript.psi.AngelScriptEnumDeclaration;
import consulo.angelscript.psi.AngelScriptFile;
import consulo.angelscript.psi.AngelScriptFunctionDeclaration;
import consulo.angelscript.psi.AngelScriptNamespaceDeclaration;
import consulo.angelscript.psi.AngelScriptParameter;
import consulo.angelscript.psi.AngelScriptPsiUtil;
import consulo.angelscript.psi.AngelScriptTemplateParameter;
import consulo.angelscript.psi.AngelScriptTypeReference;
import consulo.angelscript.psi.AngelScriptTypedefDeclaration;
import consulo.angelscript.psi.AngelScriptVariable;
import consulo.angelscript.psi.AngelScriptVariableDeclaration;
import consulo.angelscript.psi.AngelScriptVirtualProperty;
import consulo.language.ast.IElementType;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.PsiReference;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * What a name means, by the rules of AngelScript: the scopes around it from the innermost - a block, a function, a
 * class with its bases - then its namespace and the ones around it, then the namespaces of {@code using namespace},
 * in the files the script sees.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public final class AngelScriptResolver {
    public static final Predicate<PsiElement> TYPES = AngelScriptResolver::isType;
    public static final Predicate<PsiElement> TYPES_AND_NAMESPACES = element -> isType(element) || isNamespace(element);
    public static final Predicate<PsiElement> ANY = element -> isValue(element) || isType(element) || isNamespace(element);

    private AngelScriptResolver() {
    }

    /**
     * A class, an interface, an enum, a typedef, a funcdef or a template parameter.
     */
    public static boolean isType(PsiElement element) {
        return element instanceof AngelScriptClassDeclaration
            || element instanceof AngelScriptEnumDeclaration
            || element instanceof AngelScriptTypedefDeclaration
            || element instanceof AngelScriptTemplateParameter
            || element instanceof AngelScriptFunctionDeclaration function && function.isFuncdef();
    }

    public static boolean isNamespace(PsiElement element) {
        return element instanceof AngelScriptNamespaceDeclaration;
    }

    /**
     * A variable, a parameter, a virtual property, an enum constant or a function.
     */
    public static boolean isValue(PsiElement element) {
        return element instanceof AngelScriptVariable
            || element instanceof AngelScriptParameter
            || element instanceof AngelScriptVirtualProperty
            || element instanceof AngelScriptEnumConstant
            || element instanceof AngelScriptFunctionDeclaration function && !function.isFuncdef();
    }

    /**
     * A name without a qualifier, seen from {@code place}.
     */
    public static List<PsiElement> resolveName(String name, PsiElement place, Predicate<PsiElement> filter) {
        List<PsiElement> result = new ArrayList<>();
        PsiElement child = place;
        for (PsiElement scope = place.getParent(); scope != null && !(scope instanceof PsiFile); child = scope, scope = scope.getParent()) {
            collectScope(scope, child, name::equals, accessorsOf(name), filter, result);
            if (!result.isEmpty()) {
                return result;
            }
        }
        return resolveInNamespaces(List.of(), false, name, place, filter);
    }

    /**
     * Every declaration a name at {@code place} may mean, for completion: those of the scopes around, the innermost
     * first, then those of the namespaces searched.
     */
    public static List<PsiElement> collectVariants(PsiElement place, Predicate<PsiElement> filter) {
        List<PsiElement> result = new ArrayList<>();
        PsiElement child = place;
        for (PsiElement scope = place.getParent(); scope != null && !(scope instanceof PsiFile); child = scope, scope = scope.getParent()) {
            collectScope(scope, child, name -> true, name -> false, filter, result);
        }
        result.addAll(collectNamespaceVariants(List.of(), false, place, filter));
        return result;
    }

    /**
     * Every declaration of the namespace {@code a::b} - or of the class {@code a::b} - for completion after
     * {@code a::b::}.
     */
    public static List<PsiElement> collectNamespaceVariants(List<String> qualifier, boolean global, PsiElement place, Predicate<PsiElement> filter) {
        if (!(place.getContainingFile() instanceof AngelScriptFile file)) {
            return List.of();
        }

        List<PsiElement> result = new ArrayList<>();
        String qualifierPath = String.join("::", qualifier);
        for (String namespace : searchedNamespaces(place, global)) {
            String path = qualifierPath.isEmpty() ? namespace : AngelScriptDeclarations.childPath(namespace, qualifierPath);
            for (PsiElement element : AngelScriptDeclarations.declarationsIn(file, path)) {
                if (filter.test(element) && !result.contains(element)) {
                    result.add(element);
                }
            }
            if (!qualifierPath.isEmpty() && !result.isEmpty()) {
                return result;
            }
        }

        if (!qualifier.isEmpty()) {
            List<String> outer = qualifier.subList(0, qualifier.size() - 1);
            for (PsiElement type : resolveInNamespaces(outer, global, qualifier.get(qualifier.size() - 1), place, TYPES)) {
                if (type instanceof AngelScriptClassDeclaration classDeclaration) {
                    result.addAll(collectMembers(classDeclaration, filter));
                }
            }
        }
        return result;
    }

    /**
     * {@code a::b::name}: the namespace {@code a::b} inside the namespaces around {@code place}, the innermost first,
     * or the global one alone for {@code ::a::b::name} - and when there is no such namespace, a member of the class
     * {@code a::b}, as {@code Base::Method}.
     */
    public static List<PsiElement> resolveInNamespaces(List<String> qualifier, boolean global, String name, PsiElement place,
                                                       Predicate<PsiElement> filter) {
        if (!(place.getContainingFile() instanceof AngelScriptFile file)) {
            return List.of();
        }

        String qualifierPath = String.join("::", qualifier);
        for (String namespace : searchedNamespaces(place, global)) {
            String path = qualifierPath.isEmpty() ? namespace : AngelScriptDeclarations.childPath(namespace, qualifierPath);
            List<PsiElement> found = new ArrayList<>();
            for (PsiElement element : AngelScriptDeclarations.find(file, path, name)) {
                if (filter.test(element)) {
                    found.add(element);
                }
            }
            if (!found.isEmpty()) {
                return found;
            }
        }

        if (!qualifier.isEmpty()) {
            List<String> outer = qualifier.subList(0, qualifier.size() - 1);
            for (PsiElement type : resolveInNamespaces(outer, global, qualifier.get(qualifier.size() - 1), place, TYPES)) {
                if (type instanceof AngelScriptClassDeclaration classDeclaration) {
                    List<PsiElement> members = members(classDeclaration, name, filter);
                    if (!members.isEmpty()) {
                        return members;
                    }
                }
            }
        }
        return List.of();
    }

    /**
     * The namespace around {@code place} and those around it, the innermost first, then the namespaces of
     * {@code using namespace} in its file.
     */
    private static List<String> searchedNamespaces(PsiElement place, boolean global) {
        if (global) {
            return List.of("");
        }

        List<String> namespaces = new ArrayList<>();
        String path = AngelScriptDeclarations.namespacePath(place);
        while (true) {
            namespaces.add(path);
            if (path.isEmpty()) {
                break;
            }
            int separator = path.lastIndexOf("::");
            path = separator < 0 ? "" : path.substring(0, separator);
        }
        if (place.getContainingFile() instanceof AngelScriptFile file) {
            for (String used : AngelScriptDeclarations.usedNamespaces(file)) {
                if (!namespaces.contains(used)) {
                    namespaces.add(used);
                }
            }
        }
        return namespaces;
    }

    /**
     * The declarations of {@code scope} visible from {@code child} whose names {@code names} accepts; a method whose
     * name {@code accessors} accepts is the property it is an accessor of.
     */
    private static void collectScope(PsiElement scope, PsiElement child, Predicate<String> names, Predicate<String> accessors,
                                     Predicate<PsiElement> filter, List<PsiElement> result) {
        IElementType type = scope.getNode().getElementType();
        if (type == AngelScriptElements.BLOCK_STATEMENT || type == AngelScriptElements.CASE_CLAUSE || type == AngelScriptElements.FOR_STATEMENT) {
            // the variables declared before
            for (PsiElement statement = scope.getFirstChild(); statement != null && statement != child; statement = statement.getNextSibling()) {
                if (statement instanceof AngelScriptVariableDeclaration declaration) {
                    for (AngelScriptVariable variable : declaration.getVariables()) {
                        addNamed(variable, names, filter, result);
                    }
                }
            }
        }
        else if (type == AngelScriptElements.FOREACH_STATEMENT) {
            for (AngelScriptParameter parameter : AngelScriptPsiUtil.children(scope, AngelScriptParameter.class)) {
                addNamed(parameter, names, filter, result);
            }
        }
        else if (type == AngelScriptElements.LAMBDA_EXPRESSION) {
            PsiElement list = AngelScriptPsiUtil.child(scope, AngelScriptElements.PARAMETER_LIST);
            if (list != null) {
                for (AngelScriptParameter parameter : AngelScriptPsiUtil.children(list, AngelScriptParameter.class)) {
                    addNamed(parameter, names, filter, result);
                }
            }
        }
        else if (type == AngelScriptElements.PROPERTY_ACCESSOR) {
            // the value a setter is given has the type of its property
            if (names.test("value") && AngelScriptPsiUtil.hasToken(scope, AngelScriptTokens.SET_KEYWORD)
                && scope.getParent() instanceof AngelScriptVirtualProperty property && filter.test(property)) {
                result.add(property);
            }
        }
        else if (scope instanceof AngelScriptFunctionDeclaration function && !function.isFuncdef()) {
            for (AngelScriptParameter parameter : function.getParameters()) {
                addNamed(parameter, names, filter, result);
            }
        }
        else if (scope instanceof AngelScriptClassDeclaration classDeclaration) {
            // the bases are named outside the class: its members would need them
            if (child.getNode().getElementType() != AngelScriptElements.SUPER_TYPE_LIST) {
                collectMembers(classDeclaration, names, accessors, filter, result, new HashSet<>());
            }
            for (AngelScriptTemplateParameter parameter : classDeclaration.getTemplateParameters()) {
                addNamed(parameter, names, filter, result);
            }
        }
    }

    /**
     * The members of {@code classDeclaration} named {@code name}, its own first: those of the bases only when it has
     * none. A virtual property declared by accessor methods, {@code get_Length} and {@code set_Length}, is
     * {@code Length}.
     */
    public static List<PsiElement> members(AngelScriptClassDeclaration classDeclaration, String name, Predicate<PsiElement> filter) {
        List<PsiElement> result = new ArrayList<>();
        collectMembers(classDeclaration, name::equals, accessorsOf(name), filter, result, new HashSet<>());
        return result;
    }

    /**
     * All members of {@code classDeclaration} and of its bases, for completion.
     */
    public static List<PsiElement> collectMembers(AngelScriptClassDeclaration classDeclaration, Predicate<PsiElement> filter) {
        List<PsiElement> result = new ArrayList<>();
        collectAllMembers(classDeclaration, filter, result, new HashSet<>());
        return result;
    }

    private static Predicate<String> accessorsOf(String name) {
        String getter = "get_" + name;
        String setter = "set_" + name;
        return memberName -> getter.equals(memberName) || setter.equals(memberName);
    }

    private static void collectMembers(AngelScriptClassDeclaration classDeclaration, Predicate<String> names, Predicate<String> accessors,
                                       Predicate<PsiElement> filter, List<PsiElement> result, Set<AngelScriptClassDeclaration> visited) {
        if (!visited.add(classDeclaration)) {
            return;
        }
        int before = result.size();
        for (PsiElement member : classDeclaration.getMembers()) {
            if (!filter.test(member) || !(member instanceof PsiNamedElement named) || named.getName() == null) {
                continue;
            }
            String memberName = named.getName();
            if (names.test(memberName) || member instanceof AngelScriptFunctionDeclaration && accessors.test(memberName)) {
                result.add(member);
            }
        }
        if (result.size() > before) {
            return;
        }
        for (AngelScriptClassDeclaration base : basesOf(classDeclaration)) {
            collectMembers(base, names, accessors, filter, result, visited);
        }
    }

    private static void collectAllMembers(AngelScriptClassDeclaration classDeclaration, Predicate<PsiElement> filter, List<PsiElement> result,
                                          Set<AngelScriptClassDeclaration> visited) {
        if (!visited.add(classDeclaration)) {
            return;
        }
        for (PsiElement member : classDeclaration.getMembers()) {
            if (filter.test(member)) {
                result.add(member);
            }
        }
        for (AngelScriptClassDeclaration base : basesOf(classDeclaration)) {
            collectAllMembers(base, filter, result, visited);
        }
    }

    private static List<AngelScriptClassDeclaration> basesOf(AngelScriptClassDeclaration classDeclaration) {
        List<AngelScriptClassDeclaration> bases = new ArrayList<>();
        for (AngelScriptTypeReference superType : classDeclaration.getSuperTypeReferences()) {
            PsiReference reference = superType.getReference();
            if (reference != null && reference.resolve() instanceof AngelScriptClassDeclaration base) {
                bases.add(base);
            }
        }
        return bases;
    }

    private static void addNamed(PsiNamedElement element, Predicate<String> names, Predicate<PsiElement> filter, List<PsiElement> result) {
        String name = element.getName();
        if (name != null && names.test(name) && filter.test(element)) {
            result.add(element);
        }
    }
}
