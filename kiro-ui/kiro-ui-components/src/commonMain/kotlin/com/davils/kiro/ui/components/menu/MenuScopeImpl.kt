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

package com.davils.kiro.ui.components.menu

import com.davils.kiro.ui.icons.IconGraphic

internal class MenuScopeImpl(private val isClosedByMarks: Boolean = false) : MenuScope {
    private val collected = mutableListOf<MenuEntry>()

    private var group: String? = null

    val entries: List<MenuEntry> get() = collected.toList()

    override fun item(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        variant: MenuItemVariant,
        isInset: Boolean,
    ) {
        item(
            label = label,
            onClick = onClick,
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
            variant = variant,
            isInset = isInset,
            key = label,
        )
    }

    override fun item(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        variant: MenuItemVariant,
        isInset: Boolean,
        key: Any,
    ) {
        collected += MenuEntry.Action(
            identity = MenuIdentity(group = group, value = key),
            label = label,
            onClick = onClick,
            isEnabled = enabled,
            icon = icon,
            shortcut = shortcut,
            isDestructive = variant == MenuItemVariant.Destructive,
            isInset = isInset,
        )
    }

    override fun checkbox(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
    ) {
        checkbox(
            label = label,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
            isInset = isInset,
            key = label,
        )
    }

    override fun checkbox(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
        key: Any,
    ) {
        collected += MenuEntry.Check(
            identity = MenuIdentity(group = group, value = key),
            label = label,
            isChecked = checked,
            onCheckedChange = onCheckedChange,
            isEnabled = enabled,
            icon = icon,
            shortcut = shortcut,
            isInset = isInset,
            isClosing = isClosedByMarks,
        )
    }

    override fun <T> radio(
        label: String,
        value: T,
        selected: T,
        onSelect: (T) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
    ) {
        collected += MenuEntry.Radio(
            identity = MenuIdentity(group = group, value = value),
            label = label,
            isSelected = value == selected,
            onSelect = { onSelect(value) },
            isEnabled = enabled,
            isClosing = isClosedByMarks,
            icon = icon,
            shortcut = shortcut,
            isInset = isInset,
        )
    }

    override fun label(text: String, isInset: Boolean) {
        group = text
        collected += MenuEntry.Label(text = text, isInset = isInset)
    }

    override fun separator() {
        collected += MenuEntry.Separator
    }

    override fun sub(
        label: String,
        icon: IconGraphic?,
        enabled: Boolean,
        variant: MenuItemVariant,
        isInset: Boolean,
        content: MenuScope.() -> Unit,
    ) {
        sub(
            label = label,
            icon = icon,
            enabled = enabled,
            variant = variant,
            isInset = isInset,
            key = label,
            content = content,
        )
    }

    override fun sub(
        label: String,
        icon: IconGraphic?,
        enabled: Boolean,
        variant: MenuItemVariant,
        isInset: Boolean,
        key: Any,
        content: MenuScope.() -> Unit,
    ) {
        collected += MenuEntry.Sub(
            identity = MenuIdentity(group = group, value = key),
            label = label,
            icon = icon,
            isEnabled = enabled,
            isDestructive = variant == MenuItemVariant.Destructive,
            isInset = isInset,
            entries = MenuScopeImpl(isClosedByMarks).apply(content).entries,
        )
    }
}
