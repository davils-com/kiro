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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.floatingpanel.FloatingPanel
import com.davils.kiro.ui.components.floatingpanel.rememberFloatingPanelState
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text

private val layers: List<String> = listOf("Header", "Hero image", "Pricing table", "Footer")

@Composable
internal fun FloatingPanelStateDemo() {
    val state = rememberFloatingPanelState(
        size = DpSize(width = 260.dp, height = 200.dp),
        offset = DpOffset(x = 16.dp, y = 16.dp),
        minSize = DpSize(width = 220.dp, height = 140.dp),
        maxSize = DpSize(width = 420.dp, height = 280.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = state::open, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Open") }
            Button(
                onClick = { state.moveTo(DpOffset.Zero) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
            ) { Text("Move to the corner") }
            Button(
                onClick = { state.resizeTo(DpSize(width = 420.dp, height = 280.dp)) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
            ) { Text("Largest size") }
        }
        val canvas = Modifier.size(width = 640.dp, height = 340.dp)
        Box(modifier = canvas.surface(shape = RoundedCornerShape(theme.radii.lg), color = theme.colors.fill.soft)) {
            FloatingPanel(state = state, title = "Layers") {
                ScrollArea {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        layers.forEach { layer -> Text(layer) }
                    }
                }
            }
        }
    }
}
