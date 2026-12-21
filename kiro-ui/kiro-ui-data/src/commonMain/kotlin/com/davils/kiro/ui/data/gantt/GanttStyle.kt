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

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

/**
 * The look and the texts of a [Gantt] chart.
 *
 * @property sidebarWidth the width of the side bar with the names of the features.
 * @property sidebarTitle the title above the names of the features.
 * @property cellPadding the space between the edge of a cell of the side bar or the header and its text.
 * @property headerMinHeight the least height of a line of the header.
 * @property headerStyle the text style of the labels of the columns and of the title of the side bar.
 * @property headerColor the color of the labels of the columns and of the title of the side bar.
 * @property captionStyle the text style of the months above the days.
 * @property captionColor the color of the months above the days.
 * @property rowMinHeight the least height of a line of a feature or a group.
 * @property groupStyle the text style of the name of a group.
 * @property groupColor the color of the name of a group.
 * @property nameStyle the text style of the name of a feature.
 * @property nameColor the color of the name of a feature.
 * @property barHeight the height of a bar, which is also its least width.
 * @property barShape the shape of a bar.
 * @property barColors the colors of a bar by its state: its container, its content and its border.
 * @property colorAnimation the animation of the colors of a bar.
 * @property handleWidth the width of the handle at each end of a bar that changes its first or last day.
 * @property grid the lines between the columns; a width of zero shows none.
 * @property divider the lines between the lines of features and beside the side bar; a width of zero shows none.
 * @property todayColor the color of the line that marks today and of its label.
 * @property todayWidth the width of the line that marks today and of the lines of the markers.
 * @property todayLabel the label of the line that marks today.
 * @property markerColor the color of the line of a marker.
 * @property markerStyle the text style of the label of a marker.
 * @property markerContainer the color behind the label of a marker.
 * @property markerContent the color of the label of a marker.
 * @property markerShape the shape behind the label of a marker.
 * @property markerPadding the space between the edge of the label of a marker and its text.
 * @property dayWidth the width of a column that stands for a day, before the zoom.
 * @property monthWidth the width of a column that stands for a month, before the zoom.
 * @property quarterWidth the width of a column that stands for a quarter, before the zoom.
 * @property earlierLabel the spoken name of the action that moves a feature one day earlier.
 * @property laterLabel the spoken name of the action that moves a feature one day later.
 * @property endEarlierLabel the spoken name of the action that ends a feature one day earlier.
 * @property endLaterLabel the spoken name of the action that ends a feature one day later.
 * @property dayText the label of a column that stands for a day.
 * @property monthText the label of a column that stands for a month.
 * @property captionText the label of a month above its days.
 * @property quarterText the label of a column that stands for a quarter, counted from one.
 * @property datesText the spoken days of a feature: its first and its last day.
 * @since 1.0.0
 */
@Immutable
public class GanttStyle(
    public val sidebarWidth: Dp,
    public val sidebarTitle: String,
    public val cellPadding: Dp,
    public val headerMinHeight: Dp,
    public val headerStyle: TextStyle,
    public val headerColor: Color,
    public val captionStyle: TextStyle,
    public val captionColor: Color,
    public val rowMinHeight: Dp,
    public val groupStyle: TextStyle,
    public val groupColor: Color,
    public val nameStyle: TextStyle,
    public val nameColor: Color,
    public val barHeight: Dp,
    public val barShape: Shape,
    public val barColors: StateColors,
    public val colorAnimation: AnimationSpec<Color>,
    public val handleWidth: Dp,
    public val grid: Border,
    public val divider: Border,
    public val todayColor: Color,
    public val todayWidth: Dp,
    public val todayLabel: String,
    public val markerColor: Color,
    public val markerStyle: TextStyle,
    public val markerContainer: Color,
    public val markerContent: Color,
    public val markerShape: Shape,
    public val markerPadding: Dp,
    public val dayWidth: Dp,
    public val monthWidth: Dp,
    public val quarterWidth: Dp,
    public val earlierLabel: String,
    public val laterLabel: String,
    public val endEarlierLabel: String,
    public val endLaterLabel: String,
    public val dayText: (date: LocalDate) -> String,
    public val monthText: (month: YearMonth) -> String,
    public val captionText: (month: YearMonth) -> String,
    public val quarterText: (quarter: Int, year: Int) -> String,
    public val datesText: (start: LocalDate, end: LocalDate) -> String,
) {
    /**
     * Returns a copy of this [GanttStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        sidebarWidth: Dp = this.sidebarWidth,
        sidebarTitle: String = this.sidebarTitle,
        cellPadding: Dp = this.cellPadding,
        headerMinHeight: Dp = this.headerMinHeight,
        headerStyle: TextStyle = this.headerStyle,
        headerColor: Color = this.headerColor,
        captionStyle: TextStyle = this.captionStyle,
        captionColor: Color = this.captionColor,
        rowMinHeight: Dp = this.rowMinHeight,
        groupStyle: TextStyle = this.groupStyle,
        groupColor: Color = this.groupColor,
        nameStyle: TextStyle = this.nameStyle,
        nameColor: Color = this.nameColor,
        barHeight: Dp = this.barHeight,
        barShape: Shape = this.barShape,
        barColors: StateColors = this.barColors,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        handleWidth: Dp = this.handleWidth,
        grid: Border = this.grid,
        divider: Border = this.divider,
        todayColor: Color = this.todayColor,
        todayWidth: Dp = this.todayWidth,
        todayLabel: String = this.todayLabel,
        markerColor: Color = this.markerColor,
        markerStyle: TextStyle = this.markerStyle,
        markerContainer: Color = this.markerContainer,
        markerContent: Color = this.markerContent,
        markerShape: Shape = this.markerShape,
        markerPadding: Dp = this.markerPadding,
        dayWidth: Dp = this.dayWidth,
        monthWidth: Dp = this.monthWidth,
        quarterWidth: Dp = this.quarterWidth,
        earlierLabel: String = this.earlierLabel,
        laterLabel: String = this.laterLabel,
        endEarlierLabel: String = this.endEarlierLabel,
        endLaterLabel: String = this.endLaterLabel,
        dayText: (date: LocalDate) -> String = this.dayText,
        monthText: (month: YearMonth) -> String = this.monthText,
        captionText: (month: YearMonth) -> String = this.captionText,
        quarterText: (quarter: Int, year: Int) -> String = this.quarterText,
        datesText: (start: LocalDate, end: LocalDate) -> String = this.datesText,
    ): GanttStyle = GanttStyle(
        sidebarWidth = sidebarWidth,
        sidebarTitle = sidebarTitle,
        cellPadding = cellPadding,
        headerMinHeight = headerMinHeight,
        headerStyle = headerStyle,
        headerColor = headerColor,
        captionStyle = captionStyle,
        captionColor = captionColor,
        rowMinHeight = rowMinHeight,
        groupStyle = groupStyle,
        groupColor = groupColor,
        nameStyle = nameStyle,
        nameColor = nameColor,
        barHeight = barHeight,
        barShape = barShape,
        barColors = barColors,
        colorAnimation = colorAnimation,
        handleWidth = handleWidth,
        grid = grid,
        divider = divider,
        todayColor = todayColor,
        todayWidth = todayWidth,
        todayLabel = todayLabel,
        markerColor = markerColor,
        markerStyle = markerStyle,
        markerContainer = markerContainer,
        markerContent = markerContent,
        markerShape = markerShape,
        markerPadding = markerPadding,
        dayWidth = dayWidth,
        monthWidth = monthWidth,
        quarterWidth = quarterWidth,
        earlierLabel = earlierLabel,
        laterLabel = laterLabel,
        endEarlierLabel = endEarlierLabel,
        endLaterLabel = endLaterLabel,
        dayText = dayText,
        monthText = monthText,
        captionText = captionText,
        quarterText = quarterText,
        datesText = datesText,
    )

    override fun equals(other: Any?): Boolean = other is GanttStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "GanttStyle(" +
        "sidebarWidth=$sidebarWidth, " +
        "sidebarTitle=$sidebarTitle, " +
        "cellPadding=$cellPadding, " +
        "headerMinHeight=$headerMinHeight, " +
        "headerStyle=$headerStyle, " +
        "headerColor=$headerColor, " +
        "captionStyle=$captionStyle, " +
        "captionColor=$captionColor, " +
        "rowMinHeight=$rowMinHeight, " +
        "groupStyle=$groupStyle, " +
        "groupColor=$groupColor, " +
        "nameStyle=$nameStyle, " +
        "nameColor=$nameColor, " +
        "barHeight=$barHeight, " +
        "barShape=$barShape, " +
        "barColors=$barColors, " +
        "colorAnimation=$colorAnimation, " +
        "handleWidth=$handleWidth, " +
        "grid=$grid, " +
        "divider=$divider, " +
        "todayColor=$todayColor, " +
        "todayWidth=$todayWidth, " +
        "todayLabel=$todayLabel, " +
        "markerColor=$markerColor, " +
        "markerStyle=$markerStyle, " +
        "markerContainer=$markerContainer, " +
        "markerContent=$markerContent, " +
        "markerShape=$markerShape, " +
        "markerPadding=$markerPadding, " +
        "dayWidth=$dayWidth, " +
        "monthWidth=$monthWidth, " +
        "quarterWidth=$quarterWidth, " +
        "earlierLabel=$earlierLabel, " +
        "laterLabel=$laterLabel, " +
        "endEarlierLabel=$endEarlierLabel, " +
        "endLaterLabel=$endLaterLabel, " +
        "dayText=$dayText, " +
        "monthText=$monthText, " +
        "captionText=$captionText, " +
        "quarterText=$quarterText, " +
        "datesText=$datesText)"

    private fun values(): List<Any?> = listOf(
        sidebarWidth,
        sidebarTitle,
        cellPadding,
        headerMinHeight,
        headerStyle,
        headerColor,
        captionStyle,
        captionColor,
        rowMinHeight,
        groupStyle,
        groupColor,
        nameStyle,
        nameColor,
        barHeight,
        barShape,
        barColors,
        colorAnimation,
        handleWidth,
        grid,
        divider,
        todayColor,
        todayWidth,
        todayLabel,
        markerColor,
        markerStyle,
        markerContainer,
        markerContent,
        markerShape,
        markerPadding,
        dayWidth,
        monthWidth,
        quarterWidth,
        earlierLabel,
        laterLabel,
        endEarlierLabel,
        endLaterLabel,
        dayText,
        monthText,
        captionText,
        quarterText,
        datesText,
    )
}
