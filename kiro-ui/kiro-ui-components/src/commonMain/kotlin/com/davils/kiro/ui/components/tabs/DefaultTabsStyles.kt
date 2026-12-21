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

package com.davils.kiro.ui.components.tabs

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.elevation.BoxShadow
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors

private const val IDLE_ALPHA: Float = 0.6f
private const val DARK_ACTIVE: Float = 0.3f

private val known: Set<TabsVariant> = setOf(TabsVariant.Default, TabsVariant.Line)

internal fun defaultTabsStyle(theme: Theme, variant: TabsVariant): TabsStyle {
    require(variant in known) { "No default style for the tabs variant $variant." }
    val isLine = variant == TabsVariant.Line
    val colors = theme.colors
    val control = theme.sizes.md
    val listPadding = theme.spacing(steps = 0.75f)
    return TabsStyle(
        gap = theme.spacing(steps = 2f),
        listContainer = colors.fill.soft.takeUnless { isLine } ?: Color.Transparent,
        listShape = RoundedCornerShape(theme.radii.lg).takeUnless { isLine } ?: RectangleShape,
        listPadding = listPadding,
        listHeight = control.height,
        listGap = theme.spacing(steps = 1f).takeIf { isLine } ?: 0.dp,
        triggerHeight = control.height - listPadding * 2 - theme.borders.thin,
        triggerShape = RoundedCornerShape(theme.radii.md),
        triggerHorizontalPadding = theme.spacing(steps = 1.5f),
        triggerIconEdgePadding = theme.spacing(steps = 1f),
        triggerGap = control.gap,
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        iconSize = control.icon,
        colors = triggerColorsOf(theme = theme, isLine = isLine),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        activeShadow = theme.shadows.sm.takeUnless { isLine } ?: BoxShadow.None,
        indicator = indicatorOf(theme = theme).takeIf { isLine },
        contentTextStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}

private fun indicatorOf(theme: Theme): TabsIndicator = TabsIndicator(
    color = theme.colors.content.strong,
    thickness = theme.borders.thick,
    offset = theme.spacing(steps = 1.25f),
    verticalOffset = theme.spacing(steps = 1f),
)

private fun triggerColorsOf(theme: Theme, isLine: Boolean): StateColors {
    val colors = theme.colors
    val idle = colors.content.subtle.takeIf { theme.isDark } ?: colors.content.strong.copy(alpha = IDLE_ALPHA)
    val active = activeContainerOf(theme = theme).takeUnless { isLine } ?: Color.Transparent
    val activeBorder = colors.stroke.field.takeIf { theme.isDark && !isLine } ?: Color.Transparent
    val base = theme.controlColors(
        container = StateValue(default = Color.Transparent, selected = active),
        content = StateValue(default = idle, hovered = colors.content.strong, selected = colors.content.strong),
    )
    return base.copy(border = base.border.copy(selected = activeBorder))
}

private fun activeContainerOf(theme: Theme): Color {
    if (theme.isDark) return theme.inputTint(DARK_ACTIVE)
    return theme.colors.surface.canvas
}
