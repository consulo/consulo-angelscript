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
package consulo.angelscript.editor.highlight;

import consulo.angelscript.AngelScriptLanguage;
import consulo.angelscript.localize.AngelScriptLocalize;
import consulo.annotation.component.ExtensionImpl;
import consulo.colorScheme.TextAttributesKey;
import consulo.colorScheme.setting.AttributesDescriptor;
import consulo.language.editor.colorScheme.setting.ColorSettingsPage;
import consulo.language.editor.highlight.SyntaxHighlighter;
import consulo.localize.LocalizeValue;

import java.util.Map;

/**
 * @author VISTALL
 * @since 2026-11-22
 */
@ExtensionImpl
public class AngelScriptColorSettingsPage implements ColorSettingsPage {
    private static final AttributesDescriptor[] DESCRIPTORS = {
        new AttributesDescriptor(AngelScriptLocalize.colorKeyword(), AngelScriptSyntaxHighlighter.KEYWORD),
        new AttributesDescriptor(AngelScriptLocalize.colorNumber(), AngelScriptSyntaxHighlighter.NUMBER),
        new AttributesDescriptor(AngelScriptLocalize.colorString(), AngelScriptSyntaxHighlighter.STRING),
        new AttributesDescriptor(AngelScriptLocalize.colorFormatInterpolation(), AngelScriptSyntaxHighlighter.FORMAT_INTERPOLATION),
        new AttributesDescriptor(AngelScriptLocalize.colorLineComment(), AngelScriptSyntaxHighlighter.LINE_COMMENT),
        new AttributesDescriptor(AngelScriptLocalize.colorBlockComment(), AngelScriptSyntaxHighlighter.BLOCK_COMMENT),
        new AttributesDescriptor(AngelScriptLocalize.colorPreprocessorDirective(), AngelScriptSyntaxHighlighter.PREPROCESSOR_DIRECTIVE),
        new AttributesDescriptor(AngelScriptLocalize.colorClassName(), AngelScriptSyntaxHighlighter.CLASS_NAME),
        new AttributesDescriptor(AngelScriptLocalize.colorInterfaceName(), AngelScriptSyntaxHighlighter.INTERFACE_NAME),
        new AttributesDescriptor(AngelScriptLocalize.colorEnumName(), AngelScriptSyntaxHighlighter.ENUM_NAME),
        new AttributesDescriptor(AngelScriptLocalize.colorTypeAlias(), AngelScriptSyntaxHighlighter.TYPE_ALIAS),
        new AttributesDescriptor(AngelScriptLocalize.colorTemplateParameter(), AngelScriptSyntaxHighlighter.TEMPLATE_PARAMETER),
        new AttributesDescriptor(AngelScriptLocalize.colorNamespace(), AngelScriptSyntaxHighlighter.NAMESPACE),
        new AttributesDescriptor(AngelScriptLocalize.colorConstant(), AngelScriptSyntaxHighlighter.CONSTANT),
        new AttributesDescriptor(AngelScriptLocalize.colorStaticField(), AngelScriptSyntaxHighlighter.STATIC_FIELD),
        new AttributesDescriptor(AngelScriptLocalize.colorField(), AngelScriptSyntaxHighlighter.FIELD),
        new AttributesDescriptor(AngelScriptLocalize.colorProperty(), AngelScriptSyntaxHighlighter.PROPERTY),
        new AttributesDescriptor(AngelScriptLocalize.colorGlobalVariable(), AngelScriptSyntaxHighlighter.GLOBAL_VARIABLE),
        new AttributesDescriptor(AngelScriptLocalize.colorLocalVariable(), AngelScriptSyntaxHighlighter.LOCAL_VARIABLE),
        new AttributesDescriptor(AngelScriptLocalize.colorParameter(), AngelScriptSyntaxHighlighter.PARAMETER),
        new AttributesDescriptor(AngelScriptLocalize.colorMethod(), AngelScriptSyntaxHighlighter.METHOD),
        new AttributesDescriptor(AngelScriptLocalize.colorStaticMethod(), AngelScriptSyntaxHighlighter.STATIC_METHOD),
        new AttributesDescriptor(AngelScriptLocalize.colorFunctionDeclaration(), AngelScriptSyntaxHighlighter.FUNCTION_DECLARATION),
        new AttributesDescriptor(AngelScriptLocalize.colorFunctionCall(), AngelScriptSyntaxHighlighter.FUNCTION_CALL),
        new AttributesDescriptor(AngelScriptLocalize.colorSpecifier(), AngelScriptSyntaxHighlighter.SPECIFIER),
        new AttributesDescriptor(AngelScriptLocalize.colorOperationSign(), AngelScriptSyntaxHighlighter.OPERATION_SIGN),
        new AttributesDescriptor(AngelScriptLocalize.colorHandle(), AngelScriptSyntaxHighlighter.HANDLE),
        new AttributesDescriptor(AngelScriptLocalize.colorParentheses(), AngelScriptSyntaxHighlighter.PARENTHESES),
        new AttributesDescriptor(AngelScriptLocalize.colorBraces(), AngelScriptSyntaxHighlighter.BRACES),
        new AttributesDescriptor(AngelScriptLocalize.colorBrackets(), AngelScriptSyntaxHighlighter.BRACKETS),
        new AttributesDescriptor(AngelScriptLocalize.colorComma(), AngelScriptSyntaxHighlighter.COMMA),
        new AttributesDescriptor(AngelScriptLocalize.colorDot(), AngelScriptSyntaxHighlighter.DOT),
        new AttributesDescriptor(AngelScriptLocalize.colorSemicolon(), AngelScriptSyntaxHighlighter.SEMICOLON),
        new AttributesDescriptor(AngelScriptLocalize.colorBadCharacter(), AngelScriptSyntaxHighlighter.BAD_CHARACTER),
    };

    @Override
    public LocalizeValue getDisplayName() {
        return AngelScriptLanguage.INSTANCE.getDisplayName();
    }

    @Override
    public AttributesDescriptor[] getAttributeDescriptors() {
        return DESCRIPTORS;
    }

    @Override
    public SyntaxHighlighter getHighlighter() {
        return new AngelScriptSyntaxHighlighter();
    }

    @Override
    public String getDemoText() {
        return """
            /*
             * A block comment
             */
            #include "shared/geometry.as"

            #if EDITOR
            const string <const>Title</const> = "Editor";
            #endif

            namespace <ns>shapes</ns>
            {
                enum <enum>Axis</enum> { <const>X</const>, <const>Y</const> }

                int <static>Created</static> = 0;

                <class>Circle</class>@ <fdecl>Unit</fdecl>() { return <class>Circle</class>(); }
            }

            funcdef void <alias>Visitor</alias>(<interface>IShape</interface>@ <param>shape</param>);

            interface <interface>IShape</interface>
            {
                float <method>Area</method>() const;
            }

            UCLASS()
            class <class>Circle</class> : <interface>IShape</interface>
            {
                private float <field>m_Radius</field> = 1.5f;

                float <prop>Radius</prop>
                {
                    get const { return <field>m_Radius</field>; }
                    set { <field>m_Radius</field> = <param>value</param>; }
                }

                float <method>Area</method>() const override
                {
                    return 3.14159f * <field>m_Radius</field> ** 2;
                }
            }

            int <global>g_Count</global> = 0;

            // a line comment
            void <fdecl>Visit</fdecl>(array<<interface>IShape</interface>@>@ <param>items</param>, <alias>Visitor</alias>@ <param>visitor</param>)
            {
                for (uint <local>i</local> = 0; <local>i</local> < <param>items</param>.<method>length</method>(); <local>i</local>++)
                {
                    if (<param>items</param>[<local>i</local>] !is null)
                        <param>visitor</param>(<param>items</param>[<local>i</local>]);
                }
                <ns>shapes</ns>::<enum>Axis</enum> <local>axis</local> = <ns>shapes</ns>::<const>X</const>;
                <ns>shapes</ns>::<static>Created</static>++;
                <ns>shapes</ns>::<smethod>Unit</smethod>();
                <fcall>print</fcall>(f"{<local>axis</local> :n} of {<param>items</param>.<method>length</method>()}");
                <fcall>print</fcall>(\"""
                    a heredoc string
                    \""");
            }
            """;
    }

    @Override
    public Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return Map.ofEntries(
            Map.entry("class", AngelScriptSyntaxHighlighter.CLASS_NAME),
            Map.entry("interface", AngelScriptSyntaxHighlighter.INTERFACE_NAME),
            Map.entry("enum", AngelScriptSyntaxHighlighter.ENUM_NAME),
            Map.entry("alias", AngelScriptSyntaxHighlighter.TYPE_ALIAS),
            Map.entry("tparam", AngelScriptSyntaxHighlighter.TEMPLATE_PARAMETER),
            Map.entry("ns", AngelScriptSyntaxHighlighter.NAMESPACE),
            Map.entry("const", AngelScriptSyntaxHighlighter.CONSTANT),
            Map.entry("static", AngelScriptSyntaxHighlighter.STATIC_FIELD),
            Map.entry("smethod", AngelScriptSyntaxHighlighter.STATIC_METHOD),
            Map.entry("field", AngelScriptSyntaxHighlighter.FIELD),
            Map.entry("prop", AngelScriptSyntaxHighlighter.PROPERTY),
            Map.entry("global", AngelScriptSyntaxHighlighter.GLOBAL_VARIABLE),
            Map.entry("local", AngelScriptSyntaxHighlighter.LOCAL_VARIABLE),
            Map.entry("param", AngelScriptSyntaxHighlighter.PARAMETER),
            Map.entry("method", AngelScriptSyntaxHighlighter.METHOD),
            Map.entry("fdecl", AngelScriptSyntaxHighlighter.FUNCTION_DECLARATION),
            Map.entry("fcall", AngelScriptSyntaxHighlighter.FUNCTION_CALL)
        );
    }
}
