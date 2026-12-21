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

import com.davils.kiro.translation.core.format.DateLength
import com.davils.kiro.translation.core.format.DateStyle
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.format.TimePrecision
import com.davils.kiro.translation.core.format.TimeStyle
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.UtcOffset

internal class RelativeTimeText(private val formats: Formats) {
    fun date(date: LocalDate): String = formats.date(date = date, style = DateStyle(length = DateLength.Medium))

    fun time(time: LocalTime): String = formats.time(time = time, style = TimeStyle(precision = TimePrecision.Second))

    fun offset(offset: UtcOffset): String = formats.offset(offset)

    override fun equals(other: Any?): Boolean = other is RelativeTimeText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
