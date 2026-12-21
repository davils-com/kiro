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
import com.davils.kiro.ui.components.numberinput.NumberInputStyles
import com.davils.kiro.ui.components.numberinput.NumberScale
import com.davils.kiro.ui.components.passwordinput.PasswordInputStyles
import com.davils.kiro.ui.components.progress.CircularProgressStyles
import com.davils.kiro.ui.components.rating.RatingSize
import com.davils.kiro.ui.components.rating.RatingStyles
import com.davils.kiro.ui.components.segmentgroup.SegmentGroupSize
import com.davils.kiro.ui.components.segmentgroup.SegmentGroupStyles
import com.davils.kiro.ui.components.segmentgroup.SegmentGroupVariant
import com.davils.kiro.ui.components.status.StatusSize
import com.davils.kiro.ui.components.status.StatusStyles
import com.davils.kiro.ui.components.status.StatusTone
import com.davils.kiro.ui.core.Theme

internal fun circularToStatusSamples(): List<ValueSample> {
    val theme = Theme.light()
    val circular = CircularProgressStyles.Default.resolve(theme)
    val number = NumberInputStyles.Default.resolve(theme)
    val scale = NumberScale(range = 0.0..1.0)
    val password = PasswordInputStyles.Default.resolve(theme)
    val rating = RatingStyles.Default.resolve(theme, RatingSize.Default)
    val segments = SegmentGroupStyles.Default.resolve(theme, SegmentGroupVariant.Default, SegmentGroupSize.Default)
    val status = StatusStyles.Default.resolve(theme, StatusTone.Neutral, StatusSize.Default)
    return listOf(
        ValueSample(
            name = "CircularProgressStyle",
            value = circular,
            copy = circular.copy(),
            changed = circular.copy(indicatorColor = Color.Red),
        ),
        ValueSample(
            name = "NumberInputStyle",
            value = number,
            copy = number.copy(),
            changed = number.copy(incrementLabel = "More"),
        ),
        ValueSample(
            name = "NumberScale",
            value = scale,
            copy = scale.copy(),
            changed = scale.copy(step = 2.0),
        ),
        ValueSample(
            name = "PasswordInputStyle",
            value = password,
            copy = password.copy(),
            changed = password.copy(showLabel = "Reveal"),
        ),
        ValueSample(
            name = "RatingStyle",
            value = rating,
            copy = rating.copy(),
            changed = rating.copy(filledColor = Color.Red),
        ),
        ValueSample(
            name = "SegmentGroupStyle",
            value = segments,
            copy = segments.copy(),
            changed = segments.copy(indicatorColor = Color.Red),
        ),
        ValueSample(
            name = "StatusStyle",
            value = status,
            copy = status.copy(),
            changed = status.copy(color = Color.Red),
        ),
    )
}
