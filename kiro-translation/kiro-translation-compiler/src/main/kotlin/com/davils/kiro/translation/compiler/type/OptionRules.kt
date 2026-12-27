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

package com.davils.kiro.translation.compiler.type

import com.davils.kiro.translation.core.format.MeasureUnit
import com.davils.kiro.translation.core.format.RelativeUnit

private const val AUTO: String = "auto"

private const val NEVER: String = "never"

private const val ALWAYS: String = "always"

private const val MAX_DIGITS: Int = 100

private fun digits(lowest: Int): (String) -> Boolean = { value ->
    val count = value.toIntOrNull() ?: -1
    count in lowest..MAX_DIGITS && count.toString() == value
}

private val DIGITS: (String) -> Boolean = digits(lowest = 0)

private val SIGNIFICANT: (String) -> Boolean = digits(lowest = 1)

private val CODE: (String) -> Boolean = { value -> value.length == 3 && value.all { letter -> letter in 'A'..'Z' } }

private val NAMES: (String) -> Boolean = { value ->
    val names = TypedFunction.valuesOf(value)
    names.size in 2..32 && names.all(KotlinNames::isKey) && names.distinctBy(KotlinNames::pascal).size == names.size
}

private fun oneOf(vararg values: String): (String) -> Boolean = values.toSet()::contains

private val ROUNDING: Map<String, (String) -> Boolean> = mapOf(
    "useGrouping" to oneOf(AUTO, ALWAYS, NEVER, "min2"),
    "minimumIntegerDigits" to DIGITS,
    "minimumSignificantDigits" to SIGNIFICANT,
    "maximumSignificantDigits" to SIGNIFICANT,
    "trailingZeroDisplay" to oneOf(AUTO, "stripIfInteger"),
    "roundingPriority" to oneOf(AUTO),
    "roundingIncrement" to oneOf(
        "1", "2", "5", "10", "20", "25", "50", "100", "200", "250", "500", "1000", "2000", "2500", "5000",
    ),
    "roundingMode" to oneOf(
        "ceil", "floor", "expand", "trunc", "halfCeil", "halfFloor", "halfExpand", "halfTrunc", "halfEven",
    ),
)

private val SIGNED: Map<String, (String) -> Boolean> =
    ROUNDING + ("signDisplay" to oneOf(AUTO, ALWAYS, "exceptZero", "negative", NEVER))

private val FRACTIONS: Map<String, (String) -> Boolean> =
    SIGNED + mapOf("minimumFractionDigits" to DIGITS, "maximumFractionDigits" to DIGITS)

private val SELECTION: Map<String, (String) -> Boolean> = mapOf("select" to oneOf("plural", "ordinal", "exact"))

private val DATE_FIELDS: (String) -> Boolean = oneOf(
    "weekday",
    "day-weekday",
    "month-day",
    "month-day-weekday",
    "year-month-day",
    "year-month-day-weekday",
    "year-month",
)

private val LENGTHS: (String) -> Boolean = oneOf("long", "medium", "short")

private val PRECISIONS: (String) -> Boolean = oneOf("hour", "minute", "second")

private val WIDTHS: (String) -> Boolean = oneOf("long", "short", "narrow")

internal object OptionRules {
    private val rules: Map<FunctionKind, Map<String, (String) -> Boolean>> = mapOf(
        FunctionKind.Text to emptyMap(),
        FunctionKind.Integer to SIGNED + SELECTION,
        FunctionKind.Number to FRACTIONS + SELECTION,
        FunctionKind.Percent to FRACTIONS,
        FunctionKind.Currency to ROUNDING +
            mapOf(
                "currency" to CODE,
                "currencyDisplay" to oneOf("narrowSymbol", "symbol", "name", "code", NEVER),
                "currencySign" to oneOf("accounting", "standard"),
                "fractionDigits" to { value -> value == AUTO || DIGITS(value) },
            ),
        FunctionKind.Unit to FRACTIONS +
            mapOf(
                "unit" to MeasureUnit.entries.map(MeasureUnit::id).toSet()::contains,
                "unitDisplay" to WIDTHS,
            ),
        FunctionKind.Offset to mapOf("add" to DIGITS, "subtract" to DIGITS),
        FunctionKind.Date to mapOf("fields" to DATE_FIELDS, "length" to LENGTHS),
        FunctionKind.Time to mapOf("precision" to PRECISIONS, "hour12" to oneOf("true", "false")),
        FunctionKind.DateTime to mapOf(
            "dateFields" to DATE_FIELDS,
            "dateLength" to LENGTHS,
            "timePrecision" to PRECISIONS,
            "hour12" to oneOf("true", "false"),
        ),
        FunctionKind.Select to mapOf("values" to NAMES),
        FunctionKind.ItemList to mapOf("type" to oneOf("and", "or", "unit"), "width" to WIDTHS),
        FunctionKind.Relative to mapOf(
            "unit" to RelativeUnit.entries.map(RelativeUnit::id).toSet()::contains,
            "numeric" to oneOf(AUTO, ALWAYS),
            "width" to WIDTHS,
        ),
    )

    private val required: Map<FunctionKind, String> =
        mapOf(FunctionKind.Unit to "unit", FunctionKind.Relative to "unit", FunctionKind.Select to "values")

    fun ruleOf(kind: FunctionKind, option: String): ((String) -> Boolean)? = rules.getValue(kind)[option]

    fun conflictOf(options: Map<String, String>): String? {
        val kinds = listOf("Fraction", "Significant")
        return kinds.firstNotNullOfOrNull { kind ->
            val fewest = options["minimum${kind}Digits"]?.toInt() ?: 0
            val most = options["maximum${kind}Digits"]?.toInt() ?: MAX_DIGITS
            "minimum${kind}Digits=$fewest is more than maximum${kind}Digits=$most".takeIf { fewest > most }
        }
    }

    fun requiredOf(kind: FunctionKind): String? = required[kind]

    fun namesOf(kind: FunctionKind): Set<String> = rules.getValue(kind).keys
}
