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

package com.davils.kiro.ui.components.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.colorpicker.ColorPickerStyles
import com.davils.kiro.ui.components.dial.AngleSliderStyles
import com.davils.kiro.ui.components.dial.CircularSliderScale
import com.davils.kiro.ui.components.dial.CircularSliderStyles
import com.davils.kiro.ui.components.dial.DialSize
import com.davils.kiro.ui.components.relativetime.RelativeTimeStyles
import com.davils.kiro.ui.components.relativetime.RelativeTimeZone
import com.davils.kiro.ui.components.timer.TimerSize
import com.davils.kiro.ui.components.timer.TimerStyles
import com.davils.kiro.ui.core.Theme
import kotlinx.datetime.UtcOffset

internal fun dialSamples(): List<ValueSample> {
    val theme = Theme.light()
    val angle = AngleSliderStyles.Default.resolve(theme, DialSize.Default)
    val circular = CircularSliderStyles.Default.resolve(theme, DialSize.Default)
    val scale = CircularSliderScale()
    val picker = ColorPickerStyles.Default.resolve(theme)
    val timer = TimerStyles.Default.resolve(theme, TimerSize.Default)
    val relative = RelativeTimeStyles.Default.resolve(theme)
    val zone = RelativeTimeZone(label = "London", offset = UtcOffset.ZERO)
    return listOf(
        ValueSample(
            name = "AngleSliderStyle",
            value = angle,
            copy = angle.copy(),
            changed = angle.copy(thumbColor = Color.Red),
        ),
        ValueSample(
            name = "CircularSliderStyle",
            value = circular,
            copy = circular.copy(),
            changed = circular.copy(rangeColor = Color.Red),
        ),
        ValueSample(
            name = "CircularSliderScale",
            value = scale,
            copy = scale.copy(),
            changed = scale.copy(step = 2f),
        ),
        ValueSample(
            name = "ColorPickerStyle",
            value = picker,
            copy = picker.copy(),
            changed = picker.copy(hueLabel = "Tone"),
        ),
        ValueSample(
            name = "TimerStyle",
            value = timer,
            copy = timer.copy(),
            changed = timer.copy(valueColor = Color.Red),
        ),
        ValueSample(
            name = "RelativeTimeStyle",
            value = relative,
            copy = relative.copy(),
            changed = relative.copy(timeColor = Color.Red),
        ),
        ValueSample(
            name = "RelativeTimeZone",
            value = zone,
            copy = zone.copy(),
            changed = zone.copy(label = "Lisbon"),
        ),
    )
}
