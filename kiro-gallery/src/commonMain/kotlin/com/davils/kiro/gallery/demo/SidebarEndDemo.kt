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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.sidebar.Sidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarContent
import com.davils.kiro.ui.components.sidebar.SidebarGroup
import com.davils.kiro.ui.components.sidebar.SidebarGroupLabel
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.components.sidebar.rememberSidebarState
import com.davils.kiro.ui.components.sidebar.tree.SidebarTree
import com.davils.kiro.ui.components.sidebar.tree.rememberSidebarTreeState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.BookOpen
import com.davils.kiro.ui.icons.lucide.Code
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Rocket

private const val START: String = "Introduction"

@Composable
internal fun SidebarEndDemo() {
    val tree = rememberSidebarTreeState(selected = START)
    Box(modifier = Modifier.size(width = 640.dp, height = 360.dp)) {
        SidebarProvider(state = rememberSidebarState()) {
            SidebarInset {
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tree.selected ?: START, modifier = Modifier.weight(1f))
                    SidebarTrigger()
                }
            }
            Sidebar(side = Side.End, collapsible = SidebarCollapsible.Icon) {
                SidebarContent {
                    SidebarGroup {
                        SidebarGroupLabel(text = "On this page")
                        SidebarTree(state = tree) {
                            item(value = START, label = START, icon = Lucide.BookOpen)
                            item(value = "Installation", label = "Installation", icon = Lucide.Rocket)
                            item(value = "Examples", label = "Examples", icon = Lucide.Code)
                        }
                    }
                }
            }
        }
    }
}
