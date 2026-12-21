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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.dock.Dock
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Library
import com.davils.kiro.ui.icons.lucide.ListMusic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Mic
import com.davils.kiro.ui.icons.lucide.Radio

private val players: Map<String, IconGraphic> = mapOf(
    "Library" to Lucide.Library,
    "Playlists" to Lucide.ListMusic,
    "Radio" to Lucide.Radio,
    "Recorder" to Lucide.Mic,
)

@Composable
internal fun DockLauncherDemo() {
    var running by remember { mutableStateOf(setOf("Library")) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Running: ${running.sorted().joinToString()}", color = theme.colors.content.subtle)
        Dock {
            players.forEach { (name, icon) ->
                item(label = name, onClick = { running = running + name }, isActive = name in running) {
                    Icon(icon = icon, contentDescription = null)
                }
            }
        }
    }
}
