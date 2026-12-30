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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.docking.DockArea
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.rememberDockState
import com.davils.kiro.ui.components.field.LabelledControl
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.Clock
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.ListChecks
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Terminal

private const val NOTICES: String = "Notices"
private const val CONSOLE: String = "Console"
private const val CHECKS: String = "Checks"
private const val HISTORY: String = "History"

private val icons: Map<String, IconGraphic> = mapOf(
    NOTICES to Lucide.Bell,
    CONSOLE to Lucide.Terminal,
    CHECKS to Lucide.ListChecks,
    HISTORY to Lucide.Clock,
)

private val edges: Set<DockEdge> = setOf(DockEdge.End, DockEdge.Bottom)
private val files: DockLayout = DockLayout.EMPTY.open("core-01.cfg").open("core-02.cfg")
private val tabs: DockLayout = files.open(view = "Topology", isBeside = true)
private val sides: DockLayout = tabs.settle(view = NOTICES, edge = DockEdge.End)
private val bottoms: DockLayout = sides
    .settle(view = CONSOLE, edge = DockEdge.Bottom, isOpen = true, edges = setOf(DockEdge.Bottom))
    .settle(view = CHECKS, edge = DockEdge.Bottom)
private val start: DockLayout = bottoms
    .settle(view = HISTORY, edge = DockEdge.End)
    .showIcon(view = HISTORY, isShown = false)

@Composable
internal fun DockAreaDemo() {
    var layout by remember { mutableStateOf(start) }
    val state = rememberDockState(edges = edges, onChange = { change -> layout = change(layout) })
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { layout = start }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                Text("Reset layout")
            }
            LabelledControl(label = "Tool windows may become tabs") {
                Switch(
                    checked = layout.rules.isToolTabbed,
                    onCheckedChange = { isTabbed -> layout = layout.ruled(DockRules(isToolTabbed = isTabbed)) },
                )
            }
        }
        DockArea(
            layout = layout,
            state = state,
            modifier = Modifier.size(width = 720.dp, height = 440.dp),
            empty = { Page("Every tab is closed") },
        ) { view ->
            DockItem(
                title = view,
                icon = icons[view] ?: Lucide.FileText,
                badge = "3".takeIf { view == NOTICES },
            ) { Page("Content of $view") }
        }
    }
}

@Composable
private fun Page(text: String) {
    Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) { Text(text) }
}
