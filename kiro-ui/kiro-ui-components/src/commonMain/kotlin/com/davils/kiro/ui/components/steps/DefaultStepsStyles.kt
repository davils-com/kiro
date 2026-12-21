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

package com.davils.kiro.ui.components.steps

import androidx.compose.foundation.shape.CircleShape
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
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.TextSize
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide

private const val GAP_STEPS: Float = 2f
private const val TRIGGER_PADDING_STEPS: Float = 1f
private const val SEPARATOR_LENGTH_STEPS: Float = 6f
private const val SEPARATOR_GAP_STEPS: Float = 1f
private const val CONTENT_GAP_STEPS: Float = 4f

private val controls: Map<StepsSize, (Theme) -> ControlSize> = mapOf(
    StepsSize.Default to { theme -> theme.sizes.sm },
    StepsSize.Sm to { theme -> theme.sizes.xs },
)

private val titles: Map<StepsSize, (Theme) -> TextSize> = mapOf(
    StepsSize.Default to { theme -> theme.typography.scale.sm },
    StepsSize.Sm to { theme -> theme.typography.scale.xs },
)

internal fun defaultStepsStyle(theme: Theme, size: StepsSize): StepsStyle {
    val sized = requireNotNull(controls[size]) { "No default style for the steps size $size." }
    val title = requireNotNull(titles[size]) { "No default style for the steps size $size." }
    val control = sized(theme)
    val colors = theme.colors
    val text = StepsText(theme.formats)
    return StepsStyle(
        indicatorSize = control.height,
        indicatorShape = CircleShape,
        indicatorBorder = theme.borders.thin,
        indicatorTextStyle = theme.textStyleOf(
            size = theme.typography.scale.xs,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.none,
        ),
        iconSize = control.icon,
        completedIcon = Lucide.Check,
        completed = completedColors(theme),
        current = indicatorColors(
            container = StateValue(default = colors.accent.soft),
            content = colors.accent.content,
            border = colors.accent.solid,
        ),
        upcoming = indicatorColors(
            container = StateValue(default = Color.Transparent),
            content = colors.content.subtle,
            border = colors.stroke.strong,
        ),
        gap = theme.spacing(steps = GAP_STEPS),
        titleStyle = theme.textStyleOf(size = title(theme), weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        upcomingTitleColor = colors.content.subtle,
        descriptionStyle = theme.textStyleOf(size = theme.typography.scale.xs),
        descriptionColor = colors.content.subtle,
        triggerShape = theme.radii.shape(theme.radii.md),
        triggerPadding = theme.spacing(steps = TRIGGER_PADDING_STEPS),
        hoverColor = colors.fill.hover,
        outline = Border(width = theme.borders.thick, color = colors.stroke.focus),
        separatorThickness = theme.borders.thin,
        separatorLength = theme.spacing(steps = SEPARATOR_LENGTH_STEPS),
        separatorGap = theme.spacing(steps = SEPARATOR_GAP_STEPS),
        separatorColor = colors.stroke.default,
        completedSeparatorColor = colors.accent.solid,
        contentGap = theme.spacing(steps = CONTENT_GAP_STEPS),
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
        number = text::number,
        positionLabel = text::position,
        completedLabel = ComponentTexts.steps.completed.text(theme.formats),
        currentLabel = ComponentTexts.steps.current.text(theme.formats),
        upcomingLabel = ComponentTexts.steps.upcoming.text(theme.formats),
    )
}

private fun completedColors(theme: Theme): StateColors = indicatorColors(
    container = StateValue(
        default = theme.colors.accent.solid,
        hovered = theme.colors.accent.hover,
        pressed = theme.colors.accent.pressed,
    ),
    content = theme.colors.accent.onSolid,
    border = Color.Transparent,
)

private fun indicatorColors(container: StateValue<Color>, content: Color, border: Color): StateColors = StateColors(
    container = container,
    content = StateValue(default = content),
    border = StateValue(default = border),
    ring = StateValue(default = Color.Transparent),
)
