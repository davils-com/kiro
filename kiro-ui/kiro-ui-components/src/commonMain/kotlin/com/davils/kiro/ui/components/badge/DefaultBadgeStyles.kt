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

package com.davils.kiro.ui.components.badge

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.darkAware
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.primitive.tintedDestructive
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors

private const val HOVER_ALPHA: Float = 0.8f
private const val GHOST_DARK_HOVER_ALPHA: Float = 0.5f
private const val DESTRUCTIVE_LIGHT: Float = 0.1f
private const val DESTRUCTIVE_DARK: Float = 0.2f
private const val DESTRUCTIVE_HOVER: Float = 0.2f
private const val DESTRUCTIVE_RING_LIGHT: Float = 0.2f
private const val DESTRUCTIVE_RING_DARK: Float = 0.4f

private val colorsByVariant: Map<BadgeVariant, (Theme) -> StateColors> = mapOf(
    BadgeVariant.Default to ::defaultColors,
    BadgeVariant.Secondary to ::secondaryColors,
    BadgeVariant.Destructive to ::destructiveColors,
    BadgeVariant.Outline to ::outlineColors,
    BadgeVariant.Ghost to ::ghostColors,
    BadgeVariant.Link to ::linkColors,
)

internal fun defaultBadgeStyle(theme: Theme, variant: BadgeVariant): BadgeStyle {
    val colors = requireNotNull(colorsByVariant[variant]) { "No default style for the badge variant $variant." }
    return BadgeStyle(
        height = theme.spacing(steps = 5f),
        horizontalPadding = theme.spacing(steps = 2f),
        iconEdgePadding = theme.spacing(steps = 1.5f),
        gap = theme.spacing(steps = 1f),
        shape = RoundedCornerShape(theme.radii.xl4),
        textStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        iconSize = theme.sizes.xs.icon,
        colors = colors(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        isUnderlinedOnHover = variant == BadgeVariant.Link,
        colorAnimation = theme.colorTransition(),
    )
}

private fun defaultColors(theme: Theme): StateColors {
    val primary = theme.colors.accent.solid
    return theme.controlColors(
        container = StateValue(default = primary, hovered = primary.copy(alpha = HOVER_ALPHA)),
        content = StateValue(default = theme.colors.accent.onSolid),
    )
}

private fun secondaryColors(theme: Theme): StateColors {
    val secondary = theme.colors.fill.soft
    return theme.controlColors(
        container = StateValue(default = secondary, hovered = secondary.copy(alpha = HOVER_ALPHA)),
        content = StateValue(default = theme.colors.content.strong),
    )
}

private fun destructiveColors(theme: Theme): StateColors {
    val destructive = theme.colors.status.critical.content
    val container = destructive.copy(alpha = theme.darkAware(light = DESTRUCTIVE_LIGHT, dark = DESTRUCTIVE_DARK))
    return theme.controlColors(
        container = StateValue(default = container, hovered = destructive.copy(alpha = DESTRUCTIVE_HOVER)),
        content = StateValue(default = theme.tintedDestructive()),
        focusRing = destructive.copy(
            alpha = theme.darkAware(light = DESTRUCTIVE_RING_LIGHT, dark = DESTRUCTIVE_RING_DARK),
        ),
    )
}

private fun outlineColors(theme: Theme): StateColors {
    val colors = theme.colors
    return theme.controlColors(
        container = StateValue(default = Color.Transparent, hovered = colors.fill.soft),
        content = StateValue(default = colors.content.strong, hovered = colors.content.subtle),
        border = colors.stroke.default,
    )
}

private fun ghostColors(theme: Theme): StateColors {
    val colors = theme.colors
    val hovered = colors.fill.soft.copy(alpha = theme.darkAware(light = 1f, dark = GHOST_DARK_HOVER_ALPHA))
    return theme.controlColors(
        container = StateValue(default = Color.Transparent, hovered = hovered),
        content = StateValue(default = colors.content.strong, hovered = colors.content.subtle),
    )
}

private fun linkColors(theme: Theme): StateColors = theme.controlColors(
    container = StateValue(default = Color.Transparent),
    content = StateValue(default = theme.colors.accent.solid),
)
