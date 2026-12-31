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

package com.davils.kiro.application.addon.navigation.menu

/**
 * Returns the way from the top of a menu to the first item that matches: the groups around it from the outside to the
 * inside, and the item itself at the end.
 *
 * @param predicate whether an item is the one that is looked for, such as the active one or that of a route.
 * @return the way, empty if no item matches.
 * @since 1.0.0
 */
public fun List<MenuNode>.trailTo(predicate: (item: MenuNode.Item) -> Boolean): List<MenuNode> {
    val trails = asSequence().map { node -> trailThrough(node = node, predicate = predicate) }
    return trails.firstOrNull { trail -> trail.isNotEmpty() }.orEmpty()
}

private fun trailThrough(node: MenuNode, predicate: (MenuNode.Item) -> Boolean): List<MenuNode> = when (node) {
    is MenuNode.Item -> listOf(node).filter(predicate)
    is MenuNode.Group -> trailInside(group = node, predicate = predicate)
    is MenuNode.Action, is MenuNode.Command, is MenuNode.Separator -> emptyList()
}

private fun trailInside(group: MenuNode.Group, predicate: (MenuNode.Item) -> Boolean): List<MenuNode> {
    val inside = group.children.trailTo(predicate)
    if (inside.isEmpty()) return emptyList()
    return listOf(group) + inside
}
