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

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.number.Grouping
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.ui.components.texts.ComponentTexts

private const val CLOCK_DIGITS: Int = 2
private const val MILLI_DIGITS: Int = 3

private val digitsByUnit: Map<TimerUnit, Int> = mapOf(
    TimerUnit.Days to 1,
    TimerUnit.Hours to CLOCK_DIGITS,
    TimerUnit.Minutes to CLOCK_DIGITS,
    TimerUnit.Seconds to CLOCK_DIGITS,
    TimerUnit.Milliseconds to MILLI_DIGITS,
)

private val labelsByUnit: Map<TimerUnit, Message> = mapOf(
    TimerUnit.Days to ComponentTexts.timer.days,
    TimerUnit.Hours to ComponentTexts.timer.hours,
    TimerUnit.Minutes to ComponentTexts.timer.minutes,
    TimerUnit.Seconds to ComponentTexts.timer.seconds,
    TimerUnit.Milliseconds to ComponentTexts.timer.milliseconds,
)

internal class TimerText(private val formats: Formats) {
    fun digits(unit: TimerUnit, value: Long): String {
        val style = NumberStyle(minimumIntegerDigits = digitsByUnit.getValue(unit), grouping = Grouping.Never)
        return formats.number(number = value, style = style)
    }

    fun label(unit: TimerUnit): String = labelsByUnit.getValue(unit).text(formats)

    fun description(values: Map<TimerUnit, Long>): String {
        val parts = values.map { (unit, value) ->
            val message = ComponentTexts.timer.part(value = formats.number(value), unit = label(unit))
            message.text(formats)
        }
        return formats.list(parts)
    }

    override fun equals(other: Any?): Boolean = other is TimerText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
