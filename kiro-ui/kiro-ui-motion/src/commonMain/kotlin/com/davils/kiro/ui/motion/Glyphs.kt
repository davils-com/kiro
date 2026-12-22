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

package com.davils.kiro.ui.motion

private const val JOINER: Char = '\u200D'
private const val FLAG_HIGH: Char = '\uD83C'
private const val TAG_HIGH: Char = '\uDB40'
private const val PAIR: Int = 2

private val flagLows: CharRange = '\uDDE6'..'\uDDFF'
private val toneLows: CharRange = '\uDFFB'..'\uDFFF'
private val marks: Set<CharCategory> = setOf(
    CharCategory.NON_SPACING_MARK,
    CharCategory.COMBINING_SPACING_MARK,
    CharCategory.ENCLOSING_MARK,
)

internal fun glyphsOf(text: CharSequence): List<String> {
    val glyphs = mutableListOf<String>()
    var index = 0
    while (index < text.length) {
        val end = index + glyphLength(text = text, index = index)
        glyphs += text.substring(startIndex = index, endIndex = end)
        index = end
    }
    return glyphs
}

internal fun glyphLength(text: CharSequence, index: Int): Int {
    var end = index + pointLength(text = text, index = index)
    if (isFlagPart(text = text, index = index) && isFlagPart(text = text, index = end)) end += PAIR
    while (isJoined(text = text, index = end)) end += joinedLength(text = text, index = end)
    return end - index
}

private fun joinedLength(text: CharSequence, index: Int): Int {
    if (text[index] != JOINER || index + 1 >= text.length) return pointLength(text = text, index = index)
    return 1 + pointLength(text = text, index = index + 1)
}

private fun pointLength(text: CharSequence, index: Int): Int {
    val isPair = text[index].isHighSurrogate() && index + 1 < text.length && text[index + 1].isLowSurrogate()
    if (isPair) return PAIR
    return 1
}

private fun isFlagPart(text: CharSequence, index: Int): Boolean =
    index + 1 < text.length && text[index] == FLAG_HIGH && text[index + 1] in flagLows

private fun isJoined(text: CharSequence, index: Int): Boolean {
    if (index >= text.length) return false
    val char = text[index]
    val isTone = char == FLAG_HIGH && index + 1 < text.length && text[index + 1] in toneLows
    return char == JOINER || char == TAG_HIGH || char.category in marks || isTone
}
