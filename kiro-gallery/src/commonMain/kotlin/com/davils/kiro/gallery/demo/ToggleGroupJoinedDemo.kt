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
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toggle.ToggleVariant
import com.davils.kiro.ui.components.togglegroup.ToggleGroup
import com.davils.kiro.ui.components.togglegroup.toggleGroupStyle
import com.davils.kiro.ui.icons.lucide.LayoutGrid
import com.davils.kiro.ui.icons.lucide.List
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun ToggleGroupJoinedDemo() {
    var view by remember { mutableStateOf(setOf("list")) }
    ToggleGroup(
        selected = view,
        onSelectedChange = { chosen -> view = chosen },
        style = toggleGroupStyle(variant = ToggleVariant.Outline).copy(spacing = 0.dp),
    ) {
        item(value = "list") {
            Icon(icon = Lucide.List, placement = IconPlacement.Leading)
            Text("List")
        }
        item(value = "grid") {
            Icon(icon = Lucide.LayoutGrid, placement = IconPlacement.Leading)
            Text("Grid")
        }
    }
}
