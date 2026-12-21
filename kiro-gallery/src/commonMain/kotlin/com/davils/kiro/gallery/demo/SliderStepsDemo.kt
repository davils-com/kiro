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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.slider.Slider
import kotlin.math.roundToInt

@Composable
internal fun SliderStepsDemo() {
    var fontSize by remember { mutableFloatStateOf(16f) }
    Field(modifier = Modifier.width(320.dp)) {
        FieldLabel(text = "Font size")
        Slider(
            value = fontSize,
            onValueChange = { moved -> fontSize = moved },
            valueRange = 8f..32f,
            step = 4f,
        )
        FieldDescription(text = "${fontSize.roundToInt()} px, in steps of 4 px")
    }
}
