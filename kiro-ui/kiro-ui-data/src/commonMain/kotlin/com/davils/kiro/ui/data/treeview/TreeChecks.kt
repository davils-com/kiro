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
import com.davils.kiro.ui.data.TreeNode

internal class TreeChecks(private val strategy: TreeCheckStrategy) {
    fun stateOf(node: TreeNode, checked: Set<String>): ToggleableState {
        val isCascading = strategy == TreeCheckStrategy.Cascade && node.children.isNotEmpty()
        if (!isCascading) return ToggleableState(value = node.id in checked)
        val states = node.children.map { child -> stateOf(node = child, checked = checked) }.toSet()
        return states.singleOrNull()?.takeIf { state -> state != ToggleableState.Indeterminate }
            ?: ToggleableState.Indeterminate
    }

    fun toggle(nodes: List<TreeNode>, node: TreeNode, checked: Set<String>): Set<String> {
        val isChecking = stateOf(node = node, checked = checked) != ToggleableState.On
        val isIndependent = strategy == TreeCheckStrategy.Independent
        if (isIndependent) return checked.toggledTo(ids = setOf(node.id), on = isChecking)
        val changed = checked.toggledTo(ids = idsOf(node), on = isChecking).toMutableSet()
        nodes.forEach { root -> settle(node = root, checked = changed) }
        return changed.toSet()
    }

    fun settled(nodes: List<TreeNode>, checked: Set<String>): Set<String> {
        if (strategy == TreeCheckStrategy.Independent) return checked
        val changed = checked.toMutableSet()
        nodes.forEach { root ->
            spread(node = root, isChecked = false, checked = changed)
            settle(node = root, checked = changed)
        }
        return changed.toSet()
    }

    private fun spread(node: TreeNode, isChecked: Boolean, checked: MutableSet<String>) {
        val isOn = isChecked || node.id in checked
        if (isOn) checked += node.id
        node.children.forEach { child -> spread(node = child, isChecked = isOn, checked = checked) }
    }

    private fun settle(node: TreeNode, checked: MutableSet<String>) {
        if (node.children.isEmpty()) return
        node.children.forEach { child -> settle(node = child, checked = checked) }
        val isFull = node.children.all { child -> child.id in checked }
        if (isFull) checked += node.id
        if (!isFull) checked -= node.id
    }

    private fun idsOf(node: TreeNode): Set<String> = setOf(node.id) + node.children.flatMap(::idsOf)

    private fun Set<String>.toggledTo(ids: Set<String>, on: Boolean): Set<String> {
        if (on) return this + ids
        return this - ids
    }
}
