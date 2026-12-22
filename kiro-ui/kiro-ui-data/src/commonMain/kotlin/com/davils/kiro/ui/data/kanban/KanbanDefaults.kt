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

package com.davils.kiro.ui.data.kanban

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.fadeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.data.texts.DataTexts

private const val COLUMN_STEPS: Float = 72f
private const val COLUMN_HEIGHT_STEPS: Float = 24f

internal fun defaultKanbanStyle(theme: Theme): KanbanStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val formats = theme.formats
    val texts = KanbanTexts(formats)
    return KanbanStyle(
        gap = theme.spacing(steps = 3f),
        columnWidth = theme.spacing(steps = COLUMN_STEPS),
        columnMinHeight = theme.spacing(steps = COLUMN_HEIGHT_STEPS),
        columnPadding = theme.spacing(steps = 2f),
        columnShape = theme.radii.shape(theme.radii.lg),
        columnContainer = colors.surface.sunken,
        columnBorder = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        headerStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.SemiBold),
        headerColor = colors.content.strong,
        countStyle = theme.textStyleOf(size = scale.xs, family = theme.typography.families.mono),
        countColor = colors.content.subtle,
        headerGap = theme.spacing(steps = 2f),
        cardGap = theme.spacing(steps = 2f),
        cardPadding = theme.spacing(steps = 3f),
        cardShape = theme.radii.shape(theme.radii.md),
        cardColors = cardColorsOf(theme),
        cardBorderWidth = theme.borders.thin,
        colorAnimation = theme.fadeTransition(),
        pickedBorder = Border(width = theme.borders.thick, color = colors.accent.solid),
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.default,
        descriptionStyle = theme.textStyleOf(size = scale.xs),
        descriptionColor = colors.content.subtle,
        contentGap = theme.spacing(steps = 1f),
        markerColor = colors.accent.solid,
        markerWidth = theme.borders.thick,
        emptyStyle = theme.textStyleOf(size = scale.xs),
        emptyColor = colors.content.subtle,
        emptyText = DataTexts.kanban.empty.text(formats),
        moveUpLabel = DataTexts.kanban.moveUp.text(formats),
        moveDownLabel = DataTexts.kanban.moveDown.text(formats),
        movePreviousLabel = DataTexts.kanban.movePrevious.text(formats),
        moveNextLabel = DataTexts.kanban.moveNext.text(formats),
        countText = texts::count,
        positionText = texts::position,
        pickedText = texts::picked,
        droppedText = texts::dropped,
        cancelledText = texts::cancelled,
    )
}

private fun cardColorsOf(theme: Theme): StateColors {
    val colors = theme.colors
    return StateColors(
        container = StateValue(default = colors.surface.raised),
        content = StateValue(default = colors.content.default),
        border = StateValue(
            default = colors.stroke.default,
            hovered = colors.stroke.strong,
            pressed = colors.stroke.strong,
        ),
        ring = StateValue(default = Color.Transparent),
    )
}
