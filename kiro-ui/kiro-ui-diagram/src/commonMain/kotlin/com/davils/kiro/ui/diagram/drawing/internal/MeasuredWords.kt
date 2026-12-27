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

package com.davils.kiro.ui.diagram.drawing.internal

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.code.text.textPiecesOf
import com.davils.kiro.ui.diagram.picture.internal.WordKind
import com.davils.kiro.ui.diagram.picture.internal.WordRuler
import com.davils.kiro.ui.diagram.picture.internal.Words
import com.davils.kiro.ui.diagram.view.DiagramStyle

internal class MeasuredWords(
    private val measurer: TextMeasurer,
    private val style: DiagramStyle,
    private val width: Int,
) : WordRuler {
    private val layouts = HashMap<Words, WordsLayout>()

    override fun sizeOf(words: Words): Size = layoutOf(words).size

    fun layoutOf(words: Words): WordsLayout = layouts.getOrPut(words) {
        val look = styleOf(words.kind).copy(textAlign = TextAlign.Center)
        val pieces = textPiecesOf(words.text).map { piece ->
            measurer.measure(
                text = words.text.substring(startIndex = piece.start, endIndex = piece.end),
                style = look,
                constraints = Constraints(maxWidth = width),
            )
        }
        WordsLayout(pieces)
    }

    private fun styleOf(kind: WordKind): TextStyle = when (kind) {
        WordKind.Node -> style.textStyle
        WordKind.Link, WordKind.Note -> style.labelStyle
        WordKind.Title -> style.labelStyle.copy(fontWeight = FontWeight.Medium)
    }
}
