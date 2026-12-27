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

import kotlinx.datetime.LocalDateTime

internal class DateEntryHarness(
    origin: LocalDateTime,
    options: DateTimeInputOptions = DateTimeInputOptions(granularity = DateGranularity.Day),
    private val segments: List<DateSegment> = listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day),
) {
    val changes: MutableList<LocalDateTime?> = mutableListOf()
    val frame: DateFrame = DateFrame(
        segments = segments,
        options = options,
        origin = origin,
    ) { value -> changes += value }
    val entry: DateEntry = DateEntry(frame)

    fun type(segment: DateSegment, digits: List<Int>): List<Boolean> =
        digits.map { digit -> entry.type(segment = segment, digit = digit) }

    fun write(text: String) {
        var index = 0
        text.forEach { sign ->
            val segment = segments[index]
            val digit = sign.digitToIntOrNull()
            val isDone = digit?.let { number -> entry.type(segment = segment, digit = number) } ?: entry.close(segment)
            if (isDone) index = minOf(a = index + 1, b = segments.lastIndex)
        }
        entry.leave()
    }

    private fun DateEntry.leave() {
        DateSegment.entries.forEach { segment -> focus(segment = segment, isFocused = false) }
    }
}
