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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.ClipboardPaste
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Scissors
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun ContextMenuIconsDemo() {
    ContextMenu(
        menu = {
            item(label = "Cut", onClick = {}, icon = Lucide.Scissors, shortcut = "Ctrl+X")
            item(label = "Copy", onClick = {}, icon = Lucide.Copy, shortcut = "Ctrl+C")
            item(label = "Paste", onClick = {}, enabled = false, icon = Lucide.ClipboardPaste, shortcut = "Ctrl+V")
            separator()
            item(
                label = "Delete",
                onClick = {},
                icon = Lucide.Trash,
                shortcut = "Del",
                variant = MenuItemVariant.Destructive,
            )
        },
    ) {
        Box(
            modifier = Modifier.size(width = 300.dp, height = 150.dp),
            contentAlignment = Alignment.Center,
        ) { Text("Right click here") }
    }
}
