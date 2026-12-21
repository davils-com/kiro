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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.data.keyboardtable.KeyboardTable
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Command
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun KeyboardTableCardDemo() {
    Card(modifier = Modifier.width(440.dp)) {
        CardHeader {
            CardTitle(text = "Editor")
            CardDescription(text = "Shortcuts of the text editor on macOS.")
        }
        CardContent {
            KeyboardTable(
                key = { name ->
                    Kbd {
                        if (name == "Cmd") Icon(icon = Lucide.Command, contentDescription = "Command")
                        if (name != "Cmd") Text(name)
                    }
                },
            ) {
                shortcut(keys = listOf("Cmd", "D"), description = "Select the next occurrence")
                shortcut(keys = listOf("Cmd", "/"), description = "Comment the line out")
                shortcut(keys = listOf("Cmd", "Shift", "L")) {
                    Text("Select every occurrence")
                    Badge(variant = BadgeVariant.Secondary) { Text("New") }
                }
            }
        }
    }
}
