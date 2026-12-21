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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.components.sheet.SheetDescription
import com.davils.kiro.ui.components.sheet.SheetHeader
import com.davils.kiro.ui.components.sheet.SheetTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Menu

private val pages: List<String> = listOf("Dashboard", "Projects", "Team", "Settings")

@Composable
internal fun SheetNavigationDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(pages.first()) }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = { isOpen = true },
            modifier = Modifier.semantics { contentDescription = "Open menu" },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Icon,
        ) { Icon(icon = Lucide.Menu, placement = IconPlacement.Inline) }
        Text(page)
    }
    Sheet(open = isOpen, onOpenChange = { open -> isOpen = open }, side = Side.Start) {
        SheetHeader {
            SheetTitle(text = "Menu")
            SheetDescription(text = "Go to another page.")
        }
        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            pages.forEach { name ->
                Button(
                    onClick = {
                        page = name
                        isOpen = false
                    },
                    variant = ButtonVariant.Ghost,
                ) { Text(name) }
            }
        }
    }
}
