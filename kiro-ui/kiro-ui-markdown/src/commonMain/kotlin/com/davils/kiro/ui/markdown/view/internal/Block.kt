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

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.code.text.LongText
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.separator.SeparatorStyle
import com.davils.kiro.ui.markdown.document.MarkdownBlock

@Composable
internal fun Block(rendering: Rendering, block: MarkdownBlock, modifier: Modifier) {
    val view = remember(rendering, block) { rendering.viewOf(block) }
    if (view != null) return Box(modifier = modifier) { rendering.view() }
    when (block) {
        is MarkdownBlock.Heading -> HeadingBlock(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Paragraph -> ParagraphBlock(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Code -> CodeFence(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Quote -> QuoteBlock(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Callout -> CalloutBlock(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Listing -> ListBlock(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Table -> TableBlock(rendering = rendering, block = block, modifier = modifier)
        is MarkdownBlock.Rule -> RuleBlock(rendering = rendering, modifier = modifier)
        is MarkdownBlock.Html -> SourceText(rendering = rendering, text = block.text, modifier = modifier)
        is MarkdownBlock.Custom -> SourceText(rendering = rendering, text = block.source, modifier = modifier)
    }
}

@Composable
private fun RuleBlock(rendering: Rendering, modifier: Modifier) {
    val prose = rendering.style.prose
    val look = SeparatorStyle(thickness = prose.ruleThickness, color = prose.ruleColor)
    Separator(modifier = modifier, style = look)
}

@Composable
private fun SourceText(rendering: Rendering, text: String, modifier: Modifier) {
    val style = rendering.style
    LongText(text = text.trimEnd('\n'), modifier = modifier, style = style.sourceStyle, color = style.sourceColor)
}
