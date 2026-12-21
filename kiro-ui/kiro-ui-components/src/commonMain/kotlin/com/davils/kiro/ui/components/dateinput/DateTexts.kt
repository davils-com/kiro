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

package com.davils.kiro.ui.components.dateinput

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal class DateTexts(private val formats: Formats) {
    fun label(segment: DateSegment): String = when (segment) {
        DateSegment.Day -> ComponentTexts.dateInput.day.text(formats)
        DateSegment.Month -> ComponentTexts.dateInput.month.text(formats)
        DateSegment.Year -> ComponentTexts.dateInput.year.text(formats)
        DateSegment.Hour -> ComponentTexts.dateInput.hour.text(formats)
        DateSegment.Minute -> ComponentTexts.dateInput.minute.text(formats)
    }

    fun placeholder(segment: DateSegment): String = when (segment) {
        DateSegment.Day -> ComponentTexts.dateInput.dayPlaceholder.text(formats)
        DateSegment.Month -> ComponentTexts.dateInput.monthPlaceholder.text(formats)
        DateSegment.Year -> ComponentTexts.dateInput.yearPlaceholder.text(formats)
        DateSegment.Hour -> ComponentTexts.dateInput.hourPlaceholder.text(formats)
        DateSegment.Minute -> ComponentTexts.dateInput.minutePlaceholder.text(formats)
    }

    override fun equals(other: Any?): Boolean = other is DateTexts && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
