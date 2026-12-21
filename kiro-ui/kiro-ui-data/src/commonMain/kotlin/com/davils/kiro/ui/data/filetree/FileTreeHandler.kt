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

package com.davils.kiro.ui.data.filetree

import androidx.compose.ui.state.ToggleableState
import com.davils.kiro.ui.data.TreeCommand
import com.davils.kiro.ui.data.TreeHandler
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.TreeRow
import com.davils.kiro.ui.data.TreeRows
import com.davils.kiro.ui.data.TreeState

internal class FileTreeHandler(
    private val state: TreeState,
    private val statuses: Map<String, FileStatus>,
    private val style: FileTreeStyle,
    private val onSelect: (TreeNode) -> Unit,
) : TreeHandler {
    override fun isSelected(row: TreeRow): Boolean = row.id in state.selected

    override fun isEditing(row: TreeRow): Boolean = false

    override fun stateOf(row: TreeRow): String {
        val mark = statuses[row.id]?.let { status -> style.marks[status]?.label }
        val opening = (style.expandedText.takeIf { row.isExpanded } ?: style.collapsedText).takeIf { row.node.isBranch }
        return listOfNotNull(mark, opening).joinToString(separator = ", ")
    }

    override fun toggleStateOf(row: TreeRow): ToggleableState? = null

    override fun click(row: TreeRow) {
        open(row)
    }

    override fun run(command: TreeCommand, rows: TreeRows): Boolean {
        val isOpening = command is TreeCommand.Activate || command is TreeCommand.Toggle
        val row = rows.rows.firstOrNull { candidate -> candidate.id == command.id }?.takeIf { isOpening }
        row?.let(::open)
        return row != null
    }

    private fun open(row: TreeRow) {
        if (row.node.isBranch) {
            state.toggle(row.id)
            return
        }
        state.selected = setOf(row.id)
        onSelect(row.node)
    }
}
