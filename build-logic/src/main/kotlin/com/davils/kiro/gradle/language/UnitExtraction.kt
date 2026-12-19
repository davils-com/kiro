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

package com.davils.kiro.gradle.language

import kotlinx.serialization.json.JsonObject

private val WIDTHS: Map<String, String> = mapOf("l" to "long", "s" to "short", "n" to "narrow")

private val UNITS: List<String> = listOf(
    "acre",
    "ampere",
    "bar",
    "bit",
    "byte",
    "celsius",
    "centimeter",
    "cubic-meter",
    "day",
    "degree",
    "fahrenheit",
    "fluid-ounce",
    "foot",
    "gallon",
    "gigabit",
    "gigabyte",
    "gigawatt",
    "gram",
    "hectare",
    "hectopascal",
    "hertz",
    "hour",
    "inch",
    "kelvin",
    "kilobit",
    "kilobyte",
    "kilogram",
    "kilohertz",
    "kilometer",
    "kilometer-per-hour",
    "kilopascal",
    "kilowatt",
    "kilowatt-hour",
    "liter",
    "lux",
    "megabit",
    "megabyte",
    "megahertz",
    "megapascal",
    "megawatt",
    "meter",
    "meter-per-second",
    "microsecond",
    "mile",
    "mile-per-hour",
    "mile-scandinavian",
    "milliampere",
    "milliliter",
    "millimeter",
    "millisecond",
    "minute",
    "month",
    "nanosecond",
    "ohm",
    "ounce",
    "percent",
    "petabyte",
    "pound",
    "second",
    "square-kilometer",
    "square-meter",
    "stone",
    "terabit",
    "terabyte",
    "ton",
    "volt",
    "watt",
    "week",
    "yard",
    "year",
)

internal object UnitExtraction {
    fun valuesOf(units: JsonObject): Map<String, String> = buildMap {
        WIDTHS.forEach { (width, name) ->
            val all = units.at(name)
            val keys = all.keys.associateBy { key -> key.substringAfter('-') }
            UNITS.forEach { unit ->
                val key = requireNotNull(keys[unit]) { "CLDR has no unit $unit" }
                putAll(counted(prefix = "u.$unit.$width", from = "unitPattern-count-", values = all.at(key)))
            }
        }
    }
}
