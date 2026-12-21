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

package com.davils.kiro.ui.media.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.media.android.AndroidStyles
import com.davils.kiro.ui.media.device.PhoneButton
import com.davils.kiro.ui.media.device.PhoneEdge
import com.davils.kiro.ui.media.frame.FrameStyles
import com.davils.kiro.ui.media.frame.FrameVariant
import com.davils.kiro.ui.media.iphone.IPhoneStyles
import com.davils.kiro.ui.media.safari.SafariStyles

internal fun deviceSamples(): List<ValueSample> {
    val theme = Theme.light()
    val frame = FrameStyles.Default.resolve(theme, FrameVariant.Default)
    val safari = SafariStyles.Default.resolve(theme)
    val iPhone = IPhoneStyles.Default.resolve(theme)
    val android = AndroidStyles.Default.resolve(theme)
    val button = PhoneButton(edge = PhoneEdge.Left, offset = 0f, length = 1f)
    return listOf(
        ValueSample(name = "FrameStyle", value = frame, copy = frame.copy(), changed = frame.copy(gap = 1.dp)),
        ValueSample(name = "SafariStyle", value = safari, copy = safari.copy(), changed = safari.copy(barGap = 1.dp)),
        ValueSample(name = "IPhoneStyle", value = iPhone, copy = iPhone.copy(), changed = iPhone.copy(width = 1.dp)),
        ValueSample(
            name = "AndroidStyle",
            value = android,
            copy = android.copy(),
            changed = android.copy(width = 1.dp),
        ),
        ValueSample(
            name = "PhoneButton",
            value = button,
            copy = button.copy(),
            changed = button.copy(edge = PhoneEdge.Right),
        ),
    )
}
