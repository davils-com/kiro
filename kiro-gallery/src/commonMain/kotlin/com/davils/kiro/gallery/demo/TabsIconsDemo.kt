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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.Lock
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User

@Composable
internal fun TabsIconsDemo() {
    var tab by remember { mutableStateOf("profile") }
    Tabs(selected = tab, onSelectedChange = { chosen -> tab = chosen }, modifier = Modifier.width(400.dp)) {
        tab(value = "profile", content = { Text("Your name and your picture.") }) {
            Icon(icon = Lucide.User, placement = IconPlacement.Leading)
            Text("Profile")
        }
        tab(value = "notifications", content = { Text("Choose what we tell you about.") }) {
            Icon(icon = Lucide.Bell, placement = IconPlacement.Leading)
            Text("Notifications")
        }
        tab(value = "security", enabled = false) {
            Icon(icon = Lucide.Lock, placement = IconPlacement.Leading)
            Text("Security")
        }
    }
}
