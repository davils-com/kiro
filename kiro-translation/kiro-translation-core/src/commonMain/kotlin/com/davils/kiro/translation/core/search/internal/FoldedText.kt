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

package com.davils.kiro.translation.core.search.internal

private const val ASCII_END: Char = '\u0080'

private val LETTERS: Map<Char, String> = mapOf(
    '\u00E6' to "ae",
    '\u00F0' to "d",
    '\u00F8' to "o",
    '\u00FE' to "th",
    '\u0111' to "d",
    '\u0142' to "l",
    '\u0153' to "oe",
)

internal class FoldedText(private val text: String) {
    private val parts: List<String> = text.map(::foldedOf)

    private val origins: List<Int> = parts.flatMapIndexed { index, part -> part.map { index } }

    val value: String = parts.joinToString(separator = "")

    fun rangeOf(start: Int, length: Int): IntRange {
        val first = origins[start]
        val last = origins[start + length - 1]
        val marks = parts.drop(last + 1).takeWhile { part -> part.isEmpty() }
        return first..last + marks.size
    }

    override fun toString(): String = "FoldedText(${text.length})"

    private fun foldedOf(char: Char): String {
        if (char < ASCII_END) return char.lowercase()
        val letters = decomposed(char.uppercase().lowercase()).filterNot(::isMark)
        return letters.map { letter -> LETTERS[letter] ?: "$letter" }.joinToString(separator = "")
    }

    private fun isMark(char: Char): Boolean = char.category == CharCategory.NON_SPACING_MARK
}
