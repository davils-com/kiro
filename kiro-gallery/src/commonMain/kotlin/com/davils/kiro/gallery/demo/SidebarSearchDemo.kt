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
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarHeader
import com.davils.kiro.ui.components.sidebar.SidebarInput
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarMenu
import com.davils.kiro.ui.components.sidebar.SidebarMenuButton
import com.davils.kiro.ui.components.sidebar.SidebarMenuItem
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.rememberSidebarState
import com.davils.kiro.ui.components.text.Text

private val pages: List<String> = listOf(
    "Introduction",
    "Installation",
    "Theming",
    "Dark mode",
    "Typography",
    "Changelog",
)

@Composable
internal fun SidebarSearchDemo() {
    var query by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(pages.first()) }
    val matches = pages.filter { name -> name.contains(other = query, ignoreCase = true) }
    Box(modifier = Modifier.size(width = 640.dp, height = 520.dp)) {
        SidebarProvider(state = rememberSidebarState()) {
            Sidebar(collapsible = SidebarCollapsible.None) {
                SidebarHeader {
                    SidebarInput(
                        value = query,
                        onValueChange = { typed -> query = typed },
                        placeholder = "Search pages",
                    )
                }
                SidebarContent {
                    SidebarGroup {
                        SidebarMenu {
                            matches.forEach { name ->
                                SidebarMenuItem {
                                    SidebarMenuButton(onClick = { page = name }, isActive = name == page) { Text(name) }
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
