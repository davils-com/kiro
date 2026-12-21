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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.menudock.MenuDock
import com.davils.kiro.ui.components.menudock.MenuDockSize
import com.davils.kiro.ui.components.menudock.menuDockStyle
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Code
import com.davils.kiro.ui.icons.lucide.Layers
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Play

@Composable
internal fun MenuDockSizesDemo() {
    var view by remember { mutableStateOf("code") }
    val sizes = listOf(MenuDockSize.Sm, MenuDockSize.Default, MenuDockSize.Lg)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        sizes.forEach { size ->
            MenuDock(
                selected = view,
                onSelectedChange = { chosen -> view = chosen },
                style = menuDockStyle(size = size),
            ) {
                item(value = "code", label = "Code") { Icon(icon = Lucide.Code, contentDescription = null) }
                item(value = "layers", label = "Layers") { Icon(icon = Lucide.Layers, contentDescription = null) }
                item(value = "preview", label = "Preview") { Icon(icon = Lucide.Play, contentDescription = null) }
            }
        }
    }
}
