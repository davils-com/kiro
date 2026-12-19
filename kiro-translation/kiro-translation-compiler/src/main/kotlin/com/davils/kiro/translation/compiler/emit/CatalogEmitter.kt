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

import com.davils.kiro.translation.compiler.GeneratedFile
import com.davils.kiro.translation.compiler.TranslatedBundle
import com.davils.kiro.translation.compiler.language.TargetLanguage
import com.davils.kiro.translation.compiler.type.KotlinNames

internal class CatalogEmitter(private val packageName: String, private val bundle: TranslatedBundle) {
    private val names: BundleNames = BundleNames(bundle.name)

    private val inner: String = "$packageName.internal"

    fun files(source: TargetLanguage): List<GeneratedFile> {
        val languages = listOf(source) + bundle.translations.keys
        return listOf(base()) + languages.map(::catalogOf) + catalogs(languages)
    }

    private fun base(): GeneratedFile {
        val file = open(names.catalog)
        file.line("""@DavilsGenerated(by = "kiro-translation", from = "${bundle.name}")""")
        file.line("internal abstract class ${names.catalog} {")
        bundle.source.forEach { message ->
            val parameters = names.parameters(message) { index, _ -> "value$index" }
            val signature = (listOf("formats: Formats") + parameters).joinToString()
            file.line("abstract fun ${names.method(message.source.path)}($signature): String", indent = 1)
        }
        file.line("}")
        return file.build()
    }

    private fun catalogOf(language: TargetLanguage): GeneratedFile {
        val messages = bundle.translations[language] ?: bundle.source
        val name = names.catalogOf(language.toString())
        val parent = language.fallback?.takeIf { language.isPartial }?.let { found -> names.catalogOf("$found") }
        val code = KotlinFile(packageName = inner, name = name)
        messages.forEach { message -> MessageCode(message, names).write(code, modifier = "override") }
        val file = open(name)
        val rules = mapOf("cardinals" to language.cardinalRules, "ordinals" to language.ordinalRules)
        val used = rules.filterKeys(code::mentions)
        used.forEach { (kind, conditions) -> rules(file = file, name = kind, conditions = conditions) }
        file.line("""@DavilsGenerated(by = "kiro-translation", from = "${bundle.name}")""")
        file.line("internal open class $name : ${parent ?: names.catalog}() {")
        file.append(code)
        file.line("}")
        return file.build()
    }

    private fun rules(file: KotlinFile, name: String, conditions: Map<String, String>) {
        val entries = conditions.map { (category, condition) ->
            "PluralCategory.${KotlinNames.pascal(category)} to ${KotlinText.literal(condition)}"
        }
        file.line("private val $name: PluralRules by lazy { PluralRules.of(mapOf(${entries.joinToString()})) }")
        file.line()
    }

    private fun catalogs(languages: List<TargetLanguage>): GeneratedFile {
        val file = open(names.catalogs.replaceFirstChar(Char::uppercaseChar))
        val entries = languages.map { language ->
            "TextCatalog(tag = \"$language\", isDraft = ${language.isDraft}) { ${names.catalogOf("$language")}() }"
        }
        file.line("internal val ${names.catalogs}: TextCatalogs<${names.catalog}> = TextCatalogs(")
        file.line("source = ${entries.first()},", indent = 1)
        file.line("translations = listOf(", indent = 1)
        entries.drop(1).forEach { entry -> file.line("$entry,", indent = 2) }
        file.line("),", indent = 1)
        file.line(")")
        return file.build()
    }

    private fun open(name: String): KotlinFile {
        val file = KotlinFile(packageName = inner, name = name)
        file.line("import $packageName.${names.texts}")
        file.line()
        return file
    }
}
