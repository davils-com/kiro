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

package com.davils.kiro.gallery.navigation

import com.davils.kiro.application.addon.navigation.menu.MenuNode

internal fun matchesOf(nodes: List<MenuNode>, query: String): Map<MenuNode.Group, List<MenuNode.Item>> {
    val needle = query.trim()
    val groups = nodes.filterIsInstance<MenuNode.Group>()
    return groups.associateWith { group -> itemsOf(group = group, needle = needle) }.filterValues { items ->
        items.isNotEmpty()
    }
}

internal fun activeIdOf(nodes: List<MenuNode>): String? {
    val groups = nodes.filterIsInstance<MenuNode.Group>()
    val items = groups.flatMap { group -> group.children.filterIsInstance<MenuNode.Item>() }
    return items.firstOrNull { item -> item.isActive }?.id
}

private fun itemsOf(group: MenuNode.Group, needle: String): List<MenuNode.Item> {
    val items = group.children.filterIsInstance<MenuNode.Item>()
    val isGroupMatch = needle.isEmpty() || group.label.contains(needle, ignoreCase = true)
    if (isGroupMatch) return items
    return items.filter { item -> item.label.contains(needle, ignoreCase = true) }
}
