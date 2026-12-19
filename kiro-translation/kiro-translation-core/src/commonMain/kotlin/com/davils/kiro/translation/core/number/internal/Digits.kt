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

package com.davils.kiro.translation.core.number.internal

import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.translation.core.number.TrailingZeros

internal class Digits(private val style: NumberStyle, private val fraction: IntRange) {
    fun of(number: Decimal): Decimal {
        val rounding = Rounding(mode = style.rounding, increment = style.increment)
        val isSignificant = style.minimumSignificantDigits != null || style.maximumSignificantDigits != null
        val bounds = fractionOf(number).takeIf { isSignificant } ?: fractionOf()
        val places = bounds.last.coerceAtLeast(0)
        val shifted = rounding.round(number = number.shifted(minOf(a = bounds.last, b = 0)), scale = places)
        val rounded = shifted.shifted(maxOf(a = -bounds.last, b = 0))
        val minimum = fractionOf(rounded).first.takeIf { isSignificant } ?: bounds.first
        val shown = trimmed(number = rounded, minimum = minimum)
        val isStripped = style.trailingZeros == TrailingZeros.StripIfInteger && shown.fractionDigits.all { it == '0' }
        return trimmed(number = shown, minimum = 0).takeIf { isStripped } ?: shown
    }

    private fun fractionOf(): IntRange {
        val highest = style.maximumFractionDigits ?: fraction.first
        val minimum = style.minimumFractionDigits ?: minOf(a = fraction.first, b = highest)
        val maximum = style.maximumFractionDigits ?: maxOf(a = fraction.last, b = minimum)
        return minimum..maximum
    }

    private fun fractionOf(number: Decimal): IntRange {
        val integer = number.integerDigits.length
        val leading = number.fractionDigits.takeWhile { digit -> digit == '0' }.length
        val first = integer.takeIf { it > 0 } ?: -leading
        val before = first.takeUnless { number.isZero } ?: 1
        val minimum = (style.minimumSignificantDigits ?: 1) - before
        val most = style.maximumSignificantDigits ?: maxOf(a = number.digits.length, b = minimum + before)
        val maximum = most - before
        return maxOf(a = minimum, b = 0)..maximum
    }

    private fun trimmed(number: Decimal, minimum: Int): Decimal {
        val zeros = number.fractionDigits.takeLastWhile { digit -> digit == '0' }.length
        val removed = minOf(a = zeros, b = number.scale - minimum).coerceAtLeast(0)
        val digits = number.digits.padStart(length = number.scale + 1, padChar = '0')
        val kept = digits.dropLast(removed)
        return Decimal(isNegative = number.isNegative, digits = kept, scale = number.scale - removed)
    }
}
