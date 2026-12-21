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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.dial.AngleSlider
import com.davils.kiro.ui.components.dial.angleSliderStyle
import com.davils.kiro.ui.components.field.NamedControl
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ArrowUp
import com.davils.kiro.ui.icons.lucide.Lucide

private const val START: Float = 135f
private const val SECTOR: Float = 45f
private const val COMPASS_POINTS: Int = 8

private val directions: List<String> =
    listOf("North", "North-east", "East", "South-east", "South", "South-west", "West", "North-west")

@Composable
internal fun AngleSliderHeadingDemo() {
    var heading by remember { mutableFloatStateOf(START) }
    val sector = (heading / SECTOR + 0.5f).toInt()
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        NamedControl(name = "Wind direction") {
            AngleSlider(
                value = heading,
                onValueChange = { turned -> heading = turned },
                style = angleSliderStyle().copy(tickCount = COMPASS_POINTS),
            ) {
                Icon(icon = Lucide.ArrowUp, contentDescription = null, modifier = Modifier.rotate(heading))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Wind from the ${directions[sector % COMPASS_POINTS].lowercase()}")
            Text("${heading.toInt()}° at 18 km/h", color = theme.colors.content.subtle)
        }
    }
}
