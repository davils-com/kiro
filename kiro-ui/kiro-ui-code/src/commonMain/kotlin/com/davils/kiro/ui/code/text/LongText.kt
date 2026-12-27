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

package com.davils.kiro.ui.code.text

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Shows a text that may be of any length, such as the output of another program or the source of what cannot be drawn.
 * A text that is longer than one of its [pieces][textPiecesOf] stands in several texts below each other.
 *
 * @param text the text.
 * @param modifier the modifier of the text.
 * @param style the style of the text, by default the current text style.
 * @param color the color of the text, or [Color.Unspecified] to take it from [style] or the content color.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun LongText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    val pieces = remember(text) {
        textPiecesOf(text).map { piece -> text.substring(startIndex = piece.start, endIndex = piece.end) }
    }
    if (pieces.size == 1) {
        Text(text = text, modifier = modifier, style = style, color = color)
        return
    }
    Column(modifier = modifier) {
        pieces.forEach { piece -> Text(text = piece, style = style, color = color) }
    }
}
