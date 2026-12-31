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
import com.davils.kiro.ui.components.sidebar.SidebarHeaderRow
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.components.sidebar.rememberSidebarState
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchField
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHit
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHits
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchOptions
import com.davils.kiro.ui.components.sidebar.search.rememberSidebarSearchState
import com.davils.kiro.ui.components.text.Text

private const val DESIGN: String = "Design"

private val pages: List<SidebarSearchHit<String>> = listOf(
    "Introduction" to "Start",
    "Installation" to "Start",
    "Theming" to DESIGN,
    "Dark mode" to DESIGN,
    "Typography" to DESIGN,
    "Changelog" to "About",
).map { (name, group) -> SidebarSearchHit(value = name, label = name, path = listOf("Guide", group)) }

@Composable
internal fun SidebarSearchDemo() {
    var query by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(pages.first().value) }
    val search = rememberSidebarSearchState<String>()
    val options = SidebarSearchOptions<String>(placeholder = "Search pages")
    Box(modifier = Modifier.size(width = 640.dp, height = 640.dp)) {
        SidebarProvider(state = rememberSidebarState()) {
            Sidebar(collapsible = SidebarCollapsible.Icon) {
                SidebarHeader {
                    SidebarHeaderRow(leading = { SidebarTrigger() }) {
                        SidebarSearchField(
                            query = query,
                            onQueryChange = { typed -> query = typed },
                            state = search,
                            options = options,
                        )
                    }
                }
                SidebarContent {
                    SidebarGroup {
                        SidebarSearchHits(
                            hits = pages,
                            query = query,
                            state = search,
                            onSelect = { name -> page = name },
                            options = options,
                        )
                    }
                }
            }
            SidebarInset { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(page) } }
        }
    }
}
