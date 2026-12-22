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

import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.addon.desktop.tray.TrayMenuScope
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.icons.IconGraphic

internal class TrayMenuScopeImpl(
    private val scope: MenuScope,
    override val session: DesktopSession,
    override val isDark: Boolean,
    override val formats: Formats,
    private val entries: List<TrayEntry>,
    private val calls: Calls,
) : TrayMenuScope, MenuScope by scope {
    private var isContributed: Boolean = false

    override fun item(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        variant: MenuItemVariant,
        isInset: Boolean,
    ) {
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

    override fun checkbox(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
    ) {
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

    override fun sub(
        label: String,
        icon: IconGraphic?,
        enabled: Boolean,
        variant: MenuItemVariant,
        isInset: Boolean,
        content: MenuScope.() -> Unit,
    ) {
        scope.sub(label = label, icon = icon, enabled = enabled, variant = variant, isInset = isInset) {
            val inner = TrayMenuScopeImpl(
                scope = this,
                session = session,
                isDark = isDark,
                formats = formats,
                entries = emptyList(),
                calls = calls,
            )
            inner.content()
        }
    }

    override fun show(label: String) {
        item(label = label, onClick = session::show)
    }

    override fun show(label: Message) {
        show(label.text())
    }

    override fun quit(label: Message) {
        quit(label.text())
    }

    override fun quit(label: String) {
        item(label = label, onClick = session::quit)
    }

    override fun contributions() {
        if (isContributed) return
        isContributed = true
        entries.forEach { entry -> calls.contained(name = MENU) { with(entry) { describe() } } }
    }

    fun describe(menu: TrayMenuScope.() -> Unit) {
        calls.contained(name = MENU) { menu() }
        val isComplete = isContributed || entries.isEmpty()
        if (isComplete) return
        separator()
        contributions()
    }

    private companion object {
        const val ENTRY: String = "tray-entry"
        const val MENU: String = "tray-menu"
    }
}
