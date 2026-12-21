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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.dial.CircularSlider
import com.davils.kiro.ui.components.dial.DialSize
import com.davils.kiro.ui.components.dial.circularSliderStyle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel

private const val BASS: Float = 60f
private const val MIDS: Float = 45f
private const val TREBLE: Float = 70f

@Composable
internal fun CircularSliderSizesDemo() {
    val bands = remember { mutableStateMapOf("Bass" to BASS, "Mids" to MIDS, "Treble" to TREBLE) }
    val sizes = mapOf("Bass" to DialSize.Sm, "Mids" to DialSize.Default, "Treble" to DialSize.Lg)
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.Bottom) {
        sizes.forEach { (band, size) ->
            Field(modifier = Modifier.width(IntrinsicSize.Max)) {
                FieldLabel(text = band)
                CircularSlider(
                    value = bands.getValue(band),
                    onValueChange = { turned -> bands[band] = turned },
                    style = circularSliderStyle(size),
                )
            }
        }
    }
}
