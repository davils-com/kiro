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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toggletooltip.ToggleTooltip
import com.davils.kiro.ui.components.toggletooltip.rememberToggleTooltipState

@Composable
internal fun ToggleTooltipLinkDemo() {
    val note = rememberToggleTooltipState()
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("12 of 20 seats used")
        ToggleTooltip(
            state = note,
            placement = Placement(side = Side.Bottom, align = Align.Start),
            label = "About seats",
        ) {
            Text("A seat is one person who can edit. People who only read do not need one.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = note::close, size = ButtonSize.Sm) { Text("Got it") }
                Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Compare plans") }
            }
        }
    }
}
