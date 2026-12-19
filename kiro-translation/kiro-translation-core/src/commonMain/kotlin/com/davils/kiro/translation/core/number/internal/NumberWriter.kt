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

package com.davils.kiro.translation.core.number.internal

import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Grouping
import com.davils.kiro.translation.core.number.NumberStyle

private const val TWO_GROUPED: Int = 2

internal class NumberWriter(
    private val symbols: NumberSymbols,
    private val decimal: String,
    private val group: String,
) {
    fun write(number: Decimal, style: NumberStyle, pattern: NumberPattern): String {
        val padded = number.integerDigits.padStart(length = style.minimumIntegerDigits, padChar = '0')
        val integer = grouped(digits = padded, grouping = style.grouping, pattern = pattern)
        val fraction = number.fractionDigits.ifEmpty { null }?.let { digits -> decimal + symbols.localized(digits) }
        return integer + fraction.orEmpty()
    }

    private fun grouped(digits: String, grouping: Grouping, pattern: NumberPattern): String {
        val minimum = when (grouping) {
            Grouping.Auto -> symbols.minimumGroup
            Grouping.Always -> 1
            Grouping.Min2 -> maxOf(a = TWO_GROUPED, b = symbols.minimumGroup)
            Grouping.Never -> digits.length
        }
        if (digits.length < pattern.primaryGroup + minimum) return symbols.localized(digits)
        val last = digits.takeLast(pattern.primaryGroup)
        val mirrored = digits.dropLast(pattern.primaryGroup).reversed()
        val head = mirrored.chunked(pattern.secondaryGroup).map(String::reversed)
        val groups = head.reversed() + last
        return groups.joinToString(group) { group -> symbols.localized(group) }
    }
}
