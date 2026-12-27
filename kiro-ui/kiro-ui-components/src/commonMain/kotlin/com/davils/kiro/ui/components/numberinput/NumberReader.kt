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

package com.davils.kiro.ui.components.numberinput

private const val POINT: String = "."
private const val SPACE: String = " "
private const val PLUS: Char = '+'
private const val MINUS: Char = '-'
private const val EXPONENT: Char = 'e'
private const val MAX_EXPONENT_DIGITS: Int = 4
private const val THOUSANDS: Int = 3

private val asciiDigits: CharRange = '0'..'9'

internal class NumberReader(private val signs: NumberSigns) {
    fun read(text: String): Double? {
        val shown = NumberSigns.plain(text).trim()
        val sign = shown.firstOrNull()?.takeIf { first -> first == PLUS || first in signs.minuses }
        val unsigned = ascii(shown.drop(listOfNotNull(sign).size).trimStart())
        val mantissa = unsigned.substringBefore(EXPONENT)
        val exponent = exponentOf(unsigned.drop(mantissa.length))
        val magnitude = exponent?.let { power -> magnitudeOf(mantissa)?.plus(power) }
        val number = magnitude?.toDoubleOrNull()?.takeIf { read -> read.isFinite() }
        return number?.let { read -> (-read).takeIf { sign in signs.minuses } ?: read }
    }

    private fun ascii(text: String): String {
        val own = signs.digits.foldIndexed(text) { digit, read, written ->
            read.replace(oldValue = written, newValue = "$digit")
        }
        val plain = own.map { sign -> sign.digitToIntOrNull()?.digitToChar() ?: sign }
        return plain.joinToString(separator = "").replace(oldChar = 'E', newChar = EXPONENT)
    }

    private fun exponentOf(text: String): String? {
        val digits = text.drop(1).trimStart(PLUS, MINUS)
        val isPower = digits.length in 1..MAX_EXPONENT_DIGITS && isNumber(digits)
        return text.takeIf { isPower || text.isEmpty() }
    }

    private fun magnitudeOf(mantissa: String): String? {
        val replaced = mantissa.replace(oldValue = POINT, newValue = signs.decimal)
        val pointed = mantissa.takeIf { signs.group == POINT } ?: replaced
        val parts = pointed.split(signs.decimal)
        val fraction = parts.drop(1).joinToString(separator = "")
        val whole = wholeOf(parts.first()).takeIf { parts.size <= 2 && isNumber(fraction) }
        return whole?.takeIf { digits -> (digits + fraction).isNotEmpty() }?.let { digits -> "0$digits.${fraction}0" }
    }

    private fun wholeOf(text: String): String? {
        val separator = setOf(signs.group, SPACE).firstOrNull { sign -> sign.isNotEmpty() && sign in text }
        val groups = text.split(separator ?: SPACE)
        val isWritten = groups.size == 1 || isGrouped(groups)
        return groups.joinToString(separator = "").takeIf { digits -> isWritten && isNumber(digits) }
    }

    private fun isGrouped(groups: List<String>): Boolean {
        val first = groups.first()
        val sizes = groups.drop(1).map(String::length)
        val isLed = first.isNotEmpty() && !first.startsWith('0')
        val patterns = listOf(signs.firstGroups to signs.lastGroup, THOUSANDS to THOUSANDS)
        val isSized = patterns.any { (inner, last) ->
            first.length <= inner && sizes == sizesOf(count = sizes.size, inner = inner, last = last)
        }
        return isLed && isSized
    }

    private fun sizesOf(count: Int, inner: Int, last: Int): List<Int> = List(count - 1) { inner } + last

    private fun isNumber(text: String): Boolean = text.all(asciiDigits::contains)
}
