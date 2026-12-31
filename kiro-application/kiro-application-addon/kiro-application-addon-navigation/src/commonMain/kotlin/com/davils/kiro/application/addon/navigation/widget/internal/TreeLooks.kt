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
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.sidebar.SidebarStyle
import com.davils.kiro.ui.components.sidebar.tree.SidebarTreeScope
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
    private val isBeside: () -> Boolean,
    private val runner: ShortcutRunner?,
    val style: SidebarStyle,
) {
    fun SidebarTreeScope<String>.add(node: MenuNode) {
        when (node) {
            is MenuNode.Item -> {
                val text = node.badge?.let(badge)
                item(
                    value = node.id,
                    label = node.label.text(formats),
                    icon = iconOf(node.icon),
                    badge = text,
                    enabled = node.isEnabled,
                ) { launch { open(node) } }
            }

            is MenuNode.Action -> {
                item(
                    value = node.id,
                    label = node.label.text(formats),
                    icon = iconOf(node.icon),
                    enabled = node.isEnabled,
                ) { launch { val _ = menu.run(node) } }
            }

            is MenuNode.Command -> {
                item(
                    value = node.id,
                    label = node.label.text(formats),
                    icon = iconOf(node.icon),
                    enabled = runner?.canRun(node.action) == true,
                ) { val _ = runner?.run(node.action) }
            }

            is MenuNode.Group -> {
                sub(
                    value = node.id,
                    label = node.label.text(formats),
                    icon = iconOf(node.icon),
                    badge = groupBadge(node, countOf(node)),
                ) {
                    node.children.forEach { child -> add(child) }
                }
            }

            is MenuNode.Separator -> {
                separator()
            }
        }
    }

    override fun toString(): String = "TreeLooks(${menu.key.id})"

    private fun iconOf(key: IconKey?): IconGraphic? = key?.let(icons::resolve)

    private suspend fun open(node: MenuNode.Item) {
        val _ = when (isBeside()) {
            true -> menu.selectBeside(node)
            false -> menu.select(node)
        }
    }

    private fun launch(block: suspend () -> Unit) {
        val _ = scope.launch { block() }
    }
}
