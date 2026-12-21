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
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.listbox.Listbox
import com.davils.kiro.ui.icons.lucide.CalendarDays
import com.davils.kiro.ui.icons.lucide.ChartBar
import com.davils.kiro.ui.icons.lucide.ChartLine
import com.davils.kiro.ui.icons.lucide.Kanban
import com.davils.kiro.ui.icons.lucide.LayoutList
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun ListboxGroupsDemo() {
    var view by remember { mutableStateOf(setOf("board")) }
    Field {
        FieldLabel(text = "Default view")
        Listbox(selected = view, onSelectedChange = { chosen -> view = chosen }, modifier = Modifier.width(320.dp)) {
            group(label = "Work") {
                option(
                    value = "list",
                    label = "List",
                    description = "Every task in one column",
                    icon = Lucide.LayoutList,
                    shortcut = "L",
                )
                option(
                    value = "board",
                    label = "Board",
                    description = "Tasks by their status",
                    icon = Lucide.Kanban,
                    shortcut = "B",
                )
                option(
                    value = "calendar",
                    label = "Calendar",
                    description = "Tasks by their due date",
                    icon = Lucide.CalendarDays,
                    shortcut = "C",
                )
            }
            group(label = "Reports") {
                option(value = "burndown", label = "Burndown", icon = Lucide.ChartLine)
                option(value = "workload", label = "Workload", enabled = false, icon = Lucide.ChartBar)
            }
        }
    }
}
