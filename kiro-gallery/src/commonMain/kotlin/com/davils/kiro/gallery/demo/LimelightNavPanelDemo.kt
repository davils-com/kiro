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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.limelightnav.LimelightNav
import com.davils.kiro.ui.components.text.Text

private val releases: Map<String, List<String>> = mapOf(
    "Open" to listOf("Kore 3.5.0 waits for review", "Konnect 2.0.1 waits for a signature"),
    "Merged" to listOf("Kollect 3.0.0", "Katalog 2.0.0", "Kontext 2.0.0"),
    "Closed" to listOf("Kaml 1.1.9, replaced by 1.2.0"),
)

@Composable
internal fun LimelightNavPanelDemo() {
    var state by remember { mutableStateOf("Open") }
    Column(modifier = Modifier.widthIn(min = 360.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LimelightNav(
            selected = state,
            onSelectedChange = { chosen -> state = chosen },
            modifier = Modifier.fillMaxWidth(),
        ) {
            releases.forEach { (name, entries) -> item(value = name, label = "$name (${entries.size})") }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            releases.getValue(state).forEach { release -> Text(release, color = theme.colors.content.default) }
        }
    }
}
