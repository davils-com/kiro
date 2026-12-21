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

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.dial.CircularSlider
import com.davils.kiro.ui.components.dial.CircularSliderScale
import com.davils.kiro.ui.components.dial.DialSize
import com.davils.kiro.ui.components.dial.circularSliderStyle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalTextStyle

private const val ROOM: Float = 19.5f
private const val START: Float = 21.5f
private const val COLDEST: Float = 16f
private const val WARMEST: Float = 28f
private const val STEP: Float = 0.5f

@Composable
internal fun CircularSliderThermostatDemo() {
    var target by remember { mutableFloatStateOf(START) }
    Field {
        FieldLabel(text = "Living room")
        CircularSlider(
            value = target,
            onValueChange = { turned -> target = turned },
            scale = CircularSliderScale(range = COLDEST..WARMEST, step = STEP),
            style = circularSliderStyle(DialSize.Lg),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$target °C")
                Text(
                    text = "Heating".takeIf { target > ROOM } ?: "Idle",
                    style = LocalTextStyle.current.copy(fontSize = 12.sp),
                    color = theme.colors.content.subtle,
                )
            }
        }
        FieldDescription(text = "The room is at $ROOM °C.")
    }
}
