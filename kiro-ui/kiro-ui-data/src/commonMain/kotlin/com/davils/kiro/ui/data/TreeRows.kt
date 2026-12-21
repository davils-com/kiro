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

package com.davils.kiro.ui.data

internal class TreeRows(nodes: List<TreeNode>, expanded: Set<String>) {
    val rows: List<TreeRow> = buildList { flatten(nodes = nodes, expanded = expanded, depth = 0, parent = null) }

    private val reachable: List<TreeRow> = rows.filter { row -> !row.node.isDisabled }

    fun contains(id: String?): Boolean = rows.any { row -> row.id == id }

    fun tabStop(focused: String?, selected: Set<String>): String? {
        val isReachable = reachable.any { row -> row.id == focused }
        val chosen = reachable.firstOrNull { row -> row.id in selected }
        return focused.takeIf { isReachable } ?: chosen?.id ?: reachable.firstOrNull()?.id
    }

    fun command(key: TreeKey, id: String): TreeCommand? {
        val row = rows.firstOrNull { candidate -> candidate.id == id } ?: return null
        return when (key) {
            TreeKey.Previous -> focus(reachable.lastOrNull { other -> other.index < row.index })
            TreeKey.Next -> focus(reachable.firstOrNull { other -> other.index > row.index })
            TreeKey.First -> focus(reachable.firstOrNull())
            TreeKey.Last -> focus(reachable.lastOrNull())
            TreeKey.Open -> open(row)
            TreeKey.Close -> close(row)
            TreeKey.Activate -> TreeCommand.Activate(id)
            TreeKey.Toggle -> TreeCommand.Toggle(id)
            TreeKey.Rename -> TreeCommand.Rename(id)
            TreeKey.All -> TreeCommand.All(id)
        }
    }

    fun typeahead(id: String?, char: Char): String? {
        val start = reachable.indexOfFirst { row -> row.id == id } + 1
        val order = List(reachable.size) { step -> reachable[(start + step) % reachable.size] }
        return order.firstOrNull { row -> row.node.label.startsWith(char, ignoreCase = true) }?.id
    }

    private fun open(row: TreeRow): TreeCommand? {
        if (!row.node.isBranch) return null
        val child = reachable.firstOrNull { other -> other.parent == row.id }
        return focus(child)?.takeIf { row.isExpanded } ?: TreeCommand.Expand(row.id).takeIf { !row.isExpanded }
    }

    private fun close(row: TreeRow): TreeCommand? {
        if (row.node.isBranch && row.isExpanded) return TreeCommand.Collapse(row.id)
        val parent = reachable.firstOrNull { other -> other.id == row.parent }
        return focus(parent)
    }

    private fun focus(row: TreeRow?): TreeCommand? = row?.let { target -> TreeCommand.Focus(target.id) }

    private fun MutableList<TreeRow>.flatten(
        nodes: List<TreeNode>,
        expanded: Set<String>,
        depth: Int,
        parent: String?,
    ) {
        nodes.forEachIndexed { index, node ->
            val isExpanded = node.isBranch && node.id in expanded
            val row = TreeRow(
                index = size,
                node = node,
                depth = depth,
                parent = parent,
                isExpanded = isExpanded,
                position = index + 1,
                count = nodes.size,
            )
            add(row)
            if (isExpanded) flatten(nodes = node.children, expanded = expanded, depth = depth + 1, parent = node.id)
        }
    }
}
