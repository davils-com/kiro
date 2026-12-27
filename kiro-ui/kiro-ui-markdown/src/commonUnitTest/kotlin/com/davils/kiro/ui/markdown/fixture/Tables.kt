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

package com.davils.kiro.ui.markdown.fixture

import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument

private const val ROWS: Int = 98

internal val emptyTable: String = lines(
    "|".repeat(Limits.COLUMNS + 1),
    "|" + "-|".repeat(Limits.COLUMNS),
    List(ROWS) { "|" }.joinToString("\n"),
    "",
    "",
)

internal fun MarkdownDocument.cells(): Int = cellsIn(blocks) + footnotes.sumOf { note -> cellsIn(note.blocks) }

private fun cellsIn(blocks: List<MarkdownBlock>): Int = blocks.sumOf(::cellsIn)

private fun cellsIn(block: MarkdownBlock): Int = when (block) {
    is MarkdownBlock.Table -> block.columns.size * (block.rows.size + 1)
    is MarkdownBlock.Quote -> cellsIn(block.blocks)
    is MarkdownBlock.Callout -> cellsIn(block.blocks)
    is MarkdownBlock.Listing -> block.items.sumOf { item -> cellsIn(item.blocks) }
    is MarkdownBlock.Heading, is MarkdownBlock.Paragraph, is MarkdownBlock.Code -> 0
    is MarkdownBlock.Rule, is MarkdownBlock.Html, is MarkdownBlock.Custom -> 0
}
