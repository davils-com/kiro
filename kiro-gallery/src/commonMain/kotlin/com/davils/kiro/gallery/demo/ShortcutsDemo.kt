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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.ShortcutContext
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutContext
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutScope
import com.davils.kiro.application.addon.shortcut.dispatch.shortcutTextOf
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

private val Notes: ShortcutContext = shortcutContext(id = "notes", title = "Notes")

private val Save: ShortcutAction = shortcutAction(id = "notes.save", title = "Save the note", context = Notes) {
    binding(shortcut("S", KeyModifier.Primary))
}

private val Pin: ShortcutAction = shortcutAction(id = "notes.pin", title = "Pin the note", context = Notes) {
    binding(shortcut("P"))
}

@Composable
internal fun ShortcutsDemo() {
    var note by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("Focus the note or the button and press a key.") }
    ShortcutScope(Notes) {
        ShortcutHandler(Save) { last = "Saved" }
        ShortcutHandler(Pin) { last = "Pinned" }
        Column(modifier = Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Input(value = note, onValueChange = { typed -> note = typed }, placeholder = "Typing a P pins nothing")
            Button(onClick = { last = "Pinned" }) { Text("Pin") }
            listOf(Save, Pin).forEach { action -> Keys(action) }
            Text(last)
        }
    }
}

@Composable
private fun Keys(action: ShortcutAction) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        shortcutTextOf(action)?.let { text -> Kbd { Text(text) } }
        Text(action.title.text())
    }
}
