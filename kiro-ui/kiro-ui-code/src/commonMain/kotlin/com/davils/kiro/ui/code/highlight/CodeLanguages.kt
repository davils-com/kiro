/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.code.highlight

import com.davils.kiro.ui.code.highlight.internal.CLanguage
import com.davils.kiro.ui.code.highlight.internal.CppLanguage
import com.davils.kiro.ui.code.highlight.internal.CssLanguage
import com.davils.kiro.ui.code.highlight.internal.DiffLanguage
import com.davils.kiro.ui.code.highlight.internal.GoLanguage
import com.davils.kiro.ui.code.highlight.internal.HtmlLanguage
import com.davils.kiro.ui.code.highlight.internal.JavaLanguage
import com.davils.kiro.ui.code.highlight.internal.JavaScriptLanguage
import com.davils.kiro.ui.code.highlight.internal.JsonLanguage
import com.davils.kiro.ui.code.highlight.internal.KotlinLanguage
import com.davils.kiro.ui.code.highlight.internal.MarkdownLanguage
import com.davils.kiro.ui.code.highlight.internal.PythonLanguage
import com.davils.kiro.ui.code.highlight.internal.RustLanguage
import com.davils.kiro.ui.code.highlight.internal.ShellLanguage
import com.davils.kiro.ui.code.highlight.internal.SqlLanguage
import com.davils.kiro.ui.code.highlight.internal.TomlLanguage
import com.davils.kiro.ui.code.highlight.internal.TypeScriptLanguage
import com.davils.kiro.ui.code.highlight.internal.XmlLanguage
import com.davils.kiro.ui.code.highlight.internal.YamlLanguage
import com.davils.kore.core.collection.immutableList

/**
 * The languages an application can highlight, found by their names.
 *
 * When two languages share a name, the one that was added later has it, so that an application can replace a language
 * of Kiro.
 *
 * @param languages the languages, the later ones first in line for a name.
 * @since 1.0.0
 */
public class CodeLanguages(languages: List<CodeLanguage>) {
    /**
     * The languages, in the order they were added.
     *
     * @since 1.0.0
     */
    public val all: List<CodeLanguage> = languages.immutableList()

    private val byName: Map<String, CodeLanguage> = buildMap {
        all.forEach { language -> language.aliases.forEach { alias -> put(key = alias, value = language) } }
        all.forEach { language -> put(key = language.name, value = language) }
    }

    private val longest: Int = byName.keys.maxOfOrNull(String::length) ?: 0

    /**
     * Finds a language by its name or one of its other names, whatever their case.
     *
     * @param name the name, such as the one behind the fence of a code block.
     * @return the language, or `null` if none has the name.
     * @since 1.0.0
     */
    public operator fun get(name: String): CodeLanguage? {
        val asked = name.trim()
        return asked.takeIf { asked.length <= longest }?.let { found -> byName[found.lowercase()] }
    }

    /**
     * Adds a language.
     *
     * @param language the language, which takes its names from any language that had them.
     * @return these languages and [language].
     * @since 1.0.0
     */
    public operator fun plus(language: CodeLanguage): CodeLanguages = CodeLanguages(all + language)

    /**
     * Holds the languages that come with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * C, C++, CSS, diffs, Go, HTML, Java, JavaScript, JSON, Kotlin, Markdown, Python, Rust, shell scripts, SQL,
         * TOML, TypeScript, XML and YAML.
         *
         * @since 1.0.0
         */
        public val Default: CodeLanguages = CodeLanguages(
            listOf(
                CLanguage,
                CppLanguage,
                CssLanguage,
                DiffLanguage,
                GoLanguage,
                HtmlLanguage,
                JavaLanguage,
                JavaScriptLanguage,
                JsonLanguage,
                KotlinLanguage,
                MarkdownLanguage,
                PythonLanguage,
                RustLanguage,
                ShellLanguage,
                SqlLanguage,
                TomlLanguage,
                TypeScriptLanguage,
                XmlLanguage,
                YamlLanguage,
            ),
        )
    }
}
