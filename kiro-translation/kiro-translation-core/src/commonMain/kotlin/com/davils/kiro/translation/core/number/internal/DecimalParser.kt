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

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.number.Decimal

private val DIGITS: CharRange = '0'..'9'

private const val MAX_EXPONENT_DIGITS: Int = 4

private const val MAX_TEXT_LENGTH: Int = 256

internal object DecimalParser {
    fun parse(text: String): Decimal? {
        if (text.length > MAX_TEXT_LENGTH) return null
        val isNegative = text.startsWith('-')
        val unsigned = text.removePrefix("-")
        val mantissa = unsigned.substringBefore('e').substringBefore('E')
        val parts = mantissa.split('.')
        val isNumber = parts.size <= 2 && parts.all(::isDigits)
        val exponent = exponentOf(unsigned.drop(mantissa.length)).takeIf { isNumber }
        val fraction = parts.drop(1).joinToString("")
        return exponent?.let { places ->
            numberOf(isNegative = isNegative, integer = parts.first(), fraction = fraction, exponent = places)
        }
    }

    private fun isDigits(text: String): Boolean = text.isNotEmpty() && text.all(DIGITS::contains)

    private fun exponentOf(text: String): Int? {
        if (text.isEmpty()) return 0
        val number = text.drop(1).removePrefix("+")
        val digits = number.removePrefix("-")
        val isNumber = digits.length in 1..MAX_EXPONENT_DIGITS && digits.all(DIGITS::contains)
        return number.takeIf { isNumber }?.toInt()
    }

    private fun numberOf(isNegative: Boolean, integer: String, fraction: String, exponent: Int): Decimal? {
        val shown = integer.trimStart('0').length + fraction.length + exponent.coerceAtLeast(0)
        val scale = maxOf(a = fraction.length - exponent, b = 0)
        if (maxOf(a = shown, b = scale) > Limits.MAX_DECIMAL_DIGITS) return null
        val digits = (integer + fraction).trimStart('0').ifEmpty { "0" }
        return Decimal(isNegative = isNegative, digits = digits, scale = fraction.length).shifted(exponent)
    }
}
