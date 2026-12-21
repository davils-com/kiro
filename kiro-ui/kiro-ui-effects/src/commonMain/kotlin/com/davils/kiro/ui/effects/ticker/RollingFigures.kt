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

package com.davils.kiro.ui.effects.ticker

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle

internal const val DIGITS: Int = 10
internal const val NO_DIGIT: Int = -1

internal class RollingFigures(
    val layout: TextLayoutResult,
    val glyphs: List<TextLayoutResult>,
    val digits: List<Int>,
    val lefts: FloatArray,
    val rights: FloatArray,
) {
    val slots: List<Int> = digits.reversed()
}

internal fun digitsOf(text: String): List<Int> = text.map { character -> character.digitToIntOrNull() ?: NO_DIGIT }

internal fun zeroOf(text: String): Char {
    val index = text.indexOfFirst(Char::isDigit)
    if (index < 0) return '0'
    return text[index] - digitsOf(text)[index]
}

internal fun rollingFiguresOf(text: String, style: TextStyle, measurer: TextMeasurer): RollingFigures {
    val layout = measurer.measure(text = text, style = style, maxLines = 1)
    val zero = zeroOf(text)
    val glyphs = (0 until DIGITS).map { digit -> measurer.measure(text = (zero + digit).toString(), style = style) }
    val boxes = text.indices.map(layout::getBoundingBox)
    return RollingFigures(
        layout = layout,
        glyphs = glyphs,
        digits = digitsOf(text),
        lefts = FloatArray(boxes.size) { index -> boxes[index].left },
        rights = FloatArray(boxes.size) { index -> boxes[index].right },
    )
}
