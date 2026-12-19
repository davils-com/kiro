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

import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.sidebar.SidebarStyle
import com.davils.kiro.ui.components.sidebar.tree.SidebarTreeScope
import com.davils.kiro.ui.components.sidebar.tree.SidebarTreeState
import com.davils.kiro.ui.icons.IconGraphic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class TreeLooks(
    private val menu: MenuTree,
    private val scope: CoroutineScope,
    private val icons: IconResolver,
    private val formats: Formats,
    private val badge: (Badge) -> String,
    private val groupBadge: (MenuNode.Group, Int) -> String?,
    val style: SidebarStyle,
) {
    fun SidebarTreeScope<String>.add(node: MenuNode, state: SidebarTreeState<String>) {
        when (node) {
            is MenuNode.Item -> {
                val text = node.badge?.let(badge)
                item(
                    value = node.id,
                    label = node.label.text(formats),
                    icon = iconOf(node.icon),
                    badge = text,
                    enabled = node.isEnabled,
                ) { launch(state) { menu.select(node) } }
            }

            is MenuNode.Action -> {
                item(value = node.id, label = node.label.text(formats), icon = iconOf(node.icon)) {
                    launch(state) { menu.run(node) }
                }
            }

            is MenuNode.Group -> {
                sub(
                    value = node.id,
                    label = node.label.text(formats),
                    icon = iconOf(node.icon),
                    badge = groupBadge(node, countOf(node)),
                ) {
                    node.children.forEach { child -> add(node = child, state = state) }
                }
            }

            is MenuNode.Separator -> {
                separator()
            }
        }
    }

    override fun toString(): String = "TreeLooks(${menu.key.id})"

    private fun iconOf(key: IconKey?): IconGraphic? = key?.let(icons::resolve)

    private fun launch(state: SidebarTreeState<String>, block: suspend () -> Unit) {
        scope.launch {
            block()
            activeIdOf(menu.nodes.value)?.let(state::select)
        }
    }
}
