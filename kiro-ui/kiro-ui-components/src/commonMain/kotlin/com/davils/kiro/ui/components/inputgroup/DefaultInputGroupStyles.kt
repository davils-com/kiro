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

package com.davils.kiro.ui.components.inputgroup

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.input.fieldColorsOf
import com.davils.kiro.ui.components.input.inputTextStyleOf
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

internal fun defaultInputGroupStyle(theme: Theme): InputGroupStyle = InputGroupStyle(
    minHeight = theme.sizes.md.height,
    shape = RoundedCornerShape(theme.radii.lg),
    colors = fieldColorsOf(theme),
    borderWidth = theme.borders.thin,
    ringWidth = theme.focusRing.width,
    disabledAlpha = theme.disabledAlpha,
    colorAnimation = theme.colorTransition(),
    control = controlStyle(theme),
    addon = addonStyle(theme),
)

private fun controlStyle(theme: Theme): InputGroupControlStyle = InputGroupControlStyle(
    text = inputTextStyleOf(theme),
    horizontalPadding = theme.sizes.md.padding,
    verticalPadding = theme.spacing(steps = 1f),
    inlinePadding = theme.spacing(steps = 1.5f),
    blockPadding = theme.spacing(steps = 3f),
    textareaVerticalPadding = theme.spacing(steps = 2f),
    textareaMinHeight = theme.spacing(steps = 16f),
)

private fun addonStyle(theme: Theme): InputGroupAddonStyle {
    val text = theme.typography.scale.sm
    val gap = theme.spacing(steps = 2f)
    return InputGroupAddonStyle(
        gap = gap,
        inlinePadding = gap,
        verticalPadding = theme.spacing(steps = 1.5f),
        blockHorizontalPadding = theme.sizes.md.padding,
        blockPadding = gap,
        textStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        plainTextStyle = theme.textStyleOf(size = text),
        color = theme.colors.content.subtle,
        iconSize = theme.sizes.md.icon,
        buttonOffset = theme.spacing(steps = 1.2f),
    )
}
