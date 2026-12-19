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

package com.davils.kiro.translation.core.plural.internal

private const val RADIX: Long = 10L

private const val MAX_COMPARED_DIGITS: Int = 18

internal class PluralRelation(
    private val operand: Char,
    private val modulus: Long?,
    private val isNegated: Boolean,
    private val ranges: List<LongRange>,
) {
    fun matches(operands: PluralOperands): Boolean {
        val digits = operands.digitsOf(operand)
        val isComparable = operand != 'n' || operands.isWhole
        val value = valueOf(digits).takeIf { isComparable }
        val isFound = value != null && ranges.any { range -> value in range }
        return isFound != isNegated
    }

    private fun valueOf(digits: String): Long? {
        val trimmed = digits.trimStart('0')
        val exact = trimmed.takeIf { found -> found.length <= MAX_COMPARED_DIGITS }?.ifEmpty { "0" }
        val rest = modulus?.let { divisor ->
            digits.fold(0L) { sum, digit ->
                (sum * RADIX + digit.digitToInt()) %
                    divisor
            }
        }
        return rest ?: exact?.toLong()
    }
}
