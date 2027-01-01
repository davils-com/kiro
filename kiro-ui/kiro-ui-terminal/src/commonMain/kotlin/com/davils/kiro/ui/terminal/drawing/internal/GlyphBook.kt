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

package com.davils.kiro.ui.terminal.drawing.internal

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection

private const val MOST_TEXTS: Int = 4_096

private const val MOST_SHAPES: Int = 1_024

internal class GlyphBook(
    private val measurer: TextMeasurer,
    private val style: TextStyle,
    private val symbols: FontFamily,
) {
    private val texts = RecentMap<GlyphKey, TextLayoutResult>(MOST_TEXTS)
    private val shapes = RecentMap<Pair<Int, SignBox>, SignShape>(MOST_SHAPES)

    fun textOf(key: GlyphKey): TextLayoutResult = texts.getOrPut(key, ::measure)

    fun shapeOf(code: Int, box: SignBox): SignShape =
        shapes.getOrPut(code to box) { [known, place] -> checkNotNull(SignShapes.of(known, place)) { "No shape" } }

    private fun measure(key: GlyphKey): TextLayoutResult = measurer.measure(
        text = key.text,
        style = style.copy(
            color = key.color,
            fontSize = style.fontSize * key.scale,
            fontWeight = FontWeight.Bold.takeIf { key.isBold } ?: style.fontWeight,
            fontStyle = FontStyle.Italic.takeIf { key.isItalic } ?: style.fontStyle,
            fontFamily = symbols.takeIf { key.isSymbol } ?: style.fontFamily,
            textDirection = TextDirection.Ltr,
        ),
        softWrap = false,
        maxLines = 1,
        skipCache = true,
    )
}
