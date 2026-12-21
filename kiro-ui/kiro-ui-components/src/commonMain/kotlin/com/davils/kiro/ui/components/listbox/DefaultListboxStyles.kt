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

package com.davils.kiro.ui.components.listbox

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlSize
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide

private const val PADDING_STEPS: Float = 1f
private const val GAP_STEPS: Float = 0.5f
private const val GROUP_GAP_STEPS: Float = 2f
private const val VERTICAL_STEPS: Float = 1.5f
private const val TYPEAHEAD_PERIODS: Int = 2

private val controls: Map<ListboxSize, (Theme) -> ControlSize> = mapOf(
    ListboxSize.Default to { theme -> theme.sizes.md },
    ListboxSize.Sm to { theme -> theme.sizes.sm },
)

internal fun defaultListboxStyle(theme: Theme, size: ListboxSize): ListboxStyle {
    val sized = requireNotNull(controls[size]) { "No default style for the listbox size $size." }
    val control = sized(theme)
    val colors = theme.colors
    val scale = theme.typography.scale
    return ListboxStyle(
        shape = theme.radii.shape(theme.radii.lg),
        containerColor = colors.surface.canvas,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = PADDING_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        groupGap = theme.spacing(steps = GROUP_GAP_STEPS),
        groupLabelStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        groupLabelColor = colors.content.subtle,
        optionHeight = control.height,
        optionPadding = control.padding,
        optionVerticalPadding = theme.spacing(steps = VERTICAL_STEPS),
        optionShape = theme.radii.shape(theme.radii.md),
        optionColor = StateValue(
            default = Color.Transparent,
            hovered = colors.fill.hover,
            pressed = colors.fill.pressed,
            selected = colors.fill.soft,
        ),
        contentColor = StateValue(
            default = colors.content.default,
            hovered = colors.content.strong,
            selected = colors.content.strong,
        ),
        contentGap = control.gap,
        iconSize = control.icon,
        textStyle = theme.textStyleOf(size = scale.sm),
        descriptionStyle = theme.textStyleOf(size = scale.xs),
        descriptionColor = colors.content.subtle,
        shortcutStyle = theme.textStyleOf(size = scale.xs, family = theme.typography.families.mono),
        shortcutColor = colors.content.subtle,
        indicatorIcon = Lucide.Check,
        indicatorColor = colors.content.strong,
        outline = Border(width = theme.borders.thick, color = colors.stroke.focus),
        emptyText = ComponentTexts.listbox.empty.text(theme.formats),
        emptyStyle = theme.textStyleOf(size = scale.sm),
        emptyColor = colors.content.subtle,
        typeaheadReset = theme.motion.durations.long * TYPEAHEAD_PERIODS,
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
    )
}
