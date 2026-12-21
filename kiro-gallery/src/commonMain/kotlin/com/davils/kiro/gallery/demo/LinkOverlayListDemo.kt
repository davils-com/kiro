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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.linkoverlay.LinkBox
import com.davils.kiro.ui.components.linkoverlay.LinkOverlay
import com.davils.kiro.ui.components.text.Text

private val guides: List<Pair<String, String>> = listOf(
    "Install Kiro" to "Add the artifacts and wrap your content in a theme.",
    "Change the theme" to "Replace colors, radii and motion without touching a component.",
    "Write a component" to "Derive a default style from the tokens and register it.",
)

@Composable
internal fun LinkOverlayListDemo() {
    var chosen by remember { mutableStateOf("none") }
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        guides.forEach { (title, summary) ->
            LinkBox {
                LinkOverlay(text = title, onClick = { chosen = title })
                Text(summary)
            }
        }
        Text("Chosen guide: $chosen")
    }
}
