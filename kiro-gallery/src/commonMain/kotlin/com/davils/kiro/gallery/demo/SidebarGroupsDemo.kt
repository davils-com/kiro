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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarGroupAction
import com.davils.kiro.ui.components.sidebar.SidebarGroupContent
import com.davils.kiro.ui.components.sidebar.SidebarGroupLabel
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarMenu
import com.davils.kiro.ui.components.sidebar.SidebarMenuBadge
import com.davils.kiro.ui.components.sidebar.SidebarMenuButton
import com.davils.kiro.ui.components.sidebar.SidebarMenuItem
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.rememberSidebarState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Globe
import com.davils.kiro.ui.icons.lucide.Inbox
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Palette
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.Rocket
import com.davils.kiro.ui.icons.lucide.Send

private val projects: List<Pair<String, IconGraphic>> = listOf(
    "Design system" to Lucide.Palette,
    "Website" to Lucide.Globe,
    "Mobile app" to Lucide.Rocket,
)

@Composable
internal fun SidebarGroupsDemo() {
    var page by remember { mutableStateOf("Inbox") }
    val open = { name: String -> page = name }
    Box(modifier = Modifier.size(width = 640.dp, height = 520.dp)) {
        SidebarProvider(state = rememberSidebarState()) {
            Sidebar(collapsible = SidebarCollapsible.None) {
                SidebarContent {
                    SidebarGroup {
                        SidebarGroupLabel(text = "Mail")
                        SidebarGroupContent {
                            SidebarMenu {
                                SidebarMenuItem {
                                    PageButton(name = "Inbox", icon = Lucide.Inbox, page = page, onOpen = open)
                                    SidebarMenuBadge(text = "12")
                                }
                                SidebarMenuItem {
                                    PageButton(name = "Sent", icon = Lucide.Send, page = page, onOpen = open)
                                }
                            }
                        }
                    }
                    SidebarGroup(
                        action = {
                            SidebarGroupAction(onClick = {}, icon = Lucide.Plus, contentDescription = "Add project")
                        },
                    ) {
                        SidebarGroupLabel(text = "Projects")
                        SidebarGroupContent {
                            SidebarMenu {
                                projects.forEach { [name, icon] ->
                                    SidebarMenuItem { PageButton(name = name, icon = icon, page = page, onOpen = open) }
                                }
                            }
                        }
                    }
                }
            }
            SidebarInset { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(page) } }
        }
    }
}

@Composable
private fun PageButton(name: String, icon: IconGraphic, page: String, onOpen: (String) -> Unit) {
    SidebarMenuButton(onClick = { onOpen(name) }, isActive = name == page) {
        Icon(icon = icon, placement = IconPlacement.Inline)
        Text(name)
    }
}
