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

import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.number.internal.NumberSymbols
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.datetime.UtcOffset
import kotlin.math.absoluteValue

private const val SECONDS: Int = 60

private const val MINUTES: Int = 60

private const val TWO_DIGITS: Int = 2

internal class OffsetFormatter(private val data: LocaleData, private val symbols: NumberSymbols) {
    fun offset(offset: UtcOffset): String {
        val pattern = data.find("z.gmt") ?: "GMT{0}"
        val total = offset.totalSeconds
        if (total == 0) return Placeholders.fill(pattern = pattern, value = "")
        val patterns = (data.find("z.hour") ?: "+HH:mm;-HH:mm").split(';')
        val side = patterns.first().takeIf { total > 0 } ?: patterns.last()
        val minutes = total.absoluteValue / SECONDS
        val text = hoursOf(pattern = side, hours = minutes / MINUTES, minutes = minutes % MINUTES)
        return Placeholders.fill(pattern = pattern, value = text)
    }

    private fun hoursOf(pattern: String, hours: Int, minutes: Int): String {
        val start = pattern.substringBefore('H')
        val separator = pattern.substringAfterLast('H').substringBefore('m')
        val rest = separator + symbols.localized(minutes.toString().padStart(TWO_DIGITS, '0'))
        return start + symbols.localized(hours.toString()) + rest.takeIf { minutes != 0 }.orEmpty()
    }
}
