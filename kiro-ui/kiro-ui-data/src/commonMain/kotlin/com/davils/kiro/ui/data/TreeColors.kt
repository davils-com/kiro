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

package com.davils.kiro.ui.data

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors

internal fun Theme.treeColors(): StateColors = StateColors(
    container = StateValue(default = Color.Transparent, hovered = colors.fill.hover, pressed = colors.fill.pressed),
    content = StateValue(default = colors.content.default, disabled = colors.content.subtle),
    border = StateValue(default = Color.Transparent),
    ring = StateValue(default = Color.Transparent),
)

internal fun Theme.treeSelectedColors(): StateColors = StateColors(
    container = StateValue(default = colors.accent.soft),
    content = StateValue(default = colors.accent.content),
    border = StateValue(default = Color.Transparent),
    ring = StateValue(default = Color.Transparent),
)
