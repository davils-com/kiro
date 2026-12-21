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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.floatingpanel.FloatingPanel
import com.davils.kiro.ui.components.floatingpanel.rememberFloatingPanelState
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

@Composable
internal fun FloatingPanelControlsDemo() {
    val state = rememberFloatingPanelState(
        size = DpSize(width = 300.dp, height = 200.dp),
        offset = DpOffset(x = 300.dp, y = 40.dp),
    )
    val canvas = Modifier.size(width = 640.dp, height = 340.dp)
    Box(modifier = canvas.surface(shape = RoundedCornerShape(theme.radii.lg), color = theme.colors.fill.soft)) {
        Button(
            onClick = state::open,
            modifier = Modifier.padding(16.dp),
            enabled = !state.isOpen,
            variant = ButtonVariant.Outline,
        ) { Text("Show the notes") }
        FloatingPanel(
            state = state,
            title = "Notes",
            controls = {
                Button(
                    onClick = state::close,
                    modifier = Modifier.semantics { contentDescription = "Hide the notes" },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconSm,
                ) { Icon(icon = Lucide.X, placement = IconPlacement.Inline) }
            },
        ) {
            ScrollArea {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ask Maria about the uplink to rack 14.")
                    Text("Order two spare transceivers before Friday.")
                }
            }
        }
    }
}
