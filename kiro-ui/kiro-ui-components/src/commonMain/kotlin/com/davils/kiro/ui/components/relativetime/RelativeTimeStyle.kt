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

package com.davils.kiro.ui.components.relativetime

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.UtcOffset

/**
 * The look and the formats of a [RelativeTime].
 *
 * @property rowGap the space above and below the divider between two rows.
 * @property gap the space between the texts at the start of a row and its time.
 * @property textGap the space between the label of a zone and its date, and between its time and its offset.
 * @property divider the line between two rows; a width of zero draws none.
 * @property labelStyle the text style of the label of a zone.
 * @property labelColor the color of the label of a zone.
 * @property dateStyle the text style of the date and of the offset.
 * @property dateColor the color of the date and of the offset.
 * @property timeStyle the text style of the time.
 * @property timeColor the color of the time.
 * @property dateText writes the date of a zone.
 * @property timeText writes the time of a zone.
 * @property offsetText writes the offset of a zone from UTC, shown below its time.
 * @since 1.0.0
 */
@Immutable
public class RelativeTimeStyle(
    public val rowGap: Dp,
    public val gap: Dp,
    public val textGap: Dp,
    public val divider: Border,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val dateStyle: TextStyle,
    public val dateColor: Color,
    public val timeStyle: TextStyle,
    public val timeColor: Color,
    public val dateText: (date: LocalDate) -> String,
    public val timeText: (time: LocalTime) -> String,
    public val offsetText: (offset: UtcOffset) -> String,
) {
    /**
     * Returns a copy of this [RelativeTimeStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        rowGap: Dp = this.rowGap,
        gap: Dp = this.gap,
        textGap: Dp = this.textGap,
        divider: Border = this.divider,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        dateStyle: TextStyle = this.dateStyle,
        dateColor: Color = this.dateColor,
        timeStyle: TextStyle = this.timeStyle,
        timeColor: Color = this.timeColor,
        dateText: (date: LocalDate) -> String = this.dateText,
        timeText: (time: LocalTime) -> String = this.timeText,
        offsetText: (offset: UtcOffset) -> String = this.offsetText,
    ): RelativeTimeStyle = RelativeTimeStyle(
        rowGap = rowGap,
        gap = gap,
        textGap = textGap,
        divider = divider,
        labelStyle = labelStyle,
        labelColor = labelColor,
        dateStyle = dateStyle,
        dateColor = dateColor,
        timeStyle = timeStyle,
        timeColor = timeColor,
        dateText = dateText,
        timeText = timeText,
        offsetText = offsetText,
    )

    override fun equals(other: Any?): Boolean = other is RelativeTimeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "RelativeTimeStyle(" +
        "rowGap=$rowGap, " +
        "gap=$gap, " +
        "textGap=$textGap, " +
        "divider=$divider, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "dateStyle=$dateStyle, " +
        "dateColor=$dateColor, " +
        "timeStyle=$timeStyle, " +
        "timeColor=$timeColor, " +
        "dateText=$dateText, " +
        "timeText=$timeText, " +
        "offsetText=$offsetText)"

    private fun values(): List<Any?> = listOf(
        rowGap,
        gap,
        textGap,
        divider,
        labelStyle,
        labelColor,
        dateStyle,
        dateColor,
        timeStyle,
        timeColor,
        dateText,
        timeText,
        offsetText,
    )
}
