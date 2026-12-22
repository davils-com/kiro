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

package com.davils.kiro.ui.components.nativeselect

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.outlineColor
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

private const val DARK_FILL: Float = 0.3f
private const val DARK_HOVER: Float = 0.5f
private const val MENU_RING: Float = 0.1f

private val small: Set<NativeSelectSize> = setOf(NativeSelectSize.Sm)
private val known: Set<NativeSelectSize> = setOf(NativeSelectSize.Default, NativeSelectSize.Sm)

internal fun defaultNativeSelectStyle(theme: Theme, size: NativeSelectSize): NativeSelectStyle {
    require(size in known) { "No default style for the native select size $size." }
    val isSmall = size in small
    val control = theme.sizes.md.takeUnless { isSmall } ?: theme.sizes.sm
    val radius = theme.radii.lg.takeUnless { isSmall } ?: theme.radii.md
    val vertical = theme.spacing(steps = 1f).takeUnless { isSmall } ?: theme.spacing(steps = 0.5f)
    return NativeSelectStyle(
        height = control.height,
        shape = RoundedCornerShape(radius),
        padding = PaddingValues(start = control.padding, top = vertical, end = iconRoomOf(theme), bottom = vertical),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        placeholderColor = theme.colors.content.subtle,
        colors = selectColorsOf(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        icon = NativeSelectIcon(
            icon = Lucide.ChevronDown,
            size = theme.sizes.md.icon,
            color = theme.colors.content.subtle,
            endPadding = control.padding,
        ),
        menu = menuStyleOf(theme),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}

private fun iconRoomOf(theme: Theme): Dp = theme.spacing(steps = 8f)

private fun selectColorsOf(theme: Theme): StateColors {
    val input = theme.colors.stroke.field
    val fill = theme.inputTint(DARK_FILL).takeIf { theme.isDark } ?: Color.Transparent
    val hovered = theme.inputTint(DARK_HOVER).takeIf { theme.isDark }
    return theme.controlColors(
        container = StateValue(default = fill, hovered = hovered),
        content = StateValue(default = theme.colors.content.strong),
        border = input,
    )
}

private fun menuStyleOf(theme: Theme): NativeSelectMenuStyle {
    val inset = theme.spacing(steps = 1f)
    val itemInset = theme.spacing(steps = 1.5f)
    return NativeSelectMenuStyle(
        container = theme.colors.surface.overlay,
        content = theme.colors.content.strong,
        shape = RoundedCornerShape(theme.radii.lg),
        ring = Border(width = theme.borders.thin, color = theme.outlineColor(MENU_RING)),
        shadow = theme.shadows.md,
        padding = inset,
        offset = inset,
        collisionPadding = theme.spacing(steps = 1.25f),
        itemPadding = PaddingValues(start = itemInset, top = itemInset, end = iconRoomOf(theme), bottom = itemInset),
        itemShape = RoundedCornerShape(theme.radii.md),
        itemTextStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        highlight = theme.colors.fill.hover,
        highlightContent = theme.colors.content.strong,
        groupPadding = PaddingValues(horizontal = itemInset, vertical = inset),
        groupTextStyle = theme.textStyleOf(size = theme.typography.scale.xs),
        groupColor = theme.colors.content.subtle,
        check = NativeSelectIcon(
            icon = Lucide.Check,
            size = theme.sizes.md.icon,
            color = Color.Unspecified,
            endPadding = theme.spacing(steps = 2f),
        ),
        disabledAlpha = theme.disabledAlpha,
    )
}
