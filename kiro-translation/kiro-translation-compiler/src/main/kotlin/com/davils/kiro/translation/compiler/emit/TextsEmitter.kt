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
import com.davils.kiro.translation.compiler.type.KotlinNames
import com.davils.kiro.translation.compiler.type.ParameterType
import com.davils.kiro.translation.compiler.type.TypedFunction
import com.davils.kiro.translation.compiler.type.TypedMessage
import com.davils.kiro.translation.compiler.type.TypedPart
import com.davils.kiro.translation.compiler.type.TypedValue

private const val SHOWN_LENGTH: Int = 80

internal class TextsEmitter(
    private val packageName: String,
    private val bundle: TranslatedBundle,
    private val isPublic: Boolean,
) {
    private val names: BundleNames = BundleNames(bundle.name)

    private val member: String = "public ".takeIf { isPublic }.orEmpty()

    fun file(): GeneratedFile {
        val file = KotlinFile(packageName = packageName, name = names.texts)
        file.line("import $packageName.internal.${names.catalogs}")
        file.line()
        file.line("/**")
        file.line(" * The messages of the bundle `${bundle.name}`.")
        file.line(" */")
        file.line("""@DavilsGenerated(by = "kiro-translation", from = "${bundle.name}")""")
        val visibility = "public".takeIf { isPublic } ?: "internal"
        file.line("$visibility object ${names.texts} {")
        group(file = file, messages = bundle.source, depth = 0)
        file.line("}")
        return file.build()
    }

    private fun group(file: KotlinFile, messages: List<TypedMessage>, depth: Int) {
        val (own, deeper) = messages.partition { message -> message.source.path.size == depth + 1 }
        own.forEach { message -> message(file = file, message = message, indent = depth + 1) }
        val groups = deeper.groupBy { message -> message.source.path[depth] }
        groups.forEach { (name, inner) ->
            val type = KotlinNames.pascal(name)
            val value = KotlinNames.escaped(KotlinNames.camel(name))
            file.line("/** The messages below `${KotlinText.comment(name)}`. */", indent = depth + 1)
            file.line("${member}val $value: $type get() = $type", indent = depth + 1)
            file.line()
            file.line("/** The messages below `${KotlinText.comment(name)}`. */", indent = depth + 1)
            file.line("${member}object $type {", indent = depth + 1)
            group(file = file, messages = inner, depth = depth + 1)
            file.line("}", indent = depth + 1)
            file.line()
        }
    }

    private fun message(file: KotlinFile, message: TypedMessage, indent: Int) {
        val path = message.source.path
        choices(file = file, message = message, indent = indent)
        documentation(file = file, message = message, indent = indent)
        val id = KotlinText.literal("${bundle.name}.${message.source.key}")
        val name = KotlinNames.escaped(KotlinNames.camel(path.last()))
        val arguments = message.parameters.map { parameter -> KotlinNames.escaped(parameter.kotlinName) }
        val call = (listOf("formats") + arguments).joinToString()
        val render = "{ formats -> ${names.catalogs}.of(formats).${names.method(path)}($call) }"
        val created = "Message.translated($id, listOf(${arguments.joinToString()})) $render"
        if (arguments.isEmpty()) {
            file.line("${member}val $name: Message = $created", indent = indent)
            file.line()
            return
        }
        val parameters = names.parameters(message) { _, parameter -> KotlinNames.escaped(parameter.kotlinName) }
        file.line("${member}fun $name(${parameters.joinToString()}): Message =", indent = indent)
        file.line(created, indent = indent + 1)
        file.line()
    }

    private fun choices(file: KotlinFile, message: TypedMessage, indent: Int) {
        message.parameters.forEach { parameter ->
            val type = parameter.type as? ParameterType.Choice ?: return@forEach
            val name = names.choiceName(message = message.source.path.last(), parameter = parameter)
            file.line("/** What `${parameter.name}` of `${message.source.key}` can be. */", indent = indent)
            file.line("${member}enum class $name {", indent = indent)
            type.values.forEach { value -> file.line("${KotlinNames.pascal(value)},", indent = indent + 1) }
            file.line("}", indent = indent)
            file.line()
        }
    }

    private fun documentation(file: KotlinFile, message: TypedMessage, indent: Int) {
        val variant = message.variants.last()
        val text = variant.parts.joinToString("", transform = ::shown)
        val line = KotlinText.comment(text.take(SHOWN_LENGTH))
        val shown = line.replace(oldChar = '`', newChar = '\'')
        val lines = message.source.comment
        val comment = lines.map(KotlinText::comment).filter(String::isNotBlank)
        file.line("/**", indent = indent)
        comment.forEach { line -> file.line(" * ${line.trim()}", indent = indent) }
        if (comment.isNotEmpty()) file.line(" *", indent = indent)
        file.line(" * `$shown`", indent = indent)
        val parameters = message.parameters.mapNotNull { parameter ->
            parameter.function?.let { function -> " * @param ${parameter.kotlinName} ${descriptionOf(function)}" }
        }
        parameters.forEach { line -> file.line(line, indent = indent) }
        file.line(" */", indent = indent)
    }

    private fun shown(part: TypedPart): String = when (part) {
        is TypedPart.Text -> part.value
        is TypedPart.Value -> shown(part.value)
    }

    private fun shown(value: TypedValue): String = when (value) {
        is TypedValue.Argument -> "{${value.name}}"
        is TypedValue.Constant -> value.value
    }

    private fun descriptionOf(function: TypedFunction): String = "shown as `:${function.kind.id}`."
}
