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
import com.davils.kiro.ui.components.menubar.Menubar
import com.davils.kiro.ui.icons.lucide.ClipboardPaste
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Scissors

@Composable
internal fun MenubarShortcutsDemo() {
    Menubar {
        menu(label = "File") {
            item(label = "New tab", onClick = {}, shortcut = "Ctrl+T")
            item(label = "New window", onClick = {}, shortcut = "Ctrl+N")
            item(label = "New private window", onClick = {}, enabled = false)
            separator()
            item(label = "Print", onClick = {}, shortcut = "Ctrl+P")
        }
        menu(label = "Edit") {
            item(label = "Undo", onClick = {}, shortcut = "Ctrl+Z")
            item(label = "Redo", onClick = {}, shortcut = "Ctrl+Shift+Z")
            separator()
            item(label = "Cut", onClick = {}, icon = Lucide.Scissors, shortcut = "Ctrl+X")
            item(label = "Copy", onClick = {}, icon = Lucide.Copy, shortcut = "Ctrl+C")
            item(label = "Paste", onClick = {}, icon = Lucide.ClipboardPaste, shortcut = "Ctrl+V")
        }
    }
}
