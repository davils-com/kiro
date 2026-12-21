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
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDateTime

private val origin: LocalDateTime = LocalDateTime(year = 2026, month = 12, day = 20, hour = 9, minute = 41)
private val today: LocalDateTime = december(day = 20)
private val christmas: LocalDateTime = december(day = 24)
private val yearDigits: List<Int> = listOf(2, 0, 2, 6)
private val dayDigits: List<Int> = listOf(2, 4)

private fun december(day: Int): LocalDateTime = LocalDateTime(year = 2026, month = 12, day = day, hour = 0, minute = 0)

class DateEntryTest : FunSpec({
    test("fills a part digit by digit, says when it is full and reports the date once it is whole") {
        val dates = DateEntryHarness(origin)

        dates.type(segment = DateSegment.Year, digits = yearDigits) shouldContainExactly
            listOf(false, false, false, true)
        dates.type(segment = DateSegment.Month, digits = listOf(1, 2)) shouldContainExactly listOf(false, true)
        dates.changes.shouldBeEmpty()
        dates.type(segment = DateSegment.Day, digits = dayDigits) shouldContainExactly listOf(false, true)

        dates.changes shouldContainExactly listOf(december(day = 2), christmas)
        dates.entry.value shouldBe christmas
    }

    test("starts a part over once the focus came to it again") {
        val dates = DateEntryHarness(origin)

        dates.entry.focus(segment = DateSegment.Month, isFocused = true)
        dates.type(segment = DateSegment.Month, digits = listOf(1))
        dates.entry.focus(segment = DateSegment.Month, isFocused = false)
        dates.entry.focused shouldBe null
        dates.entry.focus(segment = DateSegment.Month, isFocused = true)
        dates.type(segment = DateSegment.Month, digits = listOf(2))

        dates.entry.parts[DateSegment.Month] shouldBe 2
        dates.entry.focused shouldBe DateSegment.Month
    }

    test("reports no date after a part was emptied and tells whether there was something to empty") {
        val dates = DateEntryHarness(origin)

        dates.entry.bind(value = christmas, frame = dates.frame)
        dates.entry.clear(DateSegment.Day) shouldBe true
        dates.entry.clear(DateSegment.Day) shouldBe false

        dates.changes shouldContainExactly listOf(null)
        dates.entry.firstOpen shouldBe DateSegment.Day
    }

    test("steps a part, starts an empty one at today and puts a number inside of the range") {
        val dates = DateEntryHarness(origin)

        dates.entry.step(segment = DateSegment.Year, count = 1)
        dates.entry.step(segment = DateSegment.Month, count = 1)
        dates.entry.step(segment = DateSegment.Day, count = 1)
        dates.entry.step(segment = DateSegment.Day, count = 1)
        dates.entry.put(segment = DateSegment.Day, number = 99)

        dates.changes shouldContainExactly listOf(today, december(day = 21), december(day = 31))
    }

    test("holds no date outside of the limits and says that it refuses what is shown") {
        val limits = DateTimeInputOptions(granularity = DateGranularity.Day, min = december(day = 1), max = christmas)
        val dates = DateEntryHarness(origin = origin, options = limits)

        dates.entry.bind(value = christmas, frame = dates.frame)
        dates.entry.isRefused shouldBe false
        dates.entry.step(segment = DateSegment.Day, count = 1)
        dates.entry.isRefused shouldBe true
        dates.entry.value shouldBe null
        dates.entry.step(segment = DateSegment.Day, count = -1)
        dates.entry.step(segment = DateSegment.Month, count = -1)

        dates.changes shouldContainExactly listOf(null, christmas, null)
    }

    test("shows the value of the caller when it is not the one it holds") {
        val dates = DateEntryHarness(origin)

        dates.entry.bind(value = christmas, frame = dates.frame)
        dates.entry.parts[DateSegment.Day] shouldBe christmas.day
        dates.entry.clear(DateSegment.Month)
        dates.entry.bind(value = null, frame = dates.frame)
        dates.entry.parts[DateSegment.Day] shouldBe christmas.day
        dates.entry.bind(value = today, frame = dates.frame)

        dates.entry.parts[DateSegment.Day] shouldBe today.day
        dates.entry.firstOpen shouldBe DateSegment.Year
    }
})
