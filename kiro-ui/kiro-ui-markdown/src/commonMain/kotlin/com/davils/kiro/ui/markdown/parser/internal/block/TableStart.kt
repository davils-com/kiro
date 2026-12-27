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

package com.davils.kiro.ui.markdown.parser.internal.block

import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.ColumnAlignment

internal object TableStart : BlockStart {
    override fun open(cursor: LineCursor, blocks: OpenBlocks): Boolean {
        val paragraph = blocks.container as? ParagraphNode
        val columns = columnsAt(cursor).takeUnless { cursor.isIndented || blocks.cells.isSpent }
        val header = paragraph?.takeIf { columns != null }?.let { above -> TableRows.cellsOf(above.lastText) }
        if (paragraph == null || columns == null || header?.size != columns.size) return false
        val first = blocks.previous
        val table = TableNode(
            start = first.start,
            firstLine = first.number,
            columns = columns,
            header = header,
            isBound = paragraph.size > 1,
            budget = blocks.cells,
        )
        blocks.openTable(paragraph = paragraph, table = table)
        cursor.skip(cursor.text.length)
        return true
    }

    private fun columnsAt(cursor: LineCursor): List<ColumnAlignment>? {
        val line = cursor.text.takeIf { text -> text.any { character -> character in "|:" } }
        val columns = line?.let { text -> TableRows.alignmentsOf(text.substring(cursor.next)) }
        return columns?.takeIf { found -> found.size <= Limits.COLUMNS }
    }
}
