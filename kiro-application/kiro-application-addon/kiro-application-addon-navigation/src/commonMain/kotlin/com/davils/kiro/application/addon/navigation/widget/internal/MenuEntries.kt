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
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.menu.MenuScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class MenuEntries(
    private val menu: MenuTree,
    private val scope: CoroutineScope,
    private val icons: IconResolver,
    private val formats: Formats,
    private val shortcut: (ShortcutAction) -> String?,
    private val isCovered: Boolean,
    private val runner: ShortcutRunner?,
) {
    fun add(scope: MenuScope, node: MenuNode) {
        when (node) {
            is MenuNode.Item -> {
                scope.item(
                    label = node.label.text(formats),
                    onClick = { launch { val _ = menu.select(node) } },
                    enabled = node.isEnabled && isAvailable(node.shortcut),
                    icon = node.icon?.let(icons::resolve),
                    shortcut = node.shortcut?.let(shortcut),
                    key = node.id,
                )
            }

            is MenuNode.Action -> {
                add(scope = scope, node = node)
            }

            is MenuNode.Command -> {
                add(scope = scope, node = node)
            }

            is MenuNode.Group -> {
                scope.sub(label = node.label.text(formats), icon = node.icon?.let(icons::resolve), key = node.id) {
                    node.children.forEach { child -> add(scope = this, node = child) }
                }
            }

            is MenuNode.Separator -> {
                scope.separator()
            }
        }
    }

    override fun toString(): String = "MenuEntries(${menu.key.id})"

    private fun add(scope: MenuScope, node: MenuNode.Action) {
        val entry = MarkedEntry(
            key = node.name,
            label = node.label.text(formats),
            icon = node.icon?.let(icons::resolve),
            shortcut = node.shortcut?.let(shortcut),
            isEnabled = node.isEnabled && isAvailable(node.shortcut),
            isOn = node.isOn,
            onChoose = { launch { val _ = menu.run(node) } },
        )
        entry.addTo(scope = scope, mark = node.mark)
    }

    private fun add(scope: MenuScope, node: MenuNode.Command) {
        val entry = MarkedEntry(
            key = node.id,
            label = node.label.text(formats),
            icon = node.icon?.let(icons::resolve),
            shortcut = shortcut(node.action),
            isEnabled = isAvailable(node.action) && runner?.canRun(node.action) == true,
            isOn = node.isOn,
            onChoose = { val _ = runner?.run(node.action) },
        )
        entry.addTo(scope = scope, mark = node.mark)
    }

    private fun isAvailable(action: ShortcutAction?): Boolean = !isCovered || action?.isAvailableInDialogs == true

    private fun launch(block: suspend () -> Unit) {
        val _ = scope.launch { block() }
    }
}

internal fun looseOf(nodes: List<MenuNode>): List<MenuNode> {
    val kept = nodes.filter { node -> node !is MenuNode.Group }
    return kept.filterIndexed { index, node -> node !is MenuNode.Separator || isBetween(nodes = kept, index = index) }
}

internal fun isBetween(nodes: List<MenuNode>, index: Int): Boolean {
    val before = nodes.getOrNull(index - 1)
    val after = nodes.drop(index + 1)
    val hasAfter = after.any { node -> node !is MenuNode.Separator }
    return before != null && before !is MenuNode.Separator && hasAfter
}
