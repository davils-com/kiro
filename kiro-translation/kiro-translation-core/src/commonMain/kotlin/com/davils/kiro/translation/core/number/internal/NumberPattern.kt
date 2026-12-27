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

private const val QUOTE: Char = '\''

private const val DIGIT_SYMBOLS: String = "#0,."

private const val DEFAULT_GROUP: Int = 3

internal class NumberPattern private constructor(
    val prefix: String,
    val suffix: String,
    val primaryGroup: Int,
    val secondaryGroup: Int,
    val minimumFraction: Int,
    val maximumFraction: Int,
    val zeros: Int,
    val hasDigits: Boolean,
) {
    companion object {
        fun parse(pattern: String): NumberPattern {
            val affixes = StringBuilder()
            val digits = StringBuilder()
            var split = 0
            var isQuoted = false
            pattern.forEach { symbol ->
                val isDigit = !isQuoted && symbol in DIGIT_SYMBOLS
                if (symbol == QUOTE) isQuoted = !isQuoted
                if (isDigit && digits.isEmpty()) split = affixes.length
                if (isDigit) digits.append(symbol)
                if (!isDigit && symbol != QUOTE) affixes.append(symbol)
            }
            return of(
                prefix = affixes.take(split).toString(),
                suffix = affixes.drop(split).toString(),
                digits.toString(),
            )
        }

        private fun of(prefix: String, suffix: String, digits: String): NumberPattern {
            val integer = digits.substringBefore('.')
            val fraction = digits.substringAfter(delimiter = '.', missingDelimiterValue = "")
            val parts = integer.split(',')
            val groups = parts.drop(1).map(String::length)
            val primary = groups.lastOrNull() ?: DEFAULT_GROUP
            return NumberPattern(
                prefix = prefix,
                suffix = suffix,
                primaryGroup = primary,
                secondaryGroup = groups.dropLast(1).lastOrNull() ?: primary,
                minimumFraction = fraction.count { digit -> digit == '0' },
                maximumFraction = fraction.length,
                zeros = integer.count { digit -> digit == '0' },
                hasDigits = digits.isNotEmpty(),
            )
        }
    }
}
