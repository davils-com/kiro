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

package com.davils.kiro.ui.components.minicalendar

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.calendar.CalendarFormatter
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the texts and the date format of a [MiniCalendar].
 *
 * @property gap the space between two days and between the days and the buttons.
 * @property dayWidth the width of a day, which grows with the text.
 * @property dayHeight the minimum height of a day, which grows with the text.
 * @property dayShape the shape of a day.
 * @property labelGap the space between the weekday and the number of a day.
 * @property weekdayStyle the text style of the weekday of a day.
 * @property weekdayColor the color of the weekday of a day that is not selected.
 * @property selectedWeekdayColor the color of the weekday of the selected day.
 * @property numberStyle the text style of the number of a day.
 * @property day the colors of a day that is not selected, by its state.
 * @property selected the colors of the selected day, by its state.
 * @property todayBorder the border that marks the current day.
 * @property ringWidth the width of the focus ring of a day.
 * @property navButton the look of the buttons to the earlier and the later days.
 * @property previousIcon the icon of the button to the earlier days.
 * @property nextIcon the icon of the button to the later days.
 * @property colorAnimation the animation of the colors between two states.
 * @property disabledAlpha the opacity of a day that cannot be selected.
 * @property formatter writes the weekday, the number and the spoken date of a day.
 * @property previousLabel the spoken label of the button to the earlier days.
 * @property nextLabel the spoken label of the button to the later days.
 * @property todayLabel the spoken mark of the current day, said after its date.
 * @since 1.0.0
 */
@Immutable
public class MiniCalendarStyle(
    public val gap: Dp,
    public val dayWidth: Dp,
    public val dayHeight: Dp,
    public val dayShape: Shape,
    public val labelGap: Dp,
    public val weekdayStyle: TextStyle,
    public val weekdayColor: Color,
    public val selectedWeekdayColor: Color,
    public val numberStyle: TextStyle,
    public val day: StateColors,
    public val selected: StateColors,
    public val todayBorder: Border,
    public val ringWidth: Dp,
    public val navButton: ButtonStyle,
    public val previousIcon: IconGraphic,
    public val nextIcon: IconGraphic,
    public val colorAnimation: AnimationSpec<Color>,
    public val disabledAlpha: Float,
    public val formatter: CalendarFormatter,
    public val previousLabel: String,
    public val nextLabel: String,
    public val todayLabel: String,
) {
    /**
     * Returns a copy of this [MiniCalendarStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        dayWidth: Dp = this.dayWidth,
        dayHeight: Dp = this.dayHeight,
        dayShape: Shape = this.dayShape,
        labelGap: Dp = this.labelGap,
        weekdayStyle: TextStyle = this.weekdayStyle,
        weekdayColor: Color = this.weekdayColor,
        selectedWeekdayColor: Color = this.selectedWeekdayColor,
        numberStyle: TextStyle = this.numberStyle,
        day: StateColors = this.day,
        selected: StateColors = this.selected,
        todayBorder: Border = this.todayBorder,
        ringWidth: Dp = this.ringWidth,
        navButton: ButtonStyle = this.navButton,
        previousIcon: IconGraphic = this.previousIcon,
        nextIcon: IconGraphic = this.nextIcon,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        disabledAlpha: Float = this.disabledAlpha,
        formatter: CalendarFormatter = this.formatter,
        previousLabel: String = this.previousLabel,
        nextLabel: String = this.nextLabel,
        todayLabel: String = this.todayLabel,
    ): MiniCalendarStyle = MiniCalendarStyle(
        gap = gap,
        dayWidth = dayWidth,
        dayHeight = dayHeight,
        dayShape = dayShape,
        labelGap = labelGap,
        weekdayStyle = weekdayStyle,
        weekdayColor = weekdayColor,
        selectedWeekdayColor = selectedWeekdayColor,
        numberStyle = numberStyle,
        day = day,
        selected = selected,
        todayBorder = todayBorder,
        ringWidth = ringWidth,
        navButton = navButton,
        previousIcon = previousIcon,
        nextIcon = nextIcon,
        colorAnimation = colorAnimation,
        disabledAlpha = disabledAlpha,
        formatter = formatter,
        previousLabel = previousLabel,
        nextLabel = nextLabel,
        todayLabel = todayLabel,
    )

    override fun equals(other: Any?): Boolean = other is MiniCalendarStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MiniCalendarStyle(" +
        "gap=$gap, " +
        "dayWidth=$dayWidth, " +
        "dayHeight=$dayHeight, " +
        "dayShape=$dayShape, " +
        "labelGap=$labelGap, " +
        "weekdayStyle=$weekdayStyle, " +
        "weekdayColor=$weekdayColor, " +
        "selectedWeekdayColor=$selectedWeekdayColor, " +
        "numberStyle=$numberStyle, " +
        "day=$day, " +
        "selected=$selected, " +
        "todayBorder=$todayBorder, " +
        "ringWidth=$ringWidth, " +
        "navButton=$navButton, " +
        "previousIcon=$previousIcon, " +
        "nextIcon=$nextIcon, " +
        "colorAnimation=$colorAnimation, " +
        "disabledAlpha=$disabledAlpha, " +
        "formatter=$formatter, " +
        "previousLabel=$previousLabel, " +
        "nextLabel=$nextLabel, " +
        "todayLabel=$todayLabel)"

    private fun values(): List<Any?> = listOf(
        gap,
        dayWidth,
        dayHeight,
        dayShape,
        labelGap,
        weekdayStyle,
        weekdayColor,
        selectedWeekdayColor,
        numberStyle,
        day,
        selected,
        todayBorder,
        ringWidth,
        navButton,
        previousIcon,
        nextIcon,
        colorAnimation,
        disabledAlpha,
        formatter,
        previousLabel,
        nextLabel,
        todayLabel,
    )
}
