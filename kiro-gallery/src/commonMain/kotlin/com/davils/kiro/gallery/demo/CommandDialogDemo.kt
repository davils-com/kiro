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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.command.CommandDialog
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.FilePlus
import com.davils.kiro.ui.icons.lucide.FolderPlus
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import com.davils.kiro.ui.icons.lucide.Settings
import com.davils.kiro.ui.icons.lucide.Users

@Composable
internal fun CommandDialogDemo() {
    var isOpen by remember { mutableStateOf(false) }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) {
        Icon(icon = Lucide.Search, placement = IconPlacement.Leading)
        Text("Search commands")
    }
    CommandDialog(open = isOpen, onOpenChange = { open -> isOpen = open }, placeholder = "What do you need?") {
        group(heading = "Create") {
            item(label = "New file", onSelect = {}, icon = Lucide.FilePlus, shortcut = "Ctrl+N")
            item(label = "New folder", onSelect = {}, icon = Lucide.FolderPlus, shortcut = "Ctrl+Shift+N")
        }
        separator()
        group(heading = "Go to") {
            item(label = "Team", onSelect = {}, icon = Lucide.Users, keywords = listOf("members", "people"))
            item(label = "Settings", onSelect = {}, icon = Lucide.Settings, keywords = listOf("preferences"))
        }
    }
}
