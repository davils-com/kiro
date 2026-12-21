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
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupText
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search

private val projects: List<String> = listOf("Kiro", "Kore", "Konnect", "Kontext", "Krypt")

@Composable
internal fun InputGroupIconsDemo() {
    var query by remember { mutableStateOf("") }
    val matches = projects.count { project -> project.contains(query, ignoreCase = true) }
    InputGroup(modifier = Modifier.width(360.dp)) {
        addon { Icon(icon = Lucide.Search, contentDescription = null) }
        input(value = query, onValueChange = { typed -> query = typed }, placeholder = "Search projects")
        addon(align = InputGroupAlign.InlineEnd) { InputGroupText { Text("$matches results") } }
    }
}
