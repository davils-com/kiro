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

internal class TableNode(
    start: Int,
    firstLine: Int,
    val columns: List<ColumnAlignment>,
    val header: List<String>,
    override val isBound: Boolean,
    private val budget: CellBudget,
) : BlockNode(start = start, firstLine = firstLine) {
    var cells: Int = 0
        private set

    private var isOpening: Boolean = true

    val rows: List<List<String>>
        field = mutableListOf()

    override val isText: Boolean = true

    init {
        spend(header.size)
    }

    override fun continues(cursor: LineCursor): Continuation {
        val isFull = cells > Limits.CELLS || budget.isSpent
        return Continuation.Unmatched.takeIf { cursor.isBlank || isFull } ?: Continuation.Matched
    }

    override fun add(line: String): Boolean {
        spend(columns.size)
        if (!isOpening) rows += TableRows.cellsOf(line).take(columns.size)
        isOpening = false
        return false
    }

    private fun spend(count: Int) {
        cells += count
        budget.spend(count)
    }
}
