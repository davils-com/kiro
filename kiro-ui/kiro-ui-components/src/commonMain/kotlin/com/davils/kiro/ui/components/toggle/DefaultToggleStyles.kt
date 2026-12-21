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

package com.davils.kiro.ui.components.toggle

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlSize
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors

private val metricsBySize: Map<ToggleSize, (Theme) -> ToggleMetrics> = mapOf(
    ToggleSize.Default to { theme -> regular(theme = theme, control = theme.sizes.md) },
    ToggleSize.Sm to { theme -> small(theme = theme, control = theme.sizes.sm) },
    ToggleSize.Lg to { theme -> regular(theme = theme, control = theme.sizes.lg) },
)

private val bordered: Set<ToggleVariant> = setOf(ToggleVariant.Outline)

internal fun defaultToggleStyle(theme: Theme, variant: ToggleVariant, size: ToggleSize): ToggleStyle {
    val measured = requireNotNull(metricsBySize[size]) { "No default style for the toggle size $size." }
    require(variant in knownVariants) { "No default style for the toggle variant $variant." }
    val isBordered = variant in bordered
    val metrics = measured(theme)
    return ToggleStyle(
        height = metrics.height,
        minWidth = metrics.height,
        horizontalPadding = metrics.padding,
        iconEdgePadding = metrics.iconEdgePadding,
        gap = theme.spacing(steps = 1f),
        shape = RoundedCornerShape(metrics.radius),
        textStyle = theme.textStyleOf(size = metrics.textSize, weight = FontWeight.Medium),
        iconSize = metrics.iconSize,
        colors = colorsOf(theme = theme, container = Color.Transparent, isBordered = isBordered),
        checkedColors = colorsOf(theme = theme, container = theme.colors.fill.soft, isBordered = isBordered),
        borderWidth = borderWidthOf(theme = theme, isBordered = isBordered),
        ringWidth = theme.focusRing.width,
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}

private fun regular(theme: Theme, control: ControlSize): ToggleMetrics = ToggleMetrics(
    height = control.height,
    padding = control.padding,
    iconEdgePadding = theme.spacing(steps = 2f),
    radius = theme.radii.lg,
    iconSize = control.icon,
    textSize = theme.typography.scale.sm,
)

private fun small(theme: Theme, control: ControlSize): ToggleMetrics = regular(theme = theme, control = control).copy(
    iconEdgePadding = theme.spacing(steps = 1.5f),
    radius = theme.radii.md,
    textSize = theme.typography.scale.xs,
)

private val knownVariants: Set<ToggleVariant> = setOf(ToggleVariant.Default, ToggleVariant.Outline)

private fun colorsOf(theme: Theme, container: Color, isBordered: Boolean): StateColors = theme.controlColors(
    container = StateValue(default = container, pressed = theme.colors.fill.pressed),
    content = StateValue(default = theme.colors.content.strong),
    border = borderOf(isBordered = isBordered, theme = theme),
)

private fun borderOf(isBordered: Boolean, theme: Theme): Color {
    if (isBordered) return theme.colors.stroke.field
    return Color.Transparent
}

private fun borderWidthOf(theme: Theme, isBordered: Boolean): Dp {
    if (isBordered) return theme.borders.thin
    return 0.dp
}
