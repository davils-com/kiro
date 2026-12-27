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

import com.davils.kiro.translation.compiler.type.KotlinNames
import com.davils.kiro.translation.compiler.type.Parameter
import com.davils.kiro.translation.compiler.type.ParameterType
import com.davils.kiro.translation.compiler.type.TypedMessage

internal class BundleNames(val bundle: String) {
    val texts: String = "${KotlinNames.pascal(bundle)}Texts"

    val catalog: String = "${KotlinNames.pascal(bundle)}Catalog"

    val catalogs: String = "${KotlinNames.camel(bundle)}Catalogs"

    val reserved: Set<String> = setOf("formats", catalogs)

    fun catalogOf(tag: String): String = catalog + suffixOf(tag)

    fun method(path: List<String>): String = KotlinNames.escaped(path.joinToString("_", transform = KotlinNames::camel))

    fun groupName(key: String): String = nested(name = KotlinNames.pascal(key), suffix = "Texts")

    fun choiceName(message: String, parameter: Parameter): String =
        nested(name = KotlinNames.pascal(message) + KotlinNames.pascal(parameter.name), suffix = "Choice")

    private fun nested(name: String, suffix: String): String = name + suffix.takeIf { name in USED }.orEmpty()

    fun choice(path: List<String>, parameter: Parameter): String {
        val groups = path.dropLast(1).map(::groupName)
        return buildList {
            addAll(listOf(this@BundleNames.texts))
            addAll(groups)
            add(this@BundleNames.choiceName(path.last(), parameter))
        }.joinToString(".")
    }

    fun typeOf(path: List<String>, parameter: Parameter): String = when (parameter.type) {
        ParameterType.Text -> "String"
        ParameterType.Whole -> "Long"
        ParameterType.Number -> "Decimal"
        ParameterType.Amount -> "Money"
        ParameterType.Date -> "LocalDate"
        ParameterType.Time -> "LocalTime"
        ParameterType.DateTime -> "LocalDateTime"
        ParameterType.Items -> "List<String>"
        is ParameterType.Choice -> choice(path, parameter)
    }

    fun parameters(message: TypedMessage, nameOf: (index: Int, parameter: Parameter) -> String): List<String> =
        message.parameters.mapIndexed { index, parameter ->
            "${nameOf(index, parameter)}: ${typeOf(message.source.path, parameter)}"
        }

    companion object {
        private val USED: Set<String> = setOf(
            "Decimal", "List", "LocalDate", "LocalDateTime", "LocalTime", "Long", "Message", "Money", "String",
        )

        fun suffixOf(tag: String): String = tag.split('-').joinToString("") { part ->
            part.lowercase().replaceFirstChar(Char::uppercaseChar)
        }
    }
}
