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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.table.TableRowScope
import com.davils.kiro.ui.markdown.document.ColumnAlignment
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.TableCell
import com.davils.kiro.ui.markdown.document.plainText

@Composable
internal fun TableBlock(rendering: Rendering, block: MarkdownBlock.Table, modifier: Modifier) {
    val titles = block.header.map { cell -> cell.content.plainText() }
    Table(modifier = modifier, style = rendering.style.table) {
        header { cells(rendering = rendering, block = block, cells = block.header, titles = emptyList()) }
        block.rows.forEach { row ->
            row { cells(rendering = rendering, block = block, cells = row, titles = titles) }
        }
    }
}

private fun TableRowScope.cells(
    rendering: Rendering,
    block: MarkdownBlock.Table,
    cells: List<TableCell>,
    titles: List<String>,
) {
    block.columns.zip(cells).forEachIndexed { index, [column, shown] ->
        cell(alignment = alignmentOf(column), header = titles.getOrNull(index)) {
            Box(modifier = Modifier.widthIn(max = rendering.style.cellMaxWidth)) {
                if (shown.content.isNotEmpty()) InlineText(rendering = rendering, content = shown.content)
            }
        }
    }
    val missing = block.columns.size - cells.size
    if (missing > 0) cell(span = missing) {}
}

private fun alignmentOf(column: ColumnAlignment): Alignment.Horizontal = when (column) {
    ColumnAlignment.Default, ColumnAlignment.Start -> Alignment.Start
    ColumnAlignment.Center -> Alignment.CenterHorizontally
    ColumnAlignment.End -> Alignment.End
}
