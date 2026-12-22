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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDateTime

private const val YEAR: Int = 2026
private const val MONTH: Int = 12
private const val LATE: Int = 28
private const val LIMIT: Int = 24

private fun day(number: Int): LocalDateTime =
    LocalDateTime(year = YEAR, month = MONTH, day = number, hour = 0, minute = 0)

private fun frame(max: LocalDateTime?, onValueChange: (LocalDateTime?) -> Unit = {}): DateFrame = DateFrame(
    segments = listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day),
    options = DateTimeInputOptions(max = max),
    origin = day(1),
    onValueChange = onValueChange,
)

class DateEntryBindingTest : FunSpec({
    test("keeps an edit of a value outside of the limits until it is inside") {
        val told = mutableListOf<LocalDateTime?>()
        val frame = frame(max = day(LIMIT)) { value -> told += value }
        val entry = DateEntry(frame)
        entry.bind(value = day(LIMIT + 2), frame = frame)

        entry.step(segment = DateSegment.Day, count = -1)
        entry.bind(value = day(LIMIT + 2), frame = frame)
        entry.parts[DateSegment.Day] shouldBe LIMIT + 1
        entry.step(segment = DateSegment.Day, count = -1)

        told shouldContainExactly listOf(day(LIMIT))
    }

    test("goes back to the value of a caller that refuses a change") {
        val frame = frame(max = null)
        val entry = DateEntry(frame)
        entry.bind(value = day(LIMIT), frame = frame)

        entry.step(segment = DateSegment.Day, count = 1)
        entry.bind(value = day(LIMIT), frame = frame)

        entry.parts[DateSegment.Day] shouldBe LIMIT
    }

    test("empties itself when the limits open for a value the caller does not hold") {
        val narrow = frame(max = day(LIMIT))
        val entry = DateEntry(narrow)
        entry.bind(value = null, frame = narrow)
        entry.put(segment = DateSegment.Year, number = YEAR)
        entry.put(segment = DateSegment.Month, number = MONTH)
        entry.put(segment = DateSegment.Day, number = LATE)

        entry.bind(value = null, frame = frame(max = null))

        entry.parts[DateSegment.Day] shouldBe null
    }
})
