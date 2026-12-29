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

package com.davils.kiro.ui.components.segmentgroup

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.spacing.ControlSize
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf

private const val PADDING_STEPS: Float = 0.75f
private const val GAP_STEPS: Float = 0.5f
private const val UNDERLINE_GAP_STEPS: Float = 1f

private val controls: Map<SegmentGroupSize, (Theme) -> ControlSize> = mapOf(
    SegmentGroupSize.Default to { theme -> theme.sizes.md },
    SegmentGroupSize.Sm to { theme -> theme.sizes.sm },
    SegmentGroupSize.Lg to { theme -> theme.sizes.lg },
)

private val looks: Map<SegmentGroupVariant, (Theme, SegmentGroupStyle) -> SegmentGroupStyle> = mapOf(
    SegmentGroupVariant.Default to { _, tiled -> tiled },
    SegmentGroupVariant.Underline to ::underlined,
)

internal fun defaultSegmentGroupStyle(
    theme: Theme,
    variant: SegmentGroupVariant,
    size: SegmentGroupSize,
): SegmentGroupStyle {
    val look = requireNotNull(looks[variant]) { "No default style for the segment group variant $variant." }
    val control = requireNotNull(controls[size]) { "No default style for the segment group size $size." }
    return look(theme, tiled(theme = theme, control = control(theme)))
}

private fun tiled(theme: Theme, control: ControlSize): SegmentGroupStyle {
    val colors = theme.colors
    val padding = theme.spacing(PADDING_STEPS)
    val tile = theme.radii.shape(theme.radii.md)
    return SegmentGroupStyle(
        padding = padding,
        gap = theme.spacing(GAP_STEPS),
        isStackedWhenNarrow = true,
        shape = theme.radii.shape(theme.radii.lg),
        trackColor = colors.fill.soft,
        trackBorder = Border(width = Dp.Hairline, color = Color.Transparent),
        segmentHeight = control.height - padding * 2,
        segmentPadding = control.padding,
        segmentShape = tile,
        contentGap = control.gap,
        iconSize = control.icon,
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        content = StateValue(
            default = colors.content.default,
            hovered = colors.content.strong,
            selected = colors.content.strong,
        ),
        hoverColor = colors.fill.hover,
        indicatorColor = colors.surface.raised,
        indicatorBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        indicatorShape = tile,
        indicatorThickness = Dp.Unspecified,
        indicatorLeading = theme.springOf(theme.motion.indicator.leading),
        indicatorTrailing = theme.springOf(theme.motion.indicator.trailing),
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
    )
}

private fun underlined(theme: Theme, tiled: SegmentGroupStyle): SegmentGroupStyle = tiled.copy(
    padding = Dp.Hairline,
    gap = theme.spacing(UNDERLINE_GAP_STEPS),
    shape = RectangleShape,
    trackColor = Color.Transparent,
    segmentHeight = tiled.segmentHeight + tiled.padding * 2,
    hoverColor = theme.colors.fill.soft,
    indicatorColor = theme.colors.accent.solid,
    indicatorBorder = Border(width = Dp.Hairline, color = Color.Transparent),
    indicatorShape = CircleShape,
    indicatorThickness = theme.borders.thick,
)
