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

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.dock.Dock
import com.davils.kiro.ui.components.dock.dockStyle
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Globe
import com.davils.kiro.ui.icons.lucide.Image
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessageSquare
import com.davils.kiro.ui.icons.lucide.Notebook
import com.davils.kiro.ui.icons.lucide.Settings

@Composable
internal fun DockMagnificationDemo() {
    val strong = dockStyle().copy(magnification = 2f, reach = 96.dp)
    Dock(modifier = Modifier.padding(horizontal = 48.dp), style = strong) {
        item(label = "Browser", onClick = {}) { Icon(icon = Lucide.Globe, contentDescription = null) }
        item(label = "Messages", onClick = {}) { Icon(icon = Lucide.MessageSquare, contentDescription = null) }
        item(label = "Photos", onClick = {}) { Icon(icon = Lucide.Image, contentDescription = null) }
        item(label = "Notes", onClick = {}) { Icon(icon = Lucide.Notebook, contentDescription = null) }
        item(label = "Settings", onClick = {}) { Icon(icon = Lucide.Settings, contentDescription = null) }
    }
}
