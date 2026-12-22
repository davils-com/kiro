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

import com.davils.kiro.translation.compiler.type.FunctionKind
import com.davils.kiro.translation.compiler.type.KotlinNames
import com.davils.kiro.translation.compiler.type.TypeRules
import com.davils.kiro.translation.compiler.type.TypedMessage
import com.davils.kiro.translation.compiler.type.TypedPart
import com.davils.kiro.translation.compiler.type.TypedValue
import com.davils.kiro.translation.compiler.type.TypedVariant
import com.davils.kiro.translation.core.plural.PluralCategory

internal class MessageCode(private val message: TypedMessage, private val names: BundleNames) {
    private val values: ValueCode = ValueCode(message.parameters)

    private val categories: Set<String> = PluralCategory.entries.map(PluralCategory::id).toSet()

    fun write(file: KotlinFile, modifier: String) {
        val parameters = names.parameters(message) { index, _ -> "value$index" }
        val signature = (listOf("formats: Formats") + parameters).joinToString()
        val name = names.method(message.source.path)
        val only = message.variants.singleOrNull()
        if (only != null) {
            file.line("$modifier fun $name($signature): String = ${textOf(only)}", indent = 1)
            return
        }
        file.line("$modifier fun $name($signature): String {", indent = 1)
        message.selectors.forEachIndexed { index, selector -> category(file, index, selector) }
        file.line("return when {", indent = 2)
        val ordered = message.variants.sortedWith(order())
        ordered.forEach { variant -> file.line("${conditionOf(variant)} -> ${textOf(variant)}", indent = 3) }
        file.line("}", indent = 2)
        file.line("}", indent = 1)
    }

    private fun order(): Comparator<TypedVariant> = message.selectors.indices
        .map { index -> compareBy<TypedVariant> { variant -> rankOf(variant.keys[index], message.selectors[index]) } }
        .reduce { first, second -> first.then(second) }

    private fun rankOf(key: String?, selector: TypedValue): Int {
        val isCategory = isNumeric(selector) && key in categories
        return 2.takeIf { key == null } ?: 1.takeIf { isCategory } ?: 0
    }

    private fun isNumeric(selector: TypedValue): Boolean = TypeRules.isPlural(selector.function)

    private fun category(file: KotlinFile, index: Int, selector: TypedValue) {
        val keys = message.variants.mapNotNull { variant -> variant.keys[index] }
        val function = selector.function
        if (!isNumeric(selector) || function == null || keys.none(categories::contains)) return
        val rules = "ordinals".takeIf { function.options["select"] == "ordinal" } ?: "cardinals"
        val style = StyleCode.number(function)
        val category = "percentCategory".takeIf { function.kind == FunctionKind.Percent } ?: "category"
        file.line("val category$index = formats.$category(${values.decimal(selector)}, $style, $rules)", indent = 2)
    }

    private fun conditionOf(variant: TypedVariant): String {
        val conditions = variant.keys.mapIndexedNotNull { index, key ->
            key?.let { found -> conditionOf(index = index, key = found, selector = message.selectors[index]) }
        }
        return conditions.joinToString(" && ").ifEmpty { "else" }
    }

    private fun conditionOf(index: Int, key: String, selector: TypedValue): String {
        val numeric = numericOf(index = index, key = key, selector = selector).takeIf { isNumeric(selector) }
        val choice = numeric ?: choiceOf(key = key, selector = selector)
        return choice ?: "${plainOf(selector)} == ${KotlinText.literal(key)}"
    }

    private fun numericOf(index: Int, key: String, selector: TypedValue): String {
        val category = "category$index == PluralCategory.${KotlinNames.pascal(key)}".takeIf { key in categories }
        val number = key.toLongOrNull()?.takeIf { values.isWhole(selector) }
        val whole = number?.let { value -> "${values.whole(selector)} == ${KotlinNames.number(value)}" }
        return category ?: whole ?: "${values.decimal(selector)}.compareTo(Decimal.of(\"$key\")) == 0"
    }

    private fun choiceOf(key: String, selector: TypedValue): String? {
        val isChoice = selector.function?.kind == FunctionKind.Select
        val argument = (selector as? TypedValue.Argument)?.takeIf { isChoice } ?: return null
        val type = names.choice(message.source.path, values.parameterOf(argument))
        return "${values.nameOf(argument)} == $type.${KotlinNames.pascal(key)}"
    }

    private fun plainOf(selector: TypedValue): String = when (selector) {
        is TypedValue.Argument -> values.nameOf(selector)
        is TypedValue.Constant -> KotlinText.literal(selector.value)
    }

    private fun textOf(variant: TypedVariant): String {
        val parts = variant.parts.map { part ->
            when (part) {
                is TypedPart.Text -> KotlinText.literal(part.value)
                is TypedPart.Value -> values.shown(part.value)
            }
        }
        return parts.joinToString(" + ").ifEmpty { "\"\"" }
    }
}
