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

package com.davils.kiro.ui.components.sidebar.tree

import com.davils.kiro.ui.icons.IconGraphic

internal class TreeScope<T>(private val onSelect: (T) -> Unit) : SidebarTreeScope<T> {
    private val collected = mutableListOf<TreeItem<T>>()

    val items: List<TreeItem<T>>
        get() = collected.toList()

    override fun item(
        value: T,
        label: String,
        icon: IconGraphic?,
        badge: String?,
        enabled: Boolean,
        onClick: () -> Unit,
    ) {
        collected += TreeNode.Leaf(
            value = value,
            label = label,
            icon = icon,
            badge = badge,
            isEnabled = enabled,
            onClick = {
                onSelect(value)
                onClick()
            },
        )
    }

    override fun sub(
        value: T,
        label: String,
        icon: IconGraphic?,
        badge: String?,
        content: SidebarTreeScope<T>.() -> Unit,
    ) {
        val children = TreeScope(onSelect).apply(content).items
        collected += TreeNode.Branch(value = value, label = label, icon = icon, badge = badge, children = children)
    }

    override fun separator() {
        collected += TreeSeparator(position = collected.size)
    }
}
