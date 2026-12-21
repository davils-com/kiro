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
import com.davils.kiro.ui.components.dock.Dock
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Calendar
import com.davils.kiro.ui.icons.lucide.Camera
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Mail
import com.davils.kiro.ui.icons.lucide.Terminal
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun DockDemo() {
    Dock {
        item(label = "Files", onClick = {}, isActive = true) { Icon(icon = Lucide.Folder, contentDescription = null) }
        item(label = "Mail", onClick = {}) { Icon(icon = Lucide.Mail, contentDescription = null) }
        item(label = "Calendar", onClick = {}) { Icon(icon = Lucide.Calendar, contentDescription = null) }
        item(label = "Camera", onClick = {}, enabled = false) { Icon(icon = Lucide.Camera, contentDescription = null) }
        item(label = "Terminal", onClick = {}, isActive = true) {
            Icon(icon = Lucide.Terminal, contentDescription = null)
        }
        separator()
        item(label = "Trash", onClick = {}) { Icon(icon = Lucide.Trash, contentDescription = null) }
    }
}
