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

internal sealed interface MenuBlock {
    val key: String

    class Loose(val nodes: List<MenuNode>) : MenuBlock {
        override val key: String get() = "loose:${nodes.first().id}"
    }

    class Group(val group: MenuNode.Group) : MenuBlock {
        val runs: List<List<MenuNode>> = runsOf(group.children)

        override val key: String get() = "group:${group.id}"
    }

    class Separator(id: String) : MenuBlock {
        override val key: String = "separator:$id"
    }
}

internal fun blocksOf(nodes: List<MenuNode>): List<MenuBlock> {
    val blocks = mutableListOf<MenuBlock>()
    val loose = mutableListOf<MenuNode>()
    val flush = {
        if (loose.isNotEmpty()) blocks += MenuBlock.Loose(loose.toList())
        loose.clear()
    }
    nodes.forEach { node ->
        when (node) {
            is MenuNode.Item, is MenuNode.Action -> {
                loose += node
            }

            is MenuNode.Group -> {
                flush()
                blocks += MenuBlock.Group(node)
            }

            is MenuNode.Separator -> {
                flush()
                blocks += MenuBlock.Separator(node.id)
            }
        }
    }
    flush()
    return blocks.toList()
}

internal fun runsOf(nodes: List<MenuNode>): List<List<MenuNode>> {
    val runs = mutableListOf<List<MenuNode>>()
    val run = mutableListOf<MenuNode>()
    nodes.forEach { node ->
        if (node is MenuNode.Separator) {
            if (run.isNotEmpty()) runs += run.toList()
            run.clear()
        }
        if (node !is MenuNode.Separator) run += node
    }
    if (run.isNotEmpty()) runs += run.toList()
    return runs.toList()
}

internal fun activeIdOf(nodes: List<MenuNode>): String? = nodes.firstNotNullOfOrNull { node ->
    when (node) {
        is MenuNode.Item -> node.id.takeIf { node.isActive }
        is MenuNode.Group -> activeIdOf(node.children)
        is MenuNode.Action, is MenuNode.Separator -> null
    }
}
