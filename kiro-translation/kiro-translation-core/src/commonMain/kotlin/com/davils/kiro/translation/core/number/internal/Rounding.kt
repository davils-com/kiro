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
import com.davils.kiro.translation.core.number.RoundingMode

private const val RADIX: Int = 10

private const val HALF: String = "5"

internal class Rounding(private val mode: RoundingMode, private val increment: Int) {
    fun round(number: Decimal, scale: Int): Decimal {
        val padded = number.digits.padStart(length = number.scale + 1, padChar = '0')
        val missing = scale - number.scale
        val kept = padded.dropLast(maxOf(a = -missing, b = 0)) + "0".repeat(maxOf(a = missing, b = 0))
        val dropped = padded.takeLast(maxOf(a = -missing, b = 0))
        val (quotient, remainder) = divided(kept)
        val part = partOf(remainder = remainder, dropped = dropped)
        val isUp = isRoundedUp(isNegative = number.isNegative, isOdd = isOdd(quotient), part = part)
        val steps = quotient.takeUnless { isUp } ?: incremented(quotient)
        val digits = multiplied(steps).trimStart('0')
        return Decimal(isNegative = number.isNegative, digits = digits.ifEmpty { "0" }, scale = scale)
    }

    private fun divided(digits: String): Pair<String, Int> {
        var remainder = 0
        val quotient = StringBuilder()
        digits.forEach { digit ->
            val value = remainder * RADIX + digit.digitToInt()
            quotient.append(value / increment)
            remainder = value % increment
        }
        return quotient.toString() to remainder
    }

    private fun multiplied(digits: String): String {
        var carry = 0
        val product = StringBuilder()
        digits.reversed().forEach { digit ->
            val value = digit.digitToInt() * increment + carry
            product.append(value % RADIX)
            carry = value / RADIX
        }
        return carry.toString() + product.reverse()
    }

    private fun incremented(digits: String): String {
        val nines = digits.takeLastWhile { digit -> digit == '9' }.length
        val head = digits.dropLast(nines)
        val next = head.lastOrNull()?.let { digit -> head.dropLast(1) + (digit.digitToInt() + 1) } ?: "1"
        return next + "0".repeat(nines)
    }

    private fun isOdd(digits: String): Boolean = digits.last().digitToInt() % 2 == 1

    private fun partOf(remainder: Int, dropped: String): Part {
        val rest = dropped.trimEnd('0')
        val none = Part.None.takeIf { remainder == 0 && rest.isEmpty() }
        val difference = remainder * 2 - increment
        val order = difference.takeUnless { found -> found == -1 } ?: rest.compareTo(HALF)
        val exact = order.takeIf { difference != 0 || rest.isEmpty() } ?: 1
        return none ?: partOf(exact)
    }

    private fun partOf(order: Int): Part =
        Part.Half.takeIf { order == 0 } ?: Part.More.takeIf { order > 0 } ?: Part.Less

    private fun isRoundedUp(isNegative: Boolean, isOdd: Boolean, part: Part): Boolean = when (mode) {
        RoundingMode.Ceil -> part != Part.None && !isNegative
        RoundingMode.Floor -> part != Part.None && isNegative
        RoundingMode.Expand -> part != Part.None
        RoundingMode.Trunc -> false
        RoundingMode.HalfCeil -> isBeyondHalf(part = part, isHalfUp = !isNegative)
        RoundingMode.HalfFloor -> isBeyondHalf(part = part, isHalfUp = isNegative)
        RoundingMode.HalfExpand -> isBeyondHalf(part = part, isHalfUp = true)
        RoundingMode.HalfTrunc -> isBeyondHalf(part = part, isHalfUp = false)
        RoundingMode.HalfEven -> isBeyondHalf(part = part, isHalfUp = isOdd)
    }

    private fun isBeyondHalf(part: Part, isHalfUp: Boolean): Boolean = when (part) {
        Part.None, Part.Less -> false
        Part.Half -> isHalfUp
        Part.More -> true
    }

    private enum class Part {
        None,
        Less,
        Half,
        More,
    }
}
