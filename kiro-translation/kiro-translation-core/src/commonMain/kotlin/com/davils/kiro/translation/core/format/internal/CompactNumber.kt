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

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.format.FormatWidth
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Grouping
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.translation.core.number.internal.Digits
import com.davils.kiro.translation.core.number.internal.NumberPattern
import com.davils.kiro.translation.core.number.internal.NumberSymbols
import com.davils.kiro.translation.core.plural.PluralCategory

private const val OTHER: String = "other"

private const val MIN_POWER: Int = 3

private const val MAX_POWER: Int = 14

internal class CompactNumber(private val symbols: NumberSymbols, width: FormatWidth) {
    private val key: String = width.key.takeIf { width == FormatWidth.Long } ?: FormatWidth.Short.key

    fun of(number: Decimal): Result {
        val first = resultOf(number = number, power = powerOf(number))
        val grown = powerOf(first.full)
        return first.takeIf { grown == first.power } ?: resultOf(number = number, power = grown)
    }

    private fun powerOf(number: Decimal): Int = (number.integerDigits.length - 1).coerceIn(
        minimumValue = 0,
        maximumValue = MAX_POWER,
    )

    private fun resultOf(number: Decimal, power: Int): Result {
        val text = symbols.compact(width = key, power = power, count = OTHER)
        val pattern = text?.let { found -> NumberPattern.parse(found.substringBefore(';')) }
        val isPlain = pattern == null || power < MIN_POWER || pattern.prefix + pattern.suffix == ""
        val exponent = (power - (pattern?.zeros ?: 0) + 1).takeUnless { isPlain } ?: 0
        val shown = rounded(number.shifted(-exponent))
        return Result(shown = shown, power = power, exponent = exponent)
    }

    private fun rounded(number: Decimal): Decimal {
        val isShort = number.integerDigits.length <= 1
        val style = NumberStyle(maximumSignificantDigits = 2).takeIf { isShort } ?: NumberStyle.Integer
        return Digits(style = style, fraction = 0..0).of(number)
    }

    inner class Result(val shown: Decimal, val power: Int, val exponent: Int) {
        val full: Decimal = shown.shifted(exponent)

        fun patternOf(category: PluralCategory): String? {
            if (exponent == 0) return null
            val exact = symbols.compact(width = key, power = power, count = "1").takeIf { shown.toString() == "1" }
            val counted = symbols.compact(width = key, power = power, count = category.id)
            return exact ?: counted ?: symbols.compact(width = key, power = power, count = OTHER)
        }
    }

    companion object {
        val Style: NumberStyle = NumberStyle(grouping = Grouping.Min2)
    }
}
