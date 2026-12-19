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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.format.HourCycle
import com.davils.kiro.translation.core.format.TimePrecision
import com.davils.kiro.translation.core.format.TimeStyle
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.number.internal.NumberSymbols
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.datetime.LocalTime

private const val HALF_DAY: Int = 12

private const val DAY: Int = 24

private const val HOUR: Int = 60

private val TWELVE: Set<Char> = setOf('h', 'K')

internal class TimeFormatter(private val data: LocaleData, private val symbols: NumberSymbols) {
    private val fields: Map<Char, (time: LocalTime, width: Int) -> String> = mapOf(
        'H' to { time, width -> digits(value = time.hour, width = width) },
        'k' to { time, width -> digits(value = time.hour.takeIf { hour -> hour > 0 } ?: DAY, width = width) },
        'h' to { time, width -> digits(value = twelfthOf(time).takeIf { it > 0 } ?: HALF_DAY, width = width) },
        'K' to { time, width -> digits(value = twelfthOf(time), width = width) },
        'm' to { time, width -> digits(value = time.minute, width = width) },
        's' to { time, width -> digits(value = time.second, width = width) },
        'a' to { time, _ -> halfOf(time) },
        'B' to { time, _ -> periodOf(time) },
    )

    fun time(time: LocalTime, style: TimeStyle): String {
        val pattern = patternOf(style)
        return pattern.write { letter, width -> fields.getValue(letter)(time, width) }
    }

    private fun patternOf(style: TimeStyle): DatePattern {
        val usual = usualOf(style.precision)
        val isUsualTwelve = usual.letters.any(TWELVE::contains)
        val isTwelve = when (style.hours) {
            HourCycle.Auto -> isUsualTwelve
            HourCycle.TwelveHours -> true
            HourCycle.TwentyFourHours -> false
        }
        val isUsual = style.precision != TimePrecision.Hour && isTwelve == isUsualTwelve
        if (isUsual) return usual
        val part = "B".takeIf { isUsualTwelve && 'B' in usual.letters }.orEmpty()
        val hour = "${part}h".takeIf { isTwelve } ?: "H"
        val skeleton = when (style.precision) {
            TimePrecision.Hour -> hour
            TimePrecision.Minute -> "${hour}m"
            TimePrecision.Second -> "${hour}ms"
        }
        return data.find("d.av.$skeleton")?.let(DatePattern::parse) ?: usual
    }

    private fun usualOf(precision: TimePrecision): DatePattern {
        val name = when (precision) {
            TimePrecision.Hour, TimePrecision.Minute -> "short"
            TimePrecision.Second -> "medium"
        }
        return DatePattern.parse(data.find("t.fmt.$name") ?: "HH:mm")
    }

    private fun twelfthOf(time: LocalTime): Int = time.hour % HALF_DAY

    private fun halfOf(time: LocalTime): String {
        val name = "am".takeIf { time.hour < HALF_DAY } ?: "pm"
        return data.find("d.per.$name").orEmpty()
    }

    private fun periodOf(time: LocalTime): String {
        val minute = time.hour * HOUR + time.minute
        val text = data.find("d.per.rules").orEmpty()
        val rules = text.split(' ').filter(String::isNotEmpty)
        val found = rules.map(DayPeriod::parse).firstOrNull { period -> period.contains(minute) }
        return found?.let { period -> data.find("d.per.${period.name}") } ?: halfOf(time)
    }

    private fun digits(value: Int, width: Int): String =
        symbols.localized(value.toString().padStart(length = width, padChar = '0'))
}
