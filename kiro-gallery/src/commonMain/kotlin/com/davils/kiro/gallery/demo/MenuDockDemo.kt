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
import com.davils.kiro.ui.components.menudock.MenuDock
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ChartLine
import com.davils.kiro.ui.icons.lucide.LayoutGrid
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Settings
import com.davils.kiro.ui.icons.lucide.Users

@Composable
internal fun MenuDockDemo() {
    var section by remember { mutableStateOf("overview") }
    MenuDock(selected = section, onSelectedChange = { chosen -> section = chosen }) {
        item(value = "overview", label = "Overview") { Icon(icon = Lucide.LayoutGrid, contentDescription = null) }
        item(value = "analytics", label = "Analytics") { Icon(icon = Lucide.ChartLine, contentDescription = null) }
        item(value = "team", label = "Team") { Icon(icon = Lucide.Users, contentDescription = null) }
        item(value = "settings", label = "Settings") { Icon(icon = Lucide.Settings, contentDescription = null) }
    }
}
