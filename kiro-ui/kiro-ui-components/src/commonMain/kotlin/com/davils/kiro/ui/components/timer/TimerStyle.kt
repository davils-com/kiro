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

package com.davils.kiro.ui.components.timer

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * The look and the texts of a [Timer].
 *
 * @property gap the space between two units.
 * @property labelGap the space between the number of a unit and its label.
 * @property alignment how the number and the label of a unit are aligned with each other.
 * @property valueStyle the text style of the numbers.
 * @property valueColor the color of the numbers.
 * @property labelStyle the text style of the labels.
 * @property labelColor the color of the labels.
 * @property digits writes the number of a unit, filled with zeros to its usual length.
 * @property label the label below the number of a unit.
 * @property description the spoken text of the time, from the number of every unit that is shown.
 * @property completeText the text a screen reader says once when a countdown reaches zero.
 * @since 1.0.0
 */
@Immutable
public class TimerStyle(
    public val gap: Dp,
    public val labelGap: Dp,
    public val alignment: Alignment.Horizontal,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val digits: (unit: TimerUnit, value: Long) -> String,
    public val label: (unit: TimerUnit) -> String,
    public val description: (values: Map<TimerUnit, Long>) -> String,
    public val completeText: String,
) {
    /**
     * Returns a copy of this [TimerStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        labelGap: Dp = this.labelGap,
        alignment: Alignment.Horizontal = this.alignment,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        digits: (unit: TimerUnit, value: Long) -> String = this.digits,
        label: (unit: TimerUnit) -> String = this.label,
        description: (values: Map<TimerUnit, Long>) -> String = this.description,
        completeText: String = this.completeText,
    ): TimerStyle = TimerStyle(
        gap = gap,
        labelGap = labelGap,
        alignment = alignment,
        valueStyle = valueStyle,
        valueColor = valueColor,
        labelStyle = labelStyle,
        labelColor = labelColor,
        digits = digits,
        label = label,
        description = description,
        completeText = completeText,
    )

    override fun equals(other: Any?): Boolean = other is TimerStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TimerStyle(" +
        "gap=$gap, " +
        "labelGap=$labelGap, " +
        "alignment=$alignment, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "digits=$digits, " +
        "label=$label, " +
        "description=$description, " +
        "completeText=$completeText)"

    private fun values(): List<Any?> = listOf(
        gap,
        labelGap,
        alignment,
        valueStyle,
        valueColor,
        labelStyle,
        labelColor,
        digits,
        label,
        description,
        completeText,
    )
}
