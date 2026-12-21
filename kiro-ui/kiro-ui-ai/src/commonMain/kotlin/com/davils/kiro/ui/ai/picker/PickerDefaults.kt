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

package com.davils.kiro.ui.ai.picker

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.conversation.conversationText
import com.davils.kiro.ui.components.dialog.DialogStyle
import com.davils.kiro.ui.components.dialog.DialogStyleKey
import com.davils.kiro.ui.components.input.InputStyle
import com.davils.kiro.ui.components.input.InputStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide

internal class PickerDefaults(theme: Theme) {
    private val colors = theme.colors
    private val scale = theme.typography.scale
    val dialog: DialogStyle = theme.components.resolve(DialogStyleKey, theme).resolve(theme)
    val search: InputStyle = theme.components.resolve(InputStyleKey, theme).resolve(theme)
    val listMaxHeight: Dp = theme.spacing(steps = 72f)
    val listGap: Dp = theme.borders.thin
    val headingStyle: TextStyle = theme.conversationText(size = scale.xs, weight = FontWeight.Medium)
    val headingColor: Color = colors.content.subtle
    val headingPadding: Dp = theme.sizes.xs.gap
    val rowShape: Shape = theme.radii.shape(theme.radii.md)
    val rowHeight: Dp = theme.sizes.lg.height
    val rowPadding: Dp = theme.sizes.sm.padding
    val rowGap: Dp = theme.sizes.sm.gap
    val rowHighlight: Color = colors.fill.hover
    val textStyle: TextStyle = theme.conversationText(size = scale.sm, weight = FontWeight.Medium)
    val textColor: Color = colors.content.strong
    val descriptionStyle: TextStyle = theme.conversationText(size = scale.xs)
    val descriptionColor: Color = colors.content.subtle
    val checkIcon: IconGraphic = Lucide.Check
    val checkColor: Color = colors.content.strong
    val iconSize: Dp = theme.sizes.sm.icon
    val focusRing: Border = Border(width = theme.borders.thick, color = colors.stroke.focus)
    val emptyStyle: TextStyle = theme.conversationText(size = scale.sm)
    val emptyColor: Color = colors.content.subtle
}
