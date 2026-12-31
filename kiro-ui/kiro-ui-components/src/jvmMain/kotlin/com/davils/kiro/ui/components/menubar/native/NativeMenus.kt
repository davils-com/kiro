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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.components.menubar.native

import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuIdentity
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.menu.MenuScopeImpl
import com.davils.kiro.ui.components.menubar.internal.MenubarMenu
import com.davils.kore.core.annotation.DavilsInternal

private val nothing: () -> Unit = {}

/**
 * Collects the entries that [content] declares and translates them into entries of a menu that the operating system
 * draws. A label becomes an item that is not enabled, a shortcut is parsed into a key shortcut, and icons, insets and
 * variants are dropped, since the operating system draws its menus in its own way.
 *
 * @param content declares the entries of the menu.
 * @return the entries of the menu, in the order [content] declares them.
 * @since 1.0.0
 */
@DavilsInternal
public fun nativeEntriesOf(content: MenuScope.() -> Unit): List<NativeMenuEntry> {
    val scope = MenuScopeImpl().apply(content)
    return nativeEntriesOf(scope.entries)
}

internal fun nativeMenusOf(menus: List<MenubarMenu>): List<NativeMenuEntry.Menu> = menus.map { menu ->
    NativeMenuEntry.Menu(label = menu.label, isEnabled = menu.isEnabled, entries = nativeEntriesOf(menu.entries))
}

private fun nativeEntriesOf(entries: List<MenuEntry>): List<NativeMenuEntry> = entries.map(::nativeEntryOf)

private fun keyOf(identity: Any, label: String): Any? =
    (identity as? MenuIdentity)?.value?.takeIf { key -> key != label }

private fun nativeEntryOf(entry: MenuEntry): NativeMenuEntry = when (entry) {
    is MenuEntry.Action -> {
        NativeMenuEntry.Item(
            label = entry.label,
            isEnabled = entry.isEnabled,
            shortcut = entry.shortcut?.let(ShortcutParser::parse),
            onClick = entry.onClick,
            key = keyOf(identity = entry.identity, label = entry.label),
        )
    }

    is MenuEntry.Check -> {
        NativeMenuEntry.Checkbox(
            label = entry.label,
            isChecked = entry.isChecked,
            isEnabled = entry.isEnabled,
            shortcut = entry.shortcut?.let(ShortcutParser::parse),
            onCheckedChange = entry.onCheckedChange,
            key = keyOf(identity = entry.identity, label = entry.label),
        )
    }

    is MenuEntry.Radio -> {
        NativeMenuEntry.Radio(
            label = entry.label,
            isSelected = entry.isSelected,
            isEnabled = entry.isEnabled,
            shortcut = entry.shortcut?.let(ShortcutParser::parse),
            onSelect = entry.onSelect,
            key = keyOf(identity = entry.identity, label = entry.label),
        )
    }

    is MenuEntry.Sub -> {
        NativeMenuEntry.Menu(
            label = entry.label,
            isEnabled = entry.isEnabled,
            entries = nativeEntriesOf(entry.entries),
            key = keyOf(identity = entry.identity, label = entry.label),
        )
    }

    is MenuEntry.Label -> {
        NativeMenuEntry.Item(
            label = entry.text,
            isEnabled = false,
            shortcut = null,
            onClick = nothing,
        )
    }

    MenuEntry.Separator -> {
        NativeMenuEntry.Separator
    }
}
