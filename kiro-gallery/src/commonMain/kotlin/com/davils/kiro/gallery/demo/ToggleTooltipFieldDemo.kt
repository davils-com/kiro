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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toggletooltip.ToggleTooltip

@Composable
internal fun ToggleTooltipFieldDemo() {
    var prefix by remember { mutableStateOf("10.20.0.0/16") }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        Field(modifier = Modifier.width(240.dp)) {
            FieldLabel(text = "Network prefix")
            Input(value = prefix, onValueChange = { typed -> prefix = typed })
        }
        ToggleTooltip(placement = Placement(side = Side.End), label = "About the network prefix") {
            Text("An address and the length of its network part, written as 10.20.0.0/16.")
            Text("Hosts inside the prefix reach each other without a router.")
        }
    }
}
