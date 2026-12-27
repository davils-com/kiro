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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kore.core.annotation.DavilsInternal

private const val ROOT: Int = 0

internal class MenuTree private constructor(
    private val first: Int,
    private val entries: List<NativeMenuEntry>,
    val revision: Int,
    val root: MenuNode,
) {
    private val nodes: Map<Int, MenuNode> = flattened(root).associateBy(MenuNode::id)

    val isEmpty: Boolean get() = root.children.isEmpty()

    val all: List<MenuNode> get() = nodes.values.toList()

    fun node(id: Int): MenuNode? = nodes[id]

    fun next(entries: List<NativeMenuEntry>): MenuTree {
        val isSame = shapeOf(entries) == shapeOf(this.entries) && !isMoved(entries)
        val start = first.takeIf { isSame } ?: first + nodes.size
        val number = revision.takeIf { isSame } ?: revision + 1
        return MenuTree(first = start, entries = entries, revision = number, root = rootOf(entries, start))
    }

    private fun isMoved(next: List<NativeMenuEntry>): Boolean {
        val labels = labelsOf(entries)
        val nextLabels = labelsOf(next)
        if (keysOf(entries) != keysOf(next)) return true
        val renamed = labels.zip(nextLabels).filter { [old, new] -> old != new }
        return renamed.any { [old, new] -> old in nextLabels || new in labels }
    }

    fun changedFrom(previous: MenuTree): List<MenuNode> =
        nodes.values.filter { node -> previous.node(node.id)?.let(node::changedFrom) == true }

    override fun toString(): String = "MenuTree(revision=$revision, nodes=${nodes.size})"

    companion object {
        val Empty: MenuTree =
            MenuTree(first = 1, entries = emptyList(), revision = 1, root = rootOf(emptyList(), start = 1))

        private fun rootOf(entries: List<NativeMenuEntry>, start: Int): MenuNode {
            val ids = generateSequence(start, Int::inc).iterator()
            val children = entries.map { entry -> MenuNodes.of(entry, ids) }
            return MenuNode(id = ROOT, properties = MenuNodes.Submenu, children = children, action = null)
        }

        private fun flattened(node: MenuNode): List<MenuNode> = listOf(node) + node.children.flatMap(::flattened)

        private fun labelsOf(entries: List<NativeMenuEntry>): List<String> = entries.flatMap { entry ->
            when (entry) {
                is NativeMenuEntry.Item -> listOf(entry.label)
                is NativeMenuEntry.Checkbox -> listOf(entry.label)
                is NativeMenuEntry.Radio -> listOf(entry.label)
                is NativeMenuEntry.Menu -> listOf(entry.label) + labelsOf(entry.entries)
                NativeMenuEntry.Separator -> emptyList()
            }
        }

        private fun keysOf(entries: List<NativeMenuEntry>): List<Any?> = entries.flatMap { entry ->
            when (entry) {
                is NativeMenuEntry.Item -> listOf(entry.key)
                is NativeMenuEntry.Checkbox -> listOf(entry.key)
                is NativeMenuEntry.Radio -> listOf(entry.key)
                is NativeMenuEntry.Menu -> listOf(entry.key) + keysOf(entry.entries)
                NativeMenuEntry.Separator -> emptyList()
            }
        }

        private fun shapeOf(entries: List<NativeMenuEntry>): List<String> = entries.flatMap { entry ->
            val inner = (entry as? NativeMenuEntry.Menu)?.run { listOf("(") + shapeOf(this.entries) + ")" }
            listOf(entry::class.simpleName.orEmpty()) + inner.orEmpty()
        }
    }
}
