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

package com.davils.kiro.ui.data.gantt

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

private const val SIDEBAR_STEPS: Float = 56f
private const val DAY_STEPS: Float = 8f
private const val MONTH_STEPS: Float = 30f
private const val QUARTER_STEPS: Float = 40f

internal fun defaultGanttStyle(theme: Theme): GanttStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val formats = theme.formats
    val texts = GanttTexts(formats)
    val hairline = Border(width = theme.borders.thin, color = colors.stroke.hairline)
    return GanttStyle(
        sidebarWidth = theme.spacing(steps = SIDEBAR_STEPS),
        sidebarTitle = DataTexts.gantt.features.text(formats),
        cellPadding = theme.spacing(steps = 2f),
        headerMinHeight = theme.sizes.sm.height,
        headerStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        headerColor = colors.content.subtle,
        captionStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.SemiBold),
        captionColor = colors.content.strong,
        rowMinHeight = theme.sizes.md.height,
        groupStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.SemiBold),
        groupColor = colors.content.subtle,
        nameStyle = theme.textStyleOf(size = scale.sm),
        nameColor = colors.content.default,
        barHeight = theme.sizes.xs.height,
        barShape = theme.radii.shape(theme.radii.sm),
        barColors = barColorsOf(theme),
        colorAnimation = theme.fadeTransition(),
        handleWidth = theme.spacing(steps = 2f),
        grid = hairline,
        divider = hairline,
        todayColor = colors.status.critical.content,
        todayWidth = theme.borders.thick,
        todayLabel = DataTexts.gantt.today.text(formats),
        markerColor = colors.stroke.strong,
        markerStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        markerContainer = colors.surface.raised,
        markerContent = colors.content.default,
        markerShape = theme.radii.shape(theme.radii.sm),
        markerPadding = theme.spacing(steps = 1f),
        dayWidth = theme.spacing(steps = DAY_STEPS),
        monthWidth = theme.spacing(steps = MONTH_STEPS),
        quarterWidth = theme.spacing(steps = QUARTER_STEPS),
        earlierLabel = DataTexts.gantt.earlier.text(formats),
        laterLabel = DataTexts.gantt.later.text(formats),
        endEarlierLabel = DataTexts.gantt.endEarlier.text(formats),
        endLaterLabel = DataTexts.gantt.endLater.text(formats),
        dayText = texts::day,
        monthText = texts::month,
        captionText = texts::caption,
        quarterText = texts::quarter,
        datesText = texts::dates,
    )
}

private fun barColorsOf(theme: Theme): StateColors {
    val accent = theme.colors.accent
    return StateColors(
        container = StateValue(default = accent.solid, hovered = accent.hover, pressed = accent.pressed),
        content = StateValue(default = accent.onSolid),
        border = StateValue(default = Color.Transparent),
        ring = StateValue(default = Color.Transparent),
    )
}
