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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.collapsible.Collapsible
import com.davils.kiro.ui.components.collapsible.CollapsibleContent
import com.davils.kiro.ui.components.collapsible.CollapsibleTrigger
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.File
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun CollapsibleTreeDemo() {
    Column(modifier = Modifier.width(280.dp)) {
        Directory(name = "src") {
            Directory(name = "components") {
                Entry(icon = Lucide.File, name = "Button.kt")
                Entry(icon = Lucide.File, name = "Card.kt")
            }
            Entry(icon = Lucide.File, name = "Main.kt")
        }
        Entry(icon = Lucide.File, name = "build.gradle.kts")
    }
}

@Composable
private fun Directory(name: String, content: @Composable () -> Unit) {
    var isOpen by remember { mutableStateOf(true) }
    Collapsible(expanded = isOpen, onExpandedChange = { open -> isOpen = open }) {
        CollapsibleTrigger(modifier = Modifier.fillMaxWidth(), indicator = {}) {
            Entry(icon = Lucide.FolderOpen.takeIf { isOpen } ?: Lucide.Folder, name = name)
        }
        CollapsibleContent(modifier = Modifier.padding(start = 24.dp)) { content() }
    }
}

@Composable
private fun Entry(icon: IconGraphic, name: String) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon = icon, contentDescription = null)
        Text(name)
    }
}
