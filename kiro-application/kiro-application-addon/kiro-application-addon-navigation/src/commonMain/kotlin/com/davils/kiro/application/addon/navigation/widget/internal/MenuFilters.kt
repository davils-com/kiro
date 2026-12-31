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

package com.davils.kiro.application.addon.navigation.widget.internal

import com.davils.kiro.application.addon.navigation.menu.MenuNode

internal fun filteredOf(nodes: List<MenuNode>, filter: (MenuNode) -> Boolean): List<MenuNode> {
    val kept = nodes.mapNotNull { node -> keptOf(node = node, filter = filter) }
    return kept.filterIndexed { index, node -> node !is MenuNode.Separator || isBetween(nodes = kept, index = index) }
}

internal fun countOf(group: MenuNode.Group): Int = group.children.sumOf { node ->
    when (node) {
        is MenuNode.Item, is MenuNode.Action, is MenuNode.Command -> 1
        is MenuNode.Group -> countOf(node)
        is MenuNode.Separator -> 0
    }
}

internal fun groupIdsOf(nodes: List<MenuNode>): Set<String> {
    val groups = nodes.filterIsInstance<MenuNode.Group>()
    return groups.flatMap { group -> listOf(group.id) + groupIdsOf(group.children) }.toSet()
}

internal fun openIdsOf(nodes: List<MenuNode>, isOpen: Boolean): Set<String> {
    val groups = nodes.filterIsInstance<MenuNode.Group>()
    val nested = groups.flatMap { group -> openIdsOf(nodes = group.children, isOpen = isOpen) }
    val open = groups.filter { group -> group.isInitiallyOpen ?: isOpen }
    return open.map { group -> group.id }.toSet() + nested
}

private fun keptOf(node: MenuNode, filter: (MenuNode) -> Boolean): MenuNode? = when (node) {
    is MenuNode.Item, is MenuNode.Action, is MenuNode.Command -> node.takeIf(filter)
    is MenuNode.Group -> node.takeIf(filter) ?: narrowed(group = node, filter = filter)
    is MenuNode.Separator -> node
}

private fun narrowed(group: MenuNode.Group, filter: (MenuNode) -> Boolean): MenuNode.Group? {
    val children = filteredOf(nodes = group.children, filter = filter)
    val isShown = children.any { child -> child !is MenuNode.Separator }
    if (!isShown) return null
    return MenuNode.Group(
        id = group.id,
        label = group.label,
        icon = group.icon,
        children = children,
        isActive = group.isActive,
        isInitiallyOpen = group.isInitiallyOpen,
    )
}
