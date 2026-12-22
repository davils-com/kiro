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
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.PanelBottom
import com.davils.kiro.ui.icons.lucide.PanelRight
import com.davils.kiro.ui.icons.lucide.PanelTop

private val positions: Map<String, IconGraphic> = mapOf(
    "Top" to Lucide.PanelTop,
    "Bottom" to Lucide.PanelBottom,
    "Right" to Lucide.PanelRight,
)

@Composable
internal fun DropdownMenuRadioDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var position by remember { mutableStateOf("Bottom") }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { open -> isOpen = open },
        trigger = { Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Panel: $position") } },
    ) {
        label(text = "Panel position")
        positions.forEach { [place, icon] ->
            radio(
                label = place,
                value = place,
                selected = position,
                onSelect = { chosen -> position = chosen },
                icon = icon,
                shortcut = "Ctrl+${place.first()}",
            )
        }
    }
}
