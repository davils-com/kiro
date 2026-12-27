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

package com.davils.kiro.ui.components.numberinput

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Grouping
import com.davils.kiro.translation.core.number.NumberStyle

private const val FRACTION: String = "1.1"
private const val GROUPED: Long = 1_111_111_111L
private const val THOUSANDS: Int = 3
private const val SPACE: Char = ' '
private const val APOSTROPHE: Char = '\''
private const val RAISED_COMMA: Char = '\u2019'

private val tenDigits: LongRange = 0L..9L
private val commonMinuses: Set<Char> = setOf('-', '\u2212')

internal class NumberSigns(
    val digits: List<String>,
    val decimal: String,
    val group: String,
    val firstGroups: Int,
    val lastGroup: Int,
    val minuses: Set<Char>,
) {
    companion object {
        fun of(formats: Formats): NumberSigns {
            val written = tenDigits.map { digit -> plain(formats.number(digit)) }
            val one = written[1]
            val grouped = plain(formats.number(number = GROUPED, style = NumberStyle(grouping = Grouping.Always)))
            val separators = grouped.split(one).filter(String::isNotEmpty)
            val group = separators.firstOrNull().orEmpty()
            val runs = grouped.split(group.ifEmpty { "$SPACE" })
            val sizes = runs.drop(1).map { run -> run.length / one.length }
            val negative = plain(formats.number(-1L))
            return NumberSigns(
                digits = written,
                decimal = plain(formats.number(Decimal.of(FRACTION))).removeSurrounding(one),
                group = group,
                firstGroups = sizes.firstOrNull() ?: THOUSANDS,
                lastGroup = sizes.lastOrNull() ?: THOUSANDS,
                minuses = commonMinuses + negative.replace(oldValue = one, newValue = "").toSet(),
            )
        }

        fun plain(text: String): String {
            val shown = text.filterNot { sign -> sign.category == CharCategory.FORMAT }
            val signs = shown.map(::plainOf)
            return signs.joinToString(separator = "")
        }

        private fun plainOf(sign: Char): Char {
            val space = SPACE.takeIf { sign.isWhitespace() }
            return space ?: RAISED_COMMA.takeIf { sign == APOSTROPHE } ?: sign
        }
    }
}
