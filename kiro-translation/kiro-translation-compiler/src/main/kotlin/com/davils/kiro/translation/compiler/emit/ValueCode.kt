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

import com.davils.kiro.translation.compiler.type.ConstantCheck
import com.davils.kiro.translation.compiler.type.FunctionKind
import com.davils.kiro.translation.compiler.type.KotlinNames
import com.davils.kiro.translation.compiler.type.Parameter
import com.davils.kiro.translation.compiler.type.ParameterType
import com.davils.kiro.translation.compiler.type.TypedFunction
import com.davils.kiro.translation.compiler.type.TypedValue

internal class ValueCode(private val parameters: List<Parameter>) {
    fun shown(value: TypedValue): String =
        value.function?.let { function -> written(value = value, function = function) } ?: textOf(value)

    fun decimal(value: TypedValue): String = when (value) {
        is TypedValue.Constant -> "Decimal.of(${KotlinText.literal(constantOf(value))})"
        is TypedValue.Argument -> "Decimal.of(${whole(value)})".takeIf { isWhole(value) } ?: nameOf(value)
    }

    fun whole(value: TypedValue): String {
        val offset = value.function?.offset ?: 0L
        val base = when (value) {
            is TypedValue.Constant -> KotlinNames.number(value.value.toLong())
            is TypedValue.Argument -> nameOf(value)
        }
        return "($base + ${offset}L)".takeIf { offset != 0L } ?: base
    }

    fun isWhole(value: TypedValue): Boolean = isOf(value, ParameterType.Whole)

    fun nameOf(value: TypedValue.Argument): String = "value${parameters.indexOf(parameterOf(value))}"

    fun parameterOf(value: TypedValue.Argument): Parameter =
        parameters.single { parameter -> parameter.name == value.name }

    private fun textOf(value: TypedValue): String = when (value) {
        is TypedValue.Constant -> KotlinText.literal(value.value)
        is TypedValue.Argument -> "formats.isolated(${nameOf(value)})"
    }

    private fun written(value: TypedValue, function: TypedFunction): String {
        val options = function.options
        val style = StyleCode.number(function)
        return when (function.kind) {
            FunctionKind.Text -> textOf(value)
            FunctionKind.Integer, FunctionKind.Number -> "formats.number(${numeric(value)}, $style)"
            FunctionKind.Percent -> "formats.percent(${decimal(value)}, $style)"
            FunctionKind.Currency -> "formats.currency(${money(value)}, ${StyleCode.currency(options, style)})"
            FunctionKind.Unit -> unitOf(value = value, options = options, style = style)
            FunctionKind.Date -> dateOf(value = value, options = options)
            FunctionKind.Time -> timeOf(value = value, options = options)
            FunctionKind.DateTime -> momentOf(value = value, options = options)
            FunctionKind.ItemList -> listOf(value = value, options = options)
            FunctionKind.Relative -> relativeOf(value = value, options = options)
            FunctionKind.Select, FunctionKind.Offset -> error("A ${function.kind.id} is never shown")
        }
    }

    private fun dateOf(value: TypedValue, options: Map<String, String>): String {
        val style = StyleCode.date(fields = options["fields"], length = options["length"])
        return "formats.date(${dated(value, "date")}, $style)"
    }

    private fun timeOf(value: TypedValue, options: Map<String, String>): String {
        val style = StyleCode.time(precision = options["precision"], isTwelve = options["hour12"])
        return "formats.time(${dated(value, "time")}, $style)"
    }

    private fun momentOf(value: TypedValue, options: Map<String, String>): String {
        val date = StyleCode.date(fields = options["dateFields"], length = options["dateLength"])
        val time = StyleCode.time(precision = options["timePrecision"], isTwelve = options["hour12"])
        return "formats.dateTime(${dateTime(value)}, $date, $time)"
    }

    private fun unitOf(value: TypedValue, options: Map<String, String>, style: String): String {
        val width = StyleCode.width(value = options["unitDisplay"], usual = "Short")
        return "formats.unit(${decimal(value)}, ${StyleCode.unit(options.getValue("unit"))}, $width, $style)"
    }

    private fun listOf(value: TypedValue, options: Map<String, String>): String {
        val width = StyleCode.width(value = options["width"], usual = "Long")
        val style = "ListStyle(ListKind.${kindOf(options["type"])}, $width)"
        return "formats.list(${plainOf(value)}.map { item -> formats.isolated(item) }, $style)"
    }

    private fun relativeOf(value: TypedValue, options: Map<String, String>): String {
        val unit = KotlinNames.pascal(options.getValue("unit"))
        val numeric = KotlinNames.pascal(options["numeric"] ?: "auto")
        val width = StyleCode.width(value = options["width"], usual = "Long")
        val style = "RelativeStyle(RelativeNumeric.$numeric, $width)"
        return "formats.relative(${whole(value)}, RelativeUnit.$unit, $style)"
    }

    private fun kindOf(type: String?): String = KotlinNames.pascal(type ?: "and")

    private fun constantOf(value: TypedValue.Constant): String {
        val offset = value.function?.offset ?: 0L
        return value.value.takeIf { offset == 0L } ?: (value.value.toLong() + offset).toString()
    }

    private fun numeric(value: TypedValue): String {
        val isWhole = when (value) {
            is TypedValue.Argument -> isWhole(value)
            is TypedValue.Constant -> ConstantCheck.isInteger(value.value)
        }
        if (isWhole) return whole(value)
        return decimal(value)
    }

    private fun money(value: TypedValue): String {
        val currency = value.function?.run { options["currency"] }
        val created = "Money(${decimal(value)}, ${KotlinText.literal(currency.orEmpty())})"
        return plainOf(value).takeIf { isOf(value, ParameterType.Amount) } ?: created
    }

    private fun dated(value: TypedValue, part: String): String {
        val both = "${plainOf(value)}.$part".takeIf { isOf(value, ParameterType.DateTime) }
        return both ?: "LocalDate.parse(${plainOf(value)})".takeIf { value is TypedValue.Constant } ?: plainOf(value)
    }

    private fun dateTime(value: TypedValue): String =
        "LocalDateTime.parse(${plainOf(value)})".takeIf { value is TypedValue.Constant } ?: plainOf(value)

    private fun isOf(value: TypedValue, type: ParameterType): Boolean =
        value is TypedValue.Argument && parameterOf(value).type == type

    private fun plainOf(value: TypedValue): String = when (value) {
        is TypedValue.Constant -> KotlinText.literal(value.value)
        is TypedValue.Argument -> nameOf(value)
    }
}
