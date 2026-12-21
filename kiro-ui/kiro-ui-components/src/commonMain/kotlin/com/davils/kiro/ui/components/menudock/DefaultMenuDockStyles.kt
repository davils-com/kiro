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

package com.davils.kiro.ui.components.menudock

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.motion.springOf
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlSize
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.TextSize

private const val PADDING_STEPS: Float = 1f
private const val GAP_STEPS: Float = 1f
private const val LABEL_STEPS: Float = 4f
private const val CONTENT_GAP_STEPS: Float = 0.5f
private const val WIDTH_FACTOR: Int = 2

private val controls: Map<MenuDockSize, (Theme) -> ControlSize> = mapOf(
    MenuDockSize.Default to { theme -> theme.sizes.md },
    MenuDockSize.Sm to { theme -> theme.sizes.sm },
    MenuDockSize.Lg to { theme -> theme.sizes.lg },
)

private val texts: Map<MenuDockSize, (Theme) -> TextSize> = mapOf(
    MenuDockSize.Default to { theme -> theme.typography.scale.xs },
    MenuDockSize.Sm to { theme -> theme.typography.scale.xs },
    MenuDockSize.Lg to { theme -> theme.typography.scale.sm },
)

internal fun defaultMenuDockStyle(theme: Theme, size: MenuDockSize): MenuDockStyle {
    val control = requireNotNull(controls[size]) { "No default style for the menu dock size $size." }
    val text = requireNotNull(texts[size]) { "No default style for the menu dock size $size." }
    return sized(theme = theme, control = control(theme), text = text(theme))
}

private fun sized(theme: Theme, control: ControlSize, text: TextSize): MenuDockStyle {
    val colors = theme.colors
    return MenuDockStyle(
        padding = theme.spacing(steps = PADDING_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        shape = theme.radii.shape(theme.radii.xl),
        containerColor = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        itemHeight = control.height + theme.spacing(steps = LABEL_STEPS),
        rowHeight = control.height,
        itemMinWidth = control.height * WIDTH_FACTOR,
        itemPadding = control.padding,
        itemShape = theme.radii.shape(theme.radii.md),
        contentGap = theme.spacing(steps = CONTENT_GAP_STEPS),
        rowGap = control.gap,
        iconSize = control.icon,
        textStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        content = StateValue(
            default = colors.content.subtle,
            hovered = colors.content.strong,
            selected = colors.content.strong,
        ),
        hoverColor = colors.fill.hover,
        indicatorColor = colors.accent.solid,
        indicatorShape = CircleShape,
        indicatorThickness = theme.borders.thick,
        indicatorLeading = theme.springOf(theme.motion.indicator.leading),
        indicatorTrailing = theme.springOf(theme.motion.indicator.trailing),
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
    )
}
