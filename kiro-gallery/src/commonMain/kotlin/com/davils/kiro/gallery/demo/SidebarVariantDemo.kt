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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarGroupLabel
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.components.sidebar.SidebarVariant
import com.davils.kiro.ui.components.sidebar.rememberSidebarState
import com.davils.kiro.ui.components.sidebar.tree.SidebarTree
import com.davils.kiro.ui.components.sidebar.tree.rememberSidebarTreeState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.togglegroup.ToggleGroup
import com.davils.kiro.ui.icons.lucide.ChartLine
import com.davils.kiro.ui.icons.lucide.LayoutDashboard
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Users

private const val HOME: String = "Dashboard"

@Composable
internal fun SidebarVariantDemo() {
    var variant by remember { mutableStateOf(SidebarVariant.Sidebar) }
    val tree = rememberSidebarTreeState(selected = HOME)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToggleGroup(
            selected = setOf(variant),
            onSelectedChange = { chosen -> variant = chosen.firstOrNull() ?: variant },
        ) {
            SidebarVariant.entries.forEach { look -> item(value = look) { Text(look.name) } }
        }
        Box(modifier = Modifier.size(width = 640.dp, height = 360.dp)) {
            SidebarProvider(state = rememberSidebarState(), variant = variant) {
                Sidebar {
                    SidebarContent {
                        SidebarGroup {
                            SidebarGroupLabel(text = "Platform")
                            SidebarTree(state = tree) {
                                item(value = HOME, label = HOME, icon = Lucide.LayoutDashboard)
                                item(value = "Analytics", label = "Analytics", icon = Lucide.ChartLine)
                                item(value = "Team", label = "Team", icon = Lucide.Users)
                            }
                        }
                    }
                }
                SidebarInset {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        SidebarTrigger()
                        Text(tree.selected ?: HOME)
                    }
                }
            }
        }
    }
}
