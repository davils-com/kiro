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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.markdown.document.MarkdownBlock

@Composable
internal fun QuoteBlock(rendering: Rendering, block: MarkdownBlock.Quote, modifier: Modifier) {
    val prose = rendering.style.prose
    CompositionLocalProvider(
        LocalContentColor provides prose.quoteColor,
        LocalTextStyle provides prose.quoteStyle,
    ) {
        rendering.Blocks(
            blocks = block.blocks,
            modifier = modifier
                .barred(color = prose.quoteBarColor, width = prose.quoteBarWidth)
                .padding(start = prose.quoteBarWidth + prose.quoteGap),
        )
    }
}

private fun Modifier.barred(color: Color, width: Dp): Modifier = drawBehind {
    val thickness = width.toPx()
    val left = (size.width - thickness).takeIf { layoutDirection == LayoutDirection.Rtl } ?: 0f
    drawRect(color = color, topLeft = Offset(x = left, y = 0f), size = Size(width = thickness, height = size.height))
}
