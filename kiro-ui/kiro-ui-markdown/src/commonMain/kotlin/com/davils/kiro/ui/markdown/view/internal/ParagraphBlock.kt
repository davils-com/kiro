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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.flat
import com.davils.kiro.ui.markdown.internal.distinctNames

@Composable
internal fun ParagraphBlock(rendering: Rendering, block: MarkdownBlock.Paragraph, modifier: Modifier) {
    val images = remember(block) { imagesOf(block.content) }
    val ids = remember(block) { referencesIn(block.content) }
    val placed = modifier.anchored(anchors = rendering.anchors, ids = ids)
    if (images.isEmpty()) return InlineText(rendering = rendering, content = block.content, modifier = placed)
    val gap = Arrangement.spacedBy(rendering.style.imageGap)
    FlowRow(
        modifier = placed,
        horizontalArrangement = gap,
        verticalArrangement = gap,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        images.forEach { image -> ImageView(rendering = rendering, image = image) }
    }
}

@Composable
private fun ImageView(rendering: Rendering, image: MarkdownInline.Image) {
    val drawing = remember(rendering, image) { rendering.viewOf(image) }
    val painter = rendering.images.imageOf(image).takeIf { drawing == null }
    val ratio = painter?.ratio
    if (painter == null || ratio == null) return InlineText(rendering = rendering, content = listOf(image))
    Image(
        painter = painter,
        contentDescription = image.description.ifEmpty { null },
        modifier = Modifier
            .widthIn(max = painter.intrinsicSize.width.dp)
            .aspectRatio(ratio)
            .clip(rendering.style.imageShape),
    )
}

private fun imagesOf(content: List<MarkdownInline>): List<MarkdownInline.Image> {
    val images = content.filterIsInstance<MarkdownInline.Image>()
    val hasOther = content.any { inline -> inline !is MarkdownInline.Image && !isBlank(inline) }
    return images.takeUnless { hasOther }.orEmpty()
}

private fun isBlank(inline: MarkdownInline): Boolean {
    val isEmptyText = inline is MarkdownInline.Text && inline.text.isBlank()
    return isEmptyText || inline is MarkdownInline.SoftBreak || inline is MarkdownInline.LineBreak
}

private fun referencesIn(content: List<MarkdownInline>): List<String> {
    val references = flat(content).filterIsInstance<MarkdownInline.FootnoteReference>()
    return references.map { reference -> "${Anchors.REFERENCE}${reference.label}" }.distinctNames()
}
