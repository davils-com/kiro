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

package com.davils.kiro.ui.math.layout.internal

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit

internal class ComposeWordRuler(
    private val measurer: TextMeasurer,
    private val style: TextStyle,
    private val em: Float,
) : WordRuler {
    override fun measure(words: MathInk.Words): MathBox {
        val text = layoutOf(words)
        val baseline = text.firstBaseline
        return MathBox(
            width = text.size.width / em,
            height = baseline / em,
            depth = (text.size.height - baseline) / em,
            ink = words,
        )
    }

    fun layoutOf(words: MathInk.Words): TextLayoutResult = measurer.measure(
        text = words.text,
        style = style.copy(
            fontSize = style.fontSize * words.scale,
            lineHeight = TextUnit.Unspecified,
            fontWeight = FontWeight.Bold.takeIf { words.isBold } ?: style.fontWeight,
            fontStyle = FontStyle.Italic.takeIf { words.isItalic } ?: style.fontStyle,
        ),
        softWrap = false,
        maxLines = 1,
    )
}
