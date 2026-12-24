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

import com.davils.kiro.ui.markdown.document.ColumnAlignment

internal object TableRows {
    fun cellsOf(line: String): List<String> {
        val row = line.trim()
        val cells = mutableListOf<String>()
        val cell = StringBuilder()
        var index = 1.takeIf { row.startsWith('|') } ?: 0
        while (index < row.length) {
            val isEscaped = row[index] == '\\' && row.getOrNull(index + 1) == '|'
            val isEnd = row[index] == '|'
            if (isEnd) cells += cell.taken()
            if (!isEnd) cell.append('|'.takeIf { isEscaped } ?: row[index])
            index += 2.takeIf { isEscaped } ?: 1
        }
        if (cell.isNotBlank()) cells += cell.taken()
        return cells
    }

    fun alignmentsOf(line: String): List<ColumnAlignment>? {
        val isRow = line.isNotEmpty() && line.all { character -> character in "|:- \t" }
        if (!isRow) return null
        val alignments = cellsOf(line).map(::alignmentOf)
        return alignments.filterNotNull().takeIf { known -> known.isNotEmpty() && known.size == alignments.size }
    }

    private fun alignmentOf(cell: String): ColumnAlignment? {
        val dashes = cell.removePrefix(":").removeSuffix(":")
        val isStart = cell.startsWith(':')
        val isEnd = cell.endsWith(':')
        val isMark = dashes.isNotEmpty() && dashes.all { character -> character == '-' }
        val side = ColumnAlignment.Start.takeIf { isStart } ?: ColumnAlignment.End.takeIf { isEnd }
        val alignment = ColumnAlignment.Center.takeIf { isStart && isEnd } ?: side ?: ColumnAlignment.Default
        return alignment.takeIf { isMark }
    }

    private fun StringBuilder.taken(): String {
        val text = trim().toString()
        clear()
        return text
    }
}
