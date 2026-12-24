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

package com.davils.kiro.ui.markdown.parser.internal.inline

private const val LONGEST_NAME: Int = 32
private const val DECIMAL_DIGITS: Int = 7
private const val HEX_DIGITS: Int = 6
private const val HEX: Int = 16
private const val DECIMAL: Int = 10
private const val UNKNOWN: Int = 0xFFFD
private const val LAST_POINT: Int = 0x10FFFF
private const val FIRST_PAIR: Int = 0x10000
private const val HIGH: Int = 0xD800
private const val LOW: Int = 0xDC00
private const val LAST_LOW: Int = 0xDFFF
private const val PAIR_BITS: Int = 10
private const val PAIR_MASK: Int = 0x3FF

internal object Entities {
    private val names: Map<String, String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val entries = entityTable().split(' ')
        entries.associate { entry ->
            val points = entry.substringAfter('=').split(',')
            entry.substringBefore('=') to points.joinToString(separator = "") { point -> textOf(point.toInt(HEX)) }
        }
    }

    fun at(text: String, start: Int): Scanned<String>? {
        val end = nameEnd(text = text, start = start)?.takeIf { index -> text.getOrNull(index) == ';' } ?: return null
        val name = text.substring(startIndex = start + 1, endIndex = end)
        val value = numbered(name) ?: names[name]
        return value?.let { found -> Scanned(value = found, end = end + 1) }
    }

    private fun nameEnd(text: String, start: Int): Int? {
        if (text.getOrNull(start) != '&') return null
        val limit = minOf(a = text.length, b = start + LONGEST_NAME + 2)
        var end = start + 1
        while (end < limit && (isAsciiLetterOrDigit(text[end]) || text[end] == '#')) end += 1
        return end
    }

    private fun numbered(name: String): String? {
        if (!name.startsWith('#')) return null
        val isHex = name.startsWith(prefix = "#x", ignoreCase = true)
        val digits = name.drop(2.takeIf { isHex } ?: 1)
        val longest = HEX_DIGITS.takeIf { isHex } ?: DECIMAL_DIGITS
        val point = digits.takeIf { digits.length <= longest }?.toIntOrNull(HEX.takeIf { isHex } ?: DECIMAL)
        return point?.let(::textOf)
    }

    private fun textOf(point: Int): String {
        val isKnown = point in 1..LAST_POINT && point !in HIGH..LAST_LOW
        val shown = point.takeIf { isKnown } ?: UNKNOWN
        if (shown < FIRST_PAIR) return Char(shown).toString()
        val rest = shown - FIRST_PAIR
        return charArrayOf(Char(HIGH + (rest shr PAIR_BITS)), Char(LOW + (rest and PAIR_MASK))).concatToString()
    }
}
