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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.text.Text

private val people: List<String> = listOf("Pedro Duarte", "Colm Tuite")

@Composable
internal fun ContextMenuCheckableDemo() {
    var isBookmarksBarShown by remember { mutableStateOf(true) }
    var isFullUrlShown by remember { mutableStateOf(false) }
    var person by remember { mutableStateOf(people.first()) }
    ContextMenu(
        menu = {
            item(label = "Reload", onClick = {}, shortcut = "Ctrl+R", isInset = true)
            separator()
            checkbox(
                label = "Show bookmarks bar",
                checked = isBookmarksBarShown,
                onCheckedChange = { checked -> isBookmarksBarShown = checked },
            )
            checkbox(
                label = "Show full URLs",
                checked = isFullUrlShown,
                onCheckedChange = { checked -> isFullUrlShown = checked },
            )
            separator()
            label(text = "People", isInset = true)
            people.forEach { name ->
                radio(label = name, value = name, selected = person, onSelect = { chosen -> person = chosen })
            }
        },
    ) {
        Box(
            modifier = Modifier.size(width = 300.dp, height = 150.dp),
            contentAlignment = Alignment.Center,
        ) { Text("Right click here") }
    }
}
