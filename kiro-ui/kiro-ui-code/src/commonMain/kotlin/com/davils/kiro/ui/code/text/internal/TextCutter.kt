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

package com.davils.kiro.ui.code.text.internal

import androidx.compose.ui.text.TextRange

private const val ROOM: Int = 5_000
private const val LETTER: Int = 64
private const val JOINER: Char = '\u200D'

private val marks: Set<CharCategory> = setOf(
    CharCategory.NON_SPACING_MARK,
    CharCategory.COMBINING_SPACING_MARK,
    CharCategory.ENCLOSING_MARK,
)

internal class TextCutter(private val text: CharSequence, private val whole: List<TextRange>) {
    private var passed: Int = 0

    fun cut(): List<TextRange> {
        val pieces = mutableListOf<TextRange>()
        var start = 0
        while (text.length - start > ROOM) {
            val line = lineEnd(start)
            val end = outside(start = start, place = line ?: wordEnd(start))
            pieces += TextRange(start = start, end = end)
            start = (end + 1).takeIf { end == line } ?: end
        }
        pieces += TextRange(start = start, end = text.length)
        return pieces
    }

    private fun lineEnd(start: Int): Int? {
        val places = start + ROOM downTo start
        return places.firstOrNull { place -> text[place] == '\n' }
    }

    private fun wordEnd(start: Int): Int {
        val places = start + ROOM downTo start + 1
        return places.firstOrNull { place -> text[place - 1].isWhitespace() } ?: letterEnd(start + ROOM)
    }

    private fun letterEnd(last: Int): Int {
        val places = last downTo last - LETTER
        val pair = (last - 1).takeIf { text[last].isLowSurrogate() } ?: last
        return places.firstOrNull { place -> !isInLetter(place) } ?: pair
    }

    private fun isInLetter(place: Int): Boolean {
        val next = text[place]
        val isJoined = next == JOINER || text[place - 1] == JOINER
        return isJoined || next.isLowSurrogate() || next.category in marks
    }

    private fun outside(start: Int, place: Int): Int {
        while (passed < whole.size && whole[passed].end <= place) passed += 1
        val range = whole.getOrNull(passed)?.takeIf { found -> found.start < place } ?: return place
        return range.start.takeIf { first -> first > start } ?: range.end
    }
}
