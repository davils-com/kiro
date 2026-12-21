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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.dial.AngleSlider
import com.davils.kiro.ui.components.dial.DialSize
import com.davils.kiro.ui.components.dial.angleSliderStyle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel

private const val START: Float = 90f
private const val STEP: Float = 15f
private const val TICKS: Int = 24

@Composable
internal fun AngleSliderTicksDemo() {
    var pan by remember { mutableFloatStateOf(START) }
    Field {
        FieldLabel(text = "Camera pan")
        AngleSlider(
            value = pan,
            onValueChange = { turned -> pan = turned },
            step = STEP,
            style = angleSliderStyle(DialSize.Lg).copy(tickCount = TICKS),
        )
        FieldDescription(text = "Snaps to steps of 15°.")
    }
}
