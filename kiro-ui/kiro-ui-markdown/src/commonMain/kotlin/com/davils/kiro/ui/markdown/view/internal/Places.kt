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

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.flat

internal fun headingPlaces(document: MarkdownDocument): Map<String, Int> {
    val indices = document.blocks.indices.filter { index -> document.blocks[index] is MarkdownBlock.Heading }
    return document.outline.zip(indices).associate { [entry, index] -> entry.id to index }
}

internal fun footnotePlaces(document: MarkdownDocument): Map<String, Int> {
    if (document.footnotes.isEmpty()) return emptyMap()
    val notes = document.footnotes.associate { note -> "${Anchors.FOOTNOTE}${note.label}" to document.blocks.size }
    val references = mutableMapOf<String, Int>()
    document.blocks.forEachIndexed { index, block ->
        labelsIn(block).forEach { label ->
            val id = "${Anchors.REFERENCE}$label"
            if (id !in references) references[id] = index
        }
    }
    return notes + references
}

private fun labelsIn(block: MarkdownBlock): List<String> {
    val texts = flat(inlinesOf(block)).filterIsInstance<MarkdownInline.FootnoteReference>()
    return texts.map { reference -> reference.label } + blocksOf(block).flatMap(::labelsIn)
}

private fun inlinesOf(block: MarkdownBlock): List<MarkdownInline> = when (block) {
    is MarkdownBlock.Heading -> block.content
    is MarkdownBlock.Paragraph -> block.content
    is MarkdownBlock.Table -> (listOf(block.header) + block.rows).flatten().flatMap { cell -> cell.content }
    is MarkdownBlock.Quote, is MarkdownBlock.Callout, is MarkdownBlock.Listing -> emptyList()
    is MarkdownBlock.Code, is MarkdownBlock.Rule, is MarkdownBlock.Html, is MarkdownBlock.Custom -> emptyList()
}

private fun blocksOf(block: MarkdownBlock): List<MarkdownBlock> = when (block) {
    is MarkdownBlock.Quote -> block.blocks
    is MarkdownBlock.Callout -> block.blocks
    is MarkdownBlock.Listing -> block.items.flatMap { item -> item.blocks }
    is MarkdownBlock.Heading, is MarkdownBlock.Paragraph, is MarkdownBlock.Table -> emptyList()
    is MarkdownBlock.Code, is MarkdownBlock.Rule, is MarkdownBlock.Html, is MarkdownBlock.Custom -> emptyList()
}
