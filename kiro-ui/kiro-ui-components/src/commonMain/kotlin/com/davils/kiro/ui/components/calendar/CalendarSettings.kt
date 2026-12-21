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

package com.davils.kiro.ui.components.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.translation.LocalFormats
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

internal data class CalendarSettings(
    val firstDayOfWeek: DayOfWeek,
    val isOutsideDayShown: Boolean,
    val isWeekNumberShown: Boolean,
    val isDisabled: (LocalDate) -> Boolean,
    val formatter: CalendarFormatter,
)

@Composable
@ReadOnlyComposable
internal fun CalendarOptions.settled(): CalendarSettings {
    val formats = LocalFormats.current
    return CalendarSettings(
        firstDayOfWeek = firstDayOfWeek ?: formats.firstDayOfWeekOrNull() ?: DayOfWeek.SUNDAY,
        isOutsideDayShown = isOutsideDayShown,
        isWeekNumberShown = isWeekNumberShown,
        isDisabled = isDisabled,
        formatter = formatter ?: formatterOf(formats),
    )
}

private fun Formats.firstDayOfWeekOrNull(): DayOfWeek? = firstDayOfWeek.takeUnless { language == Language.Root }

internal fun formatterOf(formats: Formats): CalendarFormatter {
    if (formats.language != Language.Root) return LocalizedCalendarFormatter(formats)
    return EnglishCalendarFormatter(
        previous = ComponentTexts.calendar.previousMonth.text(formats),
        next = ComponentTexts.calendar.nextMonth.text(formats),
    )
}
