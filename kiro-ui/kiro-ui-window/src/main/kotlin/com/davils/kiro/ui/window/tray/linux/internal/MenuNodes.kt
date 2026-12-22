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

package com.davils.kiro.ui.window.tray.linux.internal

import androidx.compose.ui.input.key.KeyShortcut
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kore.core.annotation.DavilsInternal

private const val LABEL: String = "label"

internal object MenuNodes {
    val Submenu: Map<String, BusValue> = mapOf("children-display" to BusValue.text("submenu"))

    fun of(entry: NativeMenuEntry, ids: Iterator<Int>): MenuNode {
        val id = ids.next()
        val children = (entry as? NativeMenuEntry.Menu)?.entries.orEmpty().map { child -> of(child, ids) }
        return MenuNode(id = id, properties = propertiesOf(entry), children = children, action = actionOf(entry))
    }

    private fun propertiesOf(entry: NativeMenuEntry): Map<String, BusValue> = when (entry) {
        is NativeMenuEntry.Item -> labelled(entry.label, entry.isEnabled) + shortcutOf(entry.shortcut)
        is NativeMenuEntry.Checkbox -> checkable(entry)
        is NativeMenuEntry.Radio -> selectable(entry)
        is NativeMenuEntry.Menu -> labelled(entry.label, entry.isEnabled) + Submenu
        NativeMenuEntry.Separator -> mapOf("type" to BusValue.text("separator"))
    }

    private fun checkable(entry: NativeMenuEntry.Checkbox): Map<String, BusValue> {
        val described = labelled(entry.label, entry.isEnabled) + shortcutOf(entry.shortcut)
        return described + toggled(kind = "checkmark", isOn = entry.isChecked)
    }

    private fun selectable(entry: NativeMenuEntry.Radio): Map<String, BusValue> {
        val described = labelled(entry.label, entry.isEnabled) + shortcutOf(entry.shortcut)
        return described + toggled(kind = "radio", isOn = entry.isSelected)
    }

    private fun actionOf(entry: NativeMenuEntry): (() -> Unit)? = when (entry) {
        is NativeMenuEntry.Item -> entry.onClick.takeIf { entry.isEnabled }
        is NativeMenuEntry.Checkbox -> switchOf(entry).takeIf { entry.isEnabled }
        is NativeMenuEntry.Radio -> entry.onSelect.takeIf { entry.isEnabled }
        is NativeMenuEntry.Menu -> null
        NativeMenuEntry.Separator -> null
    }

    private fun switchOf(entry: NativeMenuEntry.Checkbox): () -> Unit = { entry.onCheckedChange(!entry.isChecked) }

    private fun labelled(label: String, isEnabled: Boolean): Map<String, BusValue> {
        val text = mapOf(LABEL to BusValue.text(label.replace(oldValue = "_", newValue = "__")))
        val disabled = mapOf("enabled" to BusValue.truth(false))
        return text + disabled.takeUnless { isEnabled }.orEmpty()
    }

    private fun shortcutOf(shortcut: KeyShortcut?): Map<String, BusValue> {
        val keys = shortcut?.let(ShortcutKeys::of) ?: return emptyMap()
        return mapOf("shortcut" to BusValue.shortcut(keys))
    }

    private fun toggled(kind: String, isOn: Boolean): Map<String, BusValue> = mapOf(
        "toggle-type" to BusValue.text(kind),
        "toggle-state" to BusValue.number(1.takeIf { isOn } ?: 0),
    )
}
