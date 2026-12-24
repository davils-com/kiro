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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.document.MarkdownBlock

@Composable
internal fun BlockColumn(rendering: Rendering, blocks: List<MarkdownBlock>, gap: Dp, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        blocks.forEachIndexed { index, block ->
            key(index, block::class) {
                val above = gapAbove(rendering = rendering, block = block, gap = gap).takeIf { index > 0 } ?: 0.dp
                Block(rendering = rendering, block = block, modifier = Modifier.padding(top = above))
            }
        }
    }
}

internal fun gapAbove(rendering: Rendering, block: MarkdownBlock, gap: Dp): Dp {
    val prose = rendering.style.prose
    val extra = prose.headingGap.takeIf { block is MarkdownBlock.Heading } ?: 0.dp
    return gap + extra
}
