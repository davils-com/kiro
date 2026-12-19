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

package com.davils.kiro.translation.compiler.emit

import com.davils.kiro.translation.compiler.CompileRequest
import com.davils.kiro.translation.compiler.GeneratedFile
import com.davils.kiro.translation.compiler.language.LocaleText
import com.davils.kiro.translation.compiler.language.TargetLanguage
import com.davils.kiro.translation.data.LocaleDatabase

internal class LanguagesEmitter(
    private val request: CompileRequest,
    private val languages: List<TargetLanguage>,
    private val database: LocaleDatabase,
    locales: LocaleText,
) {
    private val inner: String = "${request.packageName}.internal"

    private val language: LanguageData = LanguageData(languages = languages, database = database, locales = locales)

    fun files(): List<GeneratedFile> {
        val used = languages.flatMap { found -> chainOf(found.locale) }.distinct()
        return used.map(::locale) + languages.map(::languageOf) + offered()
    }

    private fun chainOf(locale: String): List<String> = generateSequence(locale, database::parentOf).toList()

    private fun locale(tag: String): GeneratedFile {
        val name = "Locale${BundleNames.suffixOf(tag)}"
        val file = KotlinFile(packageName = inner, name = name)
        val parent = database.parentOf(tag)?.let { found -> "Locale${BundleNames.suffixOf(found)}.data" } ?: "null"
        file.line("internal object $name {")
        val created = "LocaleData($parent, ${joined(database.formatsOf(tag))})"
        file.line("val data: LocaleData by lazy { $created }", indent = 1)
        file.line("}")
        return file.build()
    }

    private fun languageOf(found: TargetLanguage): GeneratedFile {
        val name = nameOf(found)
        val file = KotlinFile(packageName = inner, name = name)
        val fallback = found.fallback?.let { language -> "${nameOf(language)}.language" } ?: "null"
        val parent = "Locale${BundleNames.suffixOf(found.locale)}.data"
        file.line("internal object $name {")
        val created = "LocaleData($parent, ${joined(language.namesOf(found))})"
        file.line("val data: LocaleData by lazy { $created }", indent = 1)
        file.line()
        val regions = language.regionsOf(found)
        regions.forEach { region ->
            val above = region.parent?.let { name -> "region$name" } ?: "data"
            val regional = "LocaleData($above, ${joined(region.text)})"
            file.line("private val region${region.region}: LocaleData by lazy { $regional }", indent = 1)
            file.line()
        }
        file.line("val language: Language by lazy {", indent = 1)
        file.line("Language(", indent = 2)
        file.line("tag = LanguageTag.of(\"$found\"),", indent = 3)
        file.line("fallback = $fallback,", indent = 3)
        file.line("isDraft = ${found.isDraft},", indent = 3)
        file.line("data = data,", indent = 3)
        val entries = regions.joinToString { region -> "\"${region.region}\" to region${region.region}" }
        file.line("regions = mapOf($entries),", indent = 3)
        file.line(")", indent = 2)
        file.line("}", indent = 1)
        file.line("}")
        return file.build()
    }

    private fun offered(): GeneratedFile {
        val file = KotlinFile(packageName = request.packageName, name = request.languagesName)
        val visibility = "public".takeIf { request.isPublic } ?: "internal"
        val source = languages.single(TargetLanguage::isSource)
        file.line("/**")
        file.line(" * The languages of this application: ${languages.joinToString()}.")
        file.line(" */")
        file.line("""@DavilsGenerated(by = "kiro-translation", from = "CLDR")""")
        file.line("$visibility val ${request.languagesName}: Languages by lazy {")
        file.line("Languages(", indent = 1)
        file.line("source = $inner.${nameOf(source)}.language,", indent = 2)
        val all = languages.joinToString { found -> "$inner.${nameOf(found)}.language" }
        file.line("all = listOf($all),", indent = 2)
        file.line("matching = LanguageMatching(", indent = 2)
        language.matching().forEach { (name, text) -> file.line("$name = ${joined(text)},", indent = 3) }
        file.line("),", indent = 2)
        file.line(")", indent = 1)
        file.line("}")
        return file.build()
    }

    private fun nameOf(found: TargetLanguage): String = "Language${BundleNames.suffixOf("$found")}"

    private fun joined(text: String): String {
        val chunks = KotlinText.chunks(text)
        val several = "listOf(${chunks.joinToString()}).joinToString(\"\")".takeIf { chunks.isNotEmpty() }
        return chunks.singleOrNull() ?: several ?: "\"\""
    }
}
