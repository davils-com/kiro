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
package com.davils.kiro.ui.components.docking.style

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.contextmenu.ContextMenuStyleKey
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.resizable.ResizableStyleKey
import com.davils.kiro.ui.components.tooltip.TooltipStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Ellipsis
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.X

private const val LEAST_SHARE: Float = 8f
private const val TITLE_STEPS: Float = 48f
private const val TAB_PADDING_STEPS: Float = 3f
private const val GAP_STEPS: Float = 1.5f
private const val GHOST_STEPS: Float = 2f
private const val RIM_STEPS: Float = 2f
private const val STRIP_STEPS: Float = 2f
private const val PLACE_ALPHA: Float = 0.16f
private const val STRIP_ALPHA: Float = 0.08f

internal fun defaultDockAreaStyle(theme: Theme): DockAreaStyle = DockAreaStyle(
    tabs = tabsOf(theme),
    stripes = stripesOf(theme),
    panels = panelsOf(theme),
    badge = badgeOf(theme),
    drop = dropOf(theme),
    dividers = theme.components.resolve(ResizableStyleKey, theme).resolve(theme),
    leastShare = LEAST_SHARE,
    sidebarSpan = DockSidebarSpan.Full,
    menu = theme.components.resolve(ContextMenuStyleKey, theme).resolve(theme),
    texts = dockTextsOf(theme.formats),
)

private fun tabsOf(theme: Theme): DockTabStyle {
    val colors = theme.colors
    return DockTabStyle(
        height = theme.sizes.lg.height,
        container = colors.surface.sunken,
        line = lineOf(theme),
        horizontalPadding = theme.spacing(steps = TAB_PADDING_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        maxWidth = theme.spacing(steps = TITLE_STEPS),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        iconSize = theme.sizes.sm.icon,
        colors = theme.controlColors(
            container = StateValue(
                default = Color.Transparent,
                hovered = colors.fill.hover,
                selected = colors.surface.canvas,
            ),
            content = StateValue(
                default = colors.content.subtle,
                hovered = colors.content.strong,
                selected = colors.content.strong,
            ),
        ),
        ringWidth = theme.focusRing.width,
        indicator = Border(width = theme.borders.thick, color = colors.accent.solid),
        restingIndicator = Border(width = theme.borders.thick, color = colors.stroke.strong),
        close = smallButtonOf(theme),
        closeIcon = Lucide.X,
        listIcon = Lucide.ChevronDown,
        colorAnimation = theme.colorTransition(),
    )
}

private fun stripesOf(theme: Theme): DockStripeStyle {
    val colors = theme.colors
    return DockStripeStyle(
        container = colors.surface.sunken,
        line = lineOf(theme),
        padding = theme.spacing(steps = 1f),
        gap = theme.spacing(steps = 1f),
        buttonSize = theme.sizes.md.height,
        buttonShape = RoundedCornerShape(theme.radii.md),
        iconSize = theme.sizes.md.icon,
        colors = theme.controlColors(
            container = StateValue(
                default = Color.Transparent,
                hovered = colors.fill.hover,
                pressed = colors.fill.pressed,
                selected = colors.accent.soft,
            ),
            content = StateValue(
                default = colors.content.subtle,
                hovered = colors.content.strong,
                selected = colors.accent.content,
            ),
        ),
        ringWidth = theme.focusRing.width,
        tooltip = theme.components.resolve(TooltipStyleKey, theme).resolve(theme),
        more = buttonOf(theme = theme, size = ButtonSize.IconSm),
        moreIcon = Lucide.Ellipsis,
        colorAnimation = theme.colorTransition(),
    )
}

private fun panelsOf(theme: Theme): DockPanelStyle = DockPanelStyle(
    container = theme.colors.surface.canvas,
    headerContainer = theme.colors.surface.sunken,
    headerHeight = theme.sizes.lg.height,
    headerPadding = theme.spacing(steps = TAB_PADDING_STEPS),
    headerGap = theme.spacing(steps = 1f),
    headerLine = lineOf(theme),
    titleStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
    titleColor = theme.colors.content.strong,
    controls = smallButtonOf(theme),
    moreIcon = Lucide.Ellipsis,
    hideIcon = Lucide.Minus,
    openAnimation = theme.sizeTransition(),
)

private fun badgeOf(theme: Theme): DockBadgeStyle = DockBadgeStyle(
    container = theme.colors.accent.solid,
    content = theme.colors.accent.onSolid,
    shape = CircleShape,
    horizontalPadding = theme.spacing(steps = 1f),
    height = theme.spacing(steps = 4f),
    textStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
)

private fun dropOf(theme: Theme): DockDropStyle {
    val accent = theme.colors.accent.solid
    return DockDropStyle(
        container = accent.copy(alpha = PLACE_ALPHA),
        border = Border(width = theme.borders.thin, color = accent),
        shape = RoundedCornerShape(theme.radii.sm),
        stripContainer = accent.copy(alpha = STRIP_ALPHA),
        line = Border(width = theme.borders.thick, color = accent),
        rim = theme.spacing(steps = RIM_STEPS),
        strip = theme.sizes.md.height + theme.spacing(steps = STRIP_STEPS),
        ghost = PanelStyle(
            container = theme.colors.surface.overlay,
            content = theme.colors.content.strong,
            shape = RoundedCornerShape(theme.radii.md),
            ring = lineOf(theme),
            shadow = theme.shadows.md,
            padding = theme.spacing(steps = GAP_STEPS),
        ),
        ghostTextStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        ghostOffset = theme.spacing(steps = GHOST_STEPS),
        animation = theme.spatialSpring(),
    )
}

private fun lineOf(theme: Theme): Border = Border(width = theme.borders.thin, color = theme.colors.stroke.default)

private fun smallButtonOf(theme: Theme): ButtonStyle = buttonOf(theme = theme, size = ButtonSize.IconXs)

private fun buttonOf(theme: Theme, size: ButtonSize): ButtonStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return buttons.resolve(theme, ButtonVariant.Ghost, size)
}
