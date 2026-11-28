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
package consulo.angelscript.psi;

import consulo.language.ast.IElementType;

/**
 * The nodes of the tree.
 *
 * @author VISTALL
 * @since 2026-11-22
 */
public interface AngelScriptElements {
    // Declarations
    /**
     * {@code namespace a::b { ... }}
     */
    IElementType NAMESPACE_DECLARATION = new AngelScriptElementType("NAMESPACE_DECLARATION", AngelScriptNamespaceDeclaration::new);
    /**
     * {@code class A : B, I { ... }}, and {@code mixin class}
     */
    IElementType CLASS_DECLARATION = new AngelScriptElementType("CLASS_DECLARATION", AngelScriptClassDeclaration::new);
    /**
     * {@code interface I : J { ... }}
     */
    IElementType INTERFACE_DECLARATION = new AngelScriptElementType("INTERFACE_DECLARATION", AngelScriptClassDeclaration::new);
    /**
     * {@code enum E : uint8 { A, B = 2 }}
     */
    IElementType ENUM_DECLARATION = new AngelScriptElementType("ENUM_DECLARATION", AngelScriptEnumDeclaration::new);
    /**
     * {@code B = 2} of an enum
     */
    IElementType ENUM_CONSTANT = new AngelScriptElementType("ENUM_CONSTANT", AngelScriptEnumConstant::new);
    /**
     * {@code funcdef void Callback(int);}
     */
    IElementType FUNCDEF_DECLARATION = new AngelScriptElementType("FUNCDEF_DECLARATION", AngelScriptFunctionDeclaration::new);
    /**
     * {@code typedef float real;}
     */
    IElementType TYPEDEF_DECLARATION = new AngelScriptElementType("TYPEDEF_DECLARATION", AngelScriptTypedefDeclaration::new);
    /**
     * {@code import void f() from "module";}
     */
    IElementType IMPORT_DECLARATION = new AngelScriptElementType("IMPORT_DECLARATION", AngelScriptFunctionDeclaration::new);
    /**
     * {@code using namespace a::b;}
     */
    IElementType USING_NAMESPACE = new AngelScriptElementType("USING_NAMESPACE");
    /**
     * a function, method, constructor or destructor, with a body or without
     */
    IElementType FUNCTION_DECLARATION = new AngelScriptElementType("FUNCTION_DECLARATION", AngelScriptFunctionDeclaration::new);
    /**
     * {@code const int a = 1, b;} - a global, a member or a local
     */
    IElementType VARIABLE_DECLARATION = new AngelScriptElementType("VARIABLE_DECLARATION", AngelScriptVariableDeclaration::new);
    /**
     * one name of a variable declaration, with its initializer
     */
    IElementType VARIABLE = new AngelScriptElementType("VARIABLE", AngelScriptVariable::new);
    /**
     * {@code int Length { get const { ... } set { ... } }}
     */
    IElementType VIRTUAL_PROPERTY = new AngelScriptElementType("VIRTUAL_PROPERTY", AngelScriptVirtualProperty::new);
    /**
     * the {@code get} or {@code set} of a virtual property
     */
    IElementType PROPERTY_ACCESSOR = new AngelScriptElementType("PROPERTY_ACCESSOR");
    /**
     * {@code shared}, {@code private}, {@code final} and the rest in front of a declaration
     */
    IElementType MODIFIER_LIST = new AngelScriptElementType("MODIFIER_LIST");
    /**
     * {@code [editable]} in front of a declaration, which the host application reads
     */
    IElementType METADATA = new AngelScriptElementType("METADATA");
    /**
     * {@code UPROPERTY(EditAnywhere, Category = "Options")} in front of a declaration, or {@code UMETA(...)} after an
     * enum constant - the specifiers of Hazelight's Angelscript, which Unreal Engine reads
     */
    IElementType SPECIFIER_LIST = new AngelScriptElementType("SPECIFIER_LIST");
    /**
     * {@code access Internal = private, UOther (readonly);} of a class in Hazelight's Angelscript
     */
    IElementType ACCESS_DECLARATION = new AngelScriptElementType("ACCESS_DECLARATION");
    /**
     * {@code access:Internal} in front of a member, which the access declaration of that name restricts
     */
    IElementType ACCESS_MODIFIER = new AngelScriptElementType("ACCESS_MODIFIER");
    /**
     * {@code default Mesh.RelativeLocation = FVector(0, 0, 10);} of a class in Hazelight's Angelscript: a default of a
     * property, of the class or of a component of it
     */
    IElementType DEFAULT_STATEMENT = new AngelScriptElementType("DEFAULT_STATEMENT");
    /**
     * {@code <T, class U>} of a template class, which only the host application registers - a predefined file
     * declares it
     */
    IElementType TEMPLATE_PARAMETER_LIST = new AngelScriptElementType("TEMPLATE_PARAMETER_LIST");
    IElementType TEMPLATE_PARAMETER = new AngelScriptElementType("TEMPLATE_PARAMETER", AngelScriptTemplateParameter::new);
    /**
     * {@code : B, I} of a class or an interface
     */
    IElementType SUPER_TYPE_LIST = new AngelScriptElementType("SUPER_TYPE_LIST");
    /**
     * {@code (int a, const string &in b = "")}
     */
    IElementType PARAMETER_LIST = new AngelScriptElementType("PARAMETER_LIST");
    /**
     * one parameter
     */
    IElementType PARAMETER = new AngelScriptElementType("PARAMETER", AngelScriptParameter::new);
    /**
     * {@code #include "file.as"}
     */
    IElementType PREPROCESSOR_INCLUDE = new AngelScriptElementType("PREPROCESSOR_INCLUDE", AngelScriptIncludeDirective::new);
    /**
     * {@code #if}, {@code #else}, {@code #pragma} and the rest, to the end of their line
     */
    IElementType PREPROCESSOR_DIRECTIVE = new AngelScriptElementType("PREPROCESSOR_DIRECTIVE");

    // Types
    /**
     * {@code const array<int>[]@}
     */
    IElementType TYPE = new AngelScriptElementType("TYPE", AngelScriptType::new);
    /**
     * the name of a type: {@code ns::Name<int>}, its qualifier a type reference of its own
     */
    IElementType TYPE_REFERENCE = new AngelScriptElementType("TYPE_REFERENCE", AngelScriptTypeReference::new);
    /**
     * {@code <int, string>}
     */
    IElementType TEMPLATE_ARGUMENT_LIST = new AngelScriptElementType("TEMPLATE_ARGUMENT_LIST");

    // Statements
    /**
     * {@code { ... }}
     */
    IElementType BLOCK_STATEMENT = new AngelScriptElementType("BLOCK_STATEMENT");
    /**
     * {@code a = 1;}, or a lone {@code ;}
     */
    IElementType EXPRESSION_STATEMENT = new AngelScriptElementType("EXPRESSION_STATEMENT");
    IElementType IF_STATEMENT = new AngelScriptElementType("IF_STATEMENT");
    IElementType FOR_STATEMENT = new AngelScriptElementType("FOR_STATEMENT");
    /**
     * {@code foreach (int value, uint index : values)}
     */
    IElementType FOREACH_STATEMENT = new AngelScriptElementType("FOREACH_STATEMENT");
    IElementType WHILE_STATEMENT = new AngelScriptElementType("WHILE_STATEMENT");
    IElementType DO_WHILE_STATEMENT = new AngelScriptElementType("DO_WHILE_STATEMENT");
    IElementType RETURN_STATEMENT = new AngelScriptElementType("RETURN_STATEMENT");
    IElementType BREAK_STATEMENT = new AngelScriptElementType("BREAK_STATEMENT");
    IElementType CONTINUE_STATEMENT = new AngelScriptElementType("CONTINUE_STATEMENT");
    IElementType SWITCH_STATEMENT = new AngelScriptElementType("SWITCH_STATEMENT");
    /**
     * a {@code case} or {@code default} label of a switch, with the statements after it
     */
    IElementType CASE_CLAUSE = new AngelScriptElementType("CASE_CLAUSE");
    /**
     * {@code try { ... } catch { ... }}
     */
    IElementType TRY_STATEMENT = new AngelScriptElementType("TRY_STATEMENT");

    // Expressions
    IElementType ASSIGNMENT_EXPRESSION = new AngelScriptElementType("ASSIGNMENT_EXPRESSION");
    /**
     * {@code a ? b : c}
     */
    IElementType CONDITIONAL_EXPRESSION = new AngelScriptElementType("CONDITIONAL_EXPRESSION");
    IElementType BINARY_EXPRESSION = new AngelScriptElementType("BINARY_EXPRESSION");
    /**
     * {@code -a}, {@code !a}, {@code ++a}, and the handle {@code @a}
     */
    IElementType PREFIX_EXPRESSION = new AngelScriptElementType("PREFIX_EXPRESSION");
    /**
     * {@code a++}
     */
    IElementType POSTFIX_EXPRESSION = new AngelScriptElementType("POSTFIX_EXPRESSION");
    /**
     * {@code ns::a} or {@code a.b} - a name, its qualifier a reference or an expression
     */
    IElementType REFERENCE_EXPRESSION = new AngelScriptElementType("REFERENCE_EXPRESSION", AngelScriptReferenceExpression::new);
    IElementType CALL_EXPRESSION = new AngelScriptElementType("CALL_EXPRESSION");
    IElementType ARGUMENT_LIST = new AngelScriptElementType("ARGUMENT_LIST");
    /**
     * {@code name: value}
     */
    IElementType NAMED_ARGUMENT = new AngelScriptElementType("NAMED_ARGUMENT");
    /**
     * {@code a[i]}
     */
    IElementType INDEX_EXPRESSION = new AngelScriptElementType("INDEX_EXPRESSION");
    /**
     * {@code cast<T>(a)}
     */
    IElementType CAST_EXPRESSION = new AngelScriptElementType("CAST_EXPRESSION");
    /**
     * {@code array<int>(3)} or {@code float(a)}: a type called
     */
    IElementType CONSTRUCT_EXPRESSION = new AngelScriptElementType("CONSTRUCT_EXPRESSION");
    /**
     * a number, a string, {@code true}, {@code false} or {@code null}
     */
    IElementType LITERAL_EXPRESSION = new AngelScriptElementType("LITERAL_EXPRESSION");
    IElementType PARENTHESIZED_EXPRESSION = new AngelScriptElementType("PARENTHESIZED_EXPRESSION");
    IElementType THIS_EXPRESSION = new AngelScriptElementType("THIS_EXPRESSION");
    /**
     * {@code super}, which a constructor calls
     */
    IElementType SUPER_EXPRESSION = new AngelScriptElementType("SUPER_EXPRESSION");
    /**
     * {@code function(a, b) { ... }}
     */
    IElementType LAMBDA_EXPRESSION = new AngelScriptElementType("LAMBDA_EXPRESSION");
    /**
     * {@code f"Name {Value :.2f}"}, a format string of Hazelight's Angelscript
     */
    IElementType FORMAT_STRING_EXPRESSION = new AngelScriptElementType("FORMAT_STRING_EXPRESSION");
    /**
     * {@code {Value :.2f}} of a format string: an expression, and a specifier after it
     */
    IElementType FORMAT_INTERPOLATION = new AngelScriptElementType("FORMAT_INTERPOLATION");
    /**
     * {@code {1, 2, {3}}}
     */
    IElementType INIT_LIST = new AngelScriptElementType("INIT_LIST");
}
