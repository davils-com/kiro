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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.floatingpanel.FloatingPanel
import com.davils.kiro.ui.components.floatingpanel.rememberFloatingPanelState
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text

private val properties: List<String> = listOf("Width 320", "Height 180", "Rotation 0°", "Opacity 100 %", "Radius 8")

@Composable
internal fun FloatingPanelDemo() {
    val state = rememberFloatingPanelState(
        size = DpSize(width = 280.dp, height = 220.dp),
        offset = DpOffset(x = 24.dp, y = 24.dp),
    )
    val canvas = Modifier.size(width = 640.dp, height = 380.dp)
    Box(modifier = canvas.surface(shape = RoundedCornerShape(theme.radii.lg), color = theme.colors.fill.soft)) {
        Text(
            text = "Drag the header, pull an edge or use the arrow keys",
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            color = theme.colors.content.subtle,
        )
        FloatingPanel(state = state, title = "Inspector") {
            ScrollArea {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    properties.forEach { property -> Text(property) }
                }
            }
        }
    }
}
