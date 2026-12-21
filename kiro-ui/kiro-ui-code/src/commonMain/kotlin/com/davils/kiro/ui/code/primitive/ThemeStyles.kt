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

package com.davils.kiro.ui.code.primitive

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.TextSize

internal fun Theme.textStyleOf(
    size: TextSize,
    weight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = size.lineHeight,
    family: FontFamily = typography.families.sans,
): TextStyle = TextStyle(
    fontFamily = family,
    fontSize = size.fontSize,
    lineHeight = lineHeight,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None),
)

internal fun Theme.codeStyleOf(size: TextSize, weight: FontWeight = FontWeight.Normal): TextStyle =
    textStyleOf(size = size, weight = weight, family = typography.families.mono)

internal fun Theme.neutralTone(): StatusColor = StatusColor(
    solid = colors.content.subtle,
    onSolid = colors.surface.canvas,
    soft = colors.fill.soft,
    content = colors.content.default,
    stroke = colors.stroke.default,
)

internal fun BadgeStyle.toned(tone: StatusColor): BadgeStyle = copy(
    colors = StateColors(
        container = StateValue(default = tone.soft),
        content = StateValue(default = tone.content),
        border = StateValue(default = tone.stroke),
        ring = StateValue(default = Color.Transparent),
    ),
)
