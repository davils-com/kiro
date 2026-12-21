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
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.field.NamedControl
import com.davils.kiro.ui.components.slider.Slider
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SliderVerticalDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        Band(name = "Bass", initial = 70f)
        Band(name = "Mid", initial = 45f)
        Band(name = "Treble", initial = 60f)
    }
}

@Composable
private fun Band(name: String, initial: Float) {
    var level by remember { mutableFloatStateOf(initial) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        NamedControl(name = name) {
            Slider(
                value = level,
                onValueChange = { moved -> level = moved },
                modifier = Modifier.height(160.dp),
                orientation = Orientation.Vertical,
            )
        }
        Text(name)
    }
}
