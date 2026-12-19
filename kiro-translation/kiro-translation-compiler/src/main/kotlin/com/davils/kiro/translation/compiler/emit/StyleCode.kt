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
import com.davils.kiro.translation.compiler.type.TypedFunction
import com.davils.kiro.translation.core.format.MeasureUnit

internal object StyleCode {
    private val counts: List<String> = listOf(
        "minimumIntegerDigits",
        "minimumFractionDigits",
        "maximumFractionDigits",
        "minimumSignificantDigits",
        "maximumSignificantDigits",
    )

    private val choices: Map<String, Pair<String, String>> = mapOf(
        "useGrouping" to ("grouping" to "Grouping"),
        "signDisplay" to ("sign" to "SignDisplay"),
        "trailingZeroDisplay" to ("trailingZeros" to "TrailingZeros"),
        "roundingMode" to ("rounding" to "RoundingMode"),
    )

    fun number(function: TypedFunction): String {
        val options = function.options
        val isInteger = function.kind == FunctionKind.Integer
        val digits = counts.mapNotNull { name -> options[name]?.let { value -> "$name = $value" } }
        val whole = listOf("maximumFractionDigits = 0").filter { isInteger }
        val count = options["fractionDigits"]?.takeIf { value -> value != "auto" }
        val fixed = count?.let { value -> listOf("minimumFractionDigits = $value", "maximumFractionDigits = $value") }
        val chosen = choices.mapNotNull { (option, target) ->
            options[option]?.let { value -> "${target.first} = ${target.second}.${KotlinNames.pascal(value)}" }
        }
        val increment = options["roundingIncrement"]?.let { value -> "increment = $value" }
        val all = digits + whole + fixed.orEmpty() + chosen + listOfNotNull(increment)
        if (all.isEmpty()) return "NumberStyle.Default"
        return "NumberStyle.Integer".takeIf { all == whole } ?: "NumberStyle(${all.joinToString()})"
    }

    fun currency(options: Map<String, String>, number: String): String {
        val shown = options["currencyDisplay"]?.let(KotlinNames::pascal)
        val display = "Hidden".takeIf { shown == "Never" } ?: shown
        val sign = options["currencySign"]?.let(KotlinNames::pascal)
        val parts = listOfNotNull(
            display?.let { value -> "display = CurrencyDisplay.$value" },
            sign?.let { value -> "sign = CurrencySign.$value" },
            "number = $number".takeUnless { number == "NumberStyle.Default" },
        )
        return "CurrencyStyle(${parts.joinToString()})"
    }

    fun unit(id: String): String = "MeasureUnit.${MeasureUnit.entries.single { unit -> unit.id == id }.name}"

    fun date(fields: String?, length: String?): String {
        val parts = listOfNotNull(
            fields?.let { value -> "fields = DateFields.${fieldsOf(value)}" },
            length?.let { value -> "length = DateLength.${KotlinNames.pascal(value)}" },
        )
        return "DateStyle(${parts.joinToString()})"
    }

    fun time(precision: String?, isTwelve: String?): String {
        val cycles = mapOf("true" to "TwelveHours", "false" to "TwentyFourHours")
        val parts = listOfNotNull(
            precision?.let { value -> "precision = TimePrecision.${KotlinNames.pascal(value)}" },
            cycles[isTwelve]?.let { value -> "hours = HourCycle.$value" },
        )
        return "TimeStyle(${parts.joinToString()})"
    }

    fun width(value: String?, usual: String): String = "FormatWidth.${value?.let(KotlinNames::pascal) ?: usual}"

    private fun fieldsOf(value: String): String {
        val names = mapOf("year-month-day-weekday" to "YearMonthDayWeekday", "day-weekday" to "DayWeekday")
        return names[value] ?: KotlinNames.pascal(value)
    }
}
