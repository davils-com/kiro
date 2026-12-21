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

package com.davils.kiro.ui.components.button

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.darkAware
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.linkColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.primitive.tintedDestructive
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlSize
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors

private const val OUTLINE_DARK_HOVER: Float = 1.6f
private const val DESTRUCTIVE_LIGHT: Float = 0.1f
private const val DESTRUCTIVE_DARK: Float = 0.2f
private const val DESTRUCTIVE_HOVER_LIGHT: Float = 0.2f
private const val DESTRUCTIVE_HOVER_DARK: Float = 0.25f
private const val DESTRUCTIVE_RING_LIGHT: Float = 0.2f
private const val DESTRUCTIVE_RING_DARK: Float = 0.4f

private val metricsBySize: Map<ButtonSize, (Theme) -> ButtonMetrics> = mapOf(
    ButtonSize.Default to { theme -> regular(theme = theme, control = theme.sizes.md) },
    ButtonSize.Xs to { theme -> small(theme = theme, control = theme.sizes.xs) },
    ButtonSize.Sm to { theme -> small(theme = theme, control = theme.sizes.sm) },
    ButtonSize.Lg to { theme -> regular(theme = theme, control = theme.sizes.lg) },
    ButtonSize.Icon to { theme -> square(metrics = regular(theme = theme, control = theme.sizes.md)) },
    ButtonSize.IconXs to { theme -> square(metrics = small(theme = theme, control = theme.sizes.xs)) },
    ButtonSize.IconSm to { theme -> square(metrics = small(theme = theme, control = theme.sizes.sm)) },
    ButtonSize.IconLg to { theme -> square(metrics = regular(theme = theme, control = theme.sizes.lg)) },
)

private val colorsByVariant: Map<ButtonVariant, (Theme) -> StateColors> = mapOf(
    ButtonVariant.Default to ::defaultColors,
    ButtonVariant.Outline to ::outlineColors,
    ButtonVariant.Secondary to ::secondaryColors,
    ButtonVariant.Ghost to ::ghostColors,
    ButtonVariant.Destructive to ::destructiveColors,
    ButtonVariant.Link to ::linkColors,
)

internal fun defaultButtonStyle(theme: Theme, variant: ButtonVariant, size: ButtonSize): ButtonStyle {
    val measured = requireNotNull(metricsBySize[size]) { "No default style for the button size $size." }
    val colors = requireNotNull(colorsByVariant[variant]) { "No default style for the button variant $variant." }
    val metrics = measured(theme)
    return ButtonStyle(
        height = metrics.height,
        minWidth = minWidthOf(metrics),
        horizontalPadding = metrics.padding,
        iconEdgePadding = metrics.iconEdgePadding,
        gap = metrics.gap,
        shape = RoundedCornerShape(metrics.radius),
        textStyle = theme.textStyleOf(size = metrics.textSize, weight = FontWeight.Medium),
        iconSize = metrics.iconSize,
        colors = colors(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        isUnderlinedOnHover = variant == ButtonVariant.Link,
        pressOffset = theme.spacing(steps = 0.25f),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}

private fun regular(theme: Theme, control: ControlSize): ButtonMetrics = ButtonMetrics(
    height = control.height,
    isSquare = false,
    padding = control.padding,
    iconEdgePadding = theme.spacing(steps = 2f),
    gap = control.gap,
    radius = theme.radii.lg,
    iconSize = control.icon,
    textSize = theme.typography.scale.sm,
)

private fun small(theme: Theme, control: ControlSize): ButtonMetrics = regular(theme = theme, control = control).copy(
    iconEdgePadding = theme.spacing(steps = 1.5f),
    radius = theme.radii.md,
    textSize = theme.typography.scale.xs,
)

private fun square(metrics: ButtonMetrics): ButtonMetrics =
    metrics.copy(isSquare = true, padding = 0.dp, iconEdgePadding = 0.dp, gap = 0.dp)

private fun minWidthOf(metrics: ButtonMetrics): Dp {
    if (metrics.isSquare) return metrics.height
    return 0.dp
}

private fun defaultColors(theme: Theme): StateColors {
    val accent = theme.colors.accent
    return theme.controlColors(
        container = StateValue(default = accent.solid, hovered = accent.hover, pressed = accent.pressed),
        content = StateValue(default = accent.onSolid),
    )
}

private fun outlineColors(theme: Theme): StateColors {
    val colors = theme.colors
    val fill = colors.fill
    val container = StateValue(
        default = colors.surface.canvas,
        hovered = fill.soft,
        pressed = fill.hover,
        expanded = fill.soft,
    )
    val darkContainer = StateValue(
        default = theme.inputTint(1f),
        hovered = theme.inputTint(OUTLINE_DARK_HOVER),
        expanded = fill.soft,
    )
    return theme.controlColors(
        container = darkAware(theme = theme, light = container, dark = darkContainer),
        content = StateValue(default = colors.content.strong),
        border = darkAware(theme = theme, light = colors.stroke.default, dark = colors.stroke.field),
    )
}

private fun secondaryColors(theme: Theme): StateColors {
    val fill = theme.colors.fill
    return theme.controlColors(
        container = StateValue(default = fill.soft, hovered = fill.hover, pressed = fill.pressed, expanded = fill.soft),
        content = StateValue(default = theme.colors.content.strong),
    )
}

private fun ghostColors(theme: Theme): StateColors {
    val fill = theme.colors.fill
    return theme.controlColors(
        container = StateValue(
            default = Color.Transparent,
            hovered = fill.soft,
            pressed = fill.hover,
            expanded = fill.soft,
        ),
        content = StateValue(default = theme.colors.content.strong),
    )
}

private fun destructiveColors(theme: Theme): StateColors {
    val destructive = theme.colors.status.critical.content
    val container = destructive.copy(alpha = theme.darkAware(light = DESTRUCTIVE_LIGHT, dark = DESTRUCTIVE_DARK))
    val hovered = destructive.copy(
        alpha = theme.darkAware(light = DESTRUCTIVE_HOVER_LIGHT, dark = DESTRUCTIVE_HOVER_DARK),
    )
    return theme.controlColors(
        container = StateValue(default = container, hovered = hovered),
        content = StateValue(default = theme.tintedDestructive()),
        focusBorder = destructive,
        focusRing = destructive.copy(
            alpha = theme.darkAware(light = DESTRUCTIVE_RING_LIGHT, dark = DESTRUCTIVE_RING_DARK),
        ),
    )
}

private fun linkColors(theme: Theme): StateColors = theme.controlColors(
    container = StateValue(default = Color.Transparent),
    content = StateValue(default = theme.linkColor()),
)

private fun <T> darkAware(theme: Theme, light: T, dark: T): T {
    if (theme.isDark) return dark
    return light
}
