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

package com.davils.kiro.ui.components.dock

import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.motion.springOf
import com.davils.kiro.ui.components.tooltip.TooltipStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

private const val PADDING_STEPS: Float = 2f
private const val GAP_STEPS: Float = 2f
private const val ICON_FRACTION: Float = 0.5f
private const val MAGNIFICATION: Float = 1.5f
private const val REACH_ITEMS: Int = 3
private const val INDICATOR_STEPS: Float = 1f
private const val INDICATOR_GAP_STEPS: Float = 0.5f
private const val LABEL_STEPS: Float = 2f

internal fun defaultDockStyle(theme: Theme): DockStyle {
    val colors = theme.colors
    val control = theme.sizes.lg
    val tooltips = theme.components.resolve(TooltipStyleKey, theme)
    return DockStyle(
        padding = theme.spacing(steps = PADDING_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        shape = theme.radii.shape(theme.radii.xl2),
        containerColor = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        itemSize = control.height,
        itemShape = theme.radii.shape(theme.radii.lg),
        itemColors = StateValue(default = colors.fill.soft, hovered = colors.fill.hover, pressed = colors.fill.pressed),
        contentColor = colors.content.strong,
        iconSize = control.height * ICON_FRACTION,
        magnification = MAGNIFICATION,
        reach = control.height * REACH_ITEMS,
        curve = theme.motion.easings.standard,
        sizeAnimation = theme.springOf(theme.motion.springs.spatial),
        indicatorSize = theme.spacing(steps = INDICATOR_STEPS),
        indicatorGap = theme.spacing(steps = INDICATOR_GAP_STEPS),
        indicatorColor = colors.content.default,
        separatorColor = colors.stroke.default,
        separatorThickness = theme.borders.thin,
        labelOffset = theme.spacing(steps = LABEL_STEPS),
        label = tooltips.resolve(theme),
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
    )
}
