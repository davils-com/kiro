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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.command.Command
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Calculator
import com.davils.kiro.ui.icons.lucide.Calendar
import com.davils.kiro.ui.icons.lucide.CreditCard
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import com.davils.kiro.ui.icons.lucide.Settings
import com.davils.kiro.ui.icons.lucide.User

@Composable
internal fun CommandGroupsDemo() {
    var last by remember { mutableStateOf("none") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Command(
            modifier = Modifier.width(400.dp),
            placeholder = "Type a command or search...",
            emptyText = "No results found.",
        ) {
            group(heading = "Suggestions") {
                item(label = "Calendar", onSelect = { last = "Calendar" }, icon = Lucide.Calendar)
                item(label = "Search", onSelect = { last = "Search" }, icon = Lucide.Search)
                item(label = "Calculator", onSelect = {}, enabled = false, icon = Lucide.Calculator)
            }
            separator()
            group(heading = "Account") {
                item(label = "Profile", onSelect = { last = "Profile" }, icon = Lucide.User, shortcut = "Ctrl+P")
                item(label = "Billing", onSelect = { last = "Billing" }, icon = Lucide.CreditCard, shortcut = "Ctrl+B")
                item(label = "Settings", onSelect = { last = "Settings" }, icon = Lucide.Settings, shortcut = "Ctrl+,")
            }
        }
        Text("Last command: $last")
    }
}
