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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.davils.kiro.ui.components.drawer.Drawer
import com.davils.kiro.ui.components.drawer.DrawerDescription
import com.davils.kiro.ui.components.drawer.DrawerFooter
import com.davils.kiro.ui.components.drawer.DrawerHeader
import com.davils.kiro.ui.components.drawer.DrawerTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.Plus

private const val STEP: Int = 10
private const val LOWEST: Int = 200
private const val HIGHEST: Int = 400
private const val USUAL: Int = 350

@Composable
internal fun DrawerGoalDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var goal by remember { mutableIntStateOf(USUAL) }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Set goal") }
    Drawer(open = isOpen, onOpenChange = { open -> isOpen = open }) {
        DrawerHeader {
            DrawerTitle(text = "Move goal")
            DrawerDescription(text = "Set your daily activity goal.")
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { goal -= STEP },
                modifier = Modifier.semantics { contentDescription = "Decrease" },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Icon,
                enabled = goal > LOWEST,
            ) { Icon(icon = Lucide.Minus, placement = IconPlacement.Inline) }
            Text("$goal calories a day")
            Button(
                onClick = { goal += STEP },
                modifier = Modifier.semantics { contentDescription = "Increase" },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Icon,
                enabled = goal < HIGHEST,
            ) { Icon(icon = Lucide.Plus, placement = IconPlacement.Inline) }
        }
        DrawerFooter {
            Button(onClick = { isOpen = false }) { Text("Submit") }
            Button(onClick = { isOpen = false }, variant = ButtonVariant.Outline) { Text("Cancel") }
        }
    }
}
