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

package com.davils.kiro.ui.data.treeview

import androidx.compose.ui.state.ToggleableState
import com.davils.kiro.ui.data.TreeCommand
import com.davils.kiro.ui.data.TreeHandler
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.TreeRow
import com.davils.kiro.ui.data.TreeRows
import com.davils.kiro.ui.data.TreeState
import com.davils.kiro.ui.data.toggled

internal class TreeViewHandler(
    private val nodes: List<TreeNode>,
    private val state: TreeState,
    private val options: TreeViewOptions,
    private val style: TreeViewStyle,
    private val renaming: TreeRenaming,
    private val checked: Set<String>,
) : TreeHandler {
    private val checks: TreeChecks? = options.checks?.let(::TreeChecks)

    override fun isSelected(row: TreeRow): Boolean =
        options.selection != TreeSelectionMode.None && row.id in state.selected

    override fun isEditing(row: TreeRow): Boolean = renaming.editing == row.id

    override fun stateOf(row: TreeRow): String {
        val opening = style.expandedText.takeIf { row.isExpanded } ?: style.collapsedText
        return opening.takeIf { row.node.isBranch }.orEmpty()
    }

    override fun toggleStateOf(row: TreeRow): ToggleableState? = checks?.stateOf(node = row.node, checked = checked)

    override fun click(row: TreeRow) {
        choose(row)
    }

    override fun run(command: TreeCommand, rows: TreeRows): Boolean {
        val row = rows.rows.firstOrNull { candidate -> candidate.id == command.id } ?: return false
        return when (command) {
            is TreeCommand.Activate -> choose(row)
            is TreeCommand.Toggle -> check(row) || choose(row)
            is TreeCommand.Rename -> renaming.start(row)
            is TreeCommand.All -> chooseAll(rows)
            is TreeCommand.Focus, is TreeCommand.Expand, is TreeCommand.Collapse -> false
        }
    }

    fun check(row: TreeRow): Boolean {
        val strategy = checks ?: return false
        state.checked = strategy.toggle(nodes = nodes, node = row.node, checked = checked)
        return true
    }

    private fun choose(row: TreeRow): Boolean {
        when (options.selection) {
            TreeSelectionMode.None -> {
                if (row.node.isBranch) state.toggle(row.id)
            }

            TreeSelectionMode.Single -> {
                state.selected = setOf(row.id)
            }

            TreeSelectionMode.Multiple -> {
                state.selected = toggled(names = state.selected, name = row.id)
            }
        }
        return true
    }

    private fun chooseAll(rows: TreeRows): Boolean {
        val isMultiple = options.selection == TreeSelectionMode.Multiple
        val reachable = rows.rows.filter { row -> !row.node.isDisabled }
        if (isMultiple) state.selected = reachable.mapTo(mutableSetOf(), TreeRow::id)
        return isMultiple
    }
}
