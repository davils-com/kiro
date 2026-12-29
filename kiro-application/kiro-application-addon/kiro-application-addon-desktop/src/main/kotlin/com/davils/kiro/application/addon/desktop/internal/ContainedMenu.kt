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

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.icons.IconGraphic

internal class ContainedMenu(private val scope: MenuScope, private val calls: Containment) : MenuScope {
    private var isBegun: Boolean = false
    private var isDivided: Boolean = false

    private fun divide() {
        if (isDivided) scope.separator()
        isDivided = false
        isBegun = true
    }

    override fun item(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        variant: MenuItemVariant,
        isInset: Boolean,
    ) {
        divide()
        scope.item(
            label = label,
            onClick = { calls.contained(name = ENTRY, action = onClick) },
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
            variant = variant,
            isInset = isInset,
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
        divide()
        scope.item(
            label = label,
            onClick = { calls.contained(name = ENTRY, action = onClick) },
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
            variant = variant,
            isInset = isInset,
            key = key,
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
        divide()
        scope.checkbox(
            label = label,
            checked = checked,
            onCheckedChange = { value -> calls.contained(name = ENTRY) { onCheckedChange(value) } },
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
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
        key: Any,
    ) {
        divide()
        scope.checkbox(
            label = label,
            checked = checked,
            onCheckedChange = { value -> calls.contained(name = ENTRY) { onCheckedChange(value) } },
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
            isInset = isInset,
            key = key,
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
        divide()
        scope.radio(
            label = label,
            value = value,
            selected = selected,
            onSelect = { chosen -> calls.contained(name = ENTRY) { onSelect(chosen) } },
            enabled = enabled,
            icon = icon,
            shortcut = shortcut,
            isInset = isInset,
        )
    }

    override fun label(text: String, isInset: Boolean) {
        divide()
        scope.label(text = text, isInset = isInset)
    }

    override fun separator() {
        isDivided = isBegun
    }

    override fun sub(
        label: String,
        icon: IconGraphic?,
        enabled: Boolean,
        variant: MenuItemVariant,
        isInset: Boolean,
        content: MenuScope.() -> Unit,
    ) {
        divide()
        scope.sub(
            label = label,
            icon = icon,
            enabled = enabled,
            variant = variant,
            isInset = isInset,
        ) { ContainedMenu(scope = this, calls = calls).content() }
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
        divide()
        scope.sub(
            label = label,
            icon = icon,
            enabled = enabled,
            variant = variant,
            isInset = isInset,
            key = key,
        ) { ContainedMenu(scope = this, calls = calls).content() }
    }

    private companion object {
        const val ENTRY: String = "tray-entry"
    }
}
