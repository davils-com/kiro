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

private const val QUOTE: Char = '\''

private const val WIDE: Int = 4

private const val ABBREVIATED: Int = 3

private val LETTERS: List<CharRange> = listOf('a'..'z', 'A'..'Z')

private val WEEKDAYS: Set<Char> = setOf('E', 'c')

private val MONTHS: Set<Char> = setOf('M', 'L')

internal class DatePattern private constructor(private val parts: List<Part>) {
    val letters: Set<Char> = parts.mapNotNull(Part::letter).toSet()

    fun write(value: (letter: Char, width: Int) -> String): String =
        parts.joinToString("") { part -> part.letter?.let { letter -> value(letter, part.width) } ?: part.text }

    fun spelledOut(): DatePattern = DatePattern(parts.map(::widened))

    private fun widened(part: Part): Part {
        val isWeekday = part.letter in WEEKDAYS && part.width <= ABBREVIATED
        val isMonth = part.letter in MONTHS && part.width == ABBREVIATED
        return part.takeUnless { isWeekday || isMonth } ?: Part(letter = part.letter, width = WIDE, text = "")
    }

    private class Part(val letter: Char?, val width: Int, val text: String)

    companion object {
        fun parse(pattern: String): DatePattern {
            val parts = mutableListOf<Part>()
            var index = 0
            while (index < pattern.length) {
                val symbol = pattern[index]
                val part = partAt(pattern = pattern, index = index, symbol = symbol)
                parts += part.first
                index = part.second
            }
            return DatePattern(parts)
        }

        private fun partAt(pattern: String, index: Int, symbol: Char): Pair<Part, Int> {
            if (symbol == QUOTE) return quotedAt(pattern = pattern, index = index)
            val isField = LETTERS.any { range -> symbol in range }
            val single = literal(symbol.toString()) to index + 1
            return fieldAt(pattern = pattern, index = index, symbol = symbol).takeIf { isField } ?: single
        }

        private fun fieldAt(pattern: String, index: Int, symbol: Char): Pair<Part, Int> {
            val width = pattern.drop(index).takeWhile { next -> next == symbol }.length
            return Part(letter = symbol, width = width, text = "") to index + width
        }

        private fun quotedAt(pattern: String, index: Int): Pair<Part, Int> {
            val end =
                pattern.indexOf(char = QUOTE, startIndex = index + 1).takeIf { found -> found > 0 } ?: pattern.length
            val text = pattern.substring(startIndex = index + 1, endIndex = end)
            return literal(text.ifEmpty { QUOTE.toString() }) to end + 1
        }

        private fun literal(text: String): Part = Part(letter = null, width = 0, text = text)
    }
}
