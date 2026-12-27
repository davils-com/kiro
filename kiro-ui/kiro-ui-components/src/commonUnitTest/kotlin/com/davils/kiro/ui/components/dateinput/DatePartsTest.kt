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
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDateTime

private val date: List<DateSegment> = listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day)
private val origin: LocalDateTime = LocalDateTime(year = 2026, month = 12, day = 20, hour = 9, minute = 41)

private fun partsOf(year: Int?, month: Int?, day: Int?): DateParts {
    val values = listOf(DateSegment.Year to year, DateSegment.Month to month, DateSegment.Day to day)
    return values.fold(DateParts()) { parts, (segment, value) ->
        parts.with(segment = segment, value = value)
    }
}

private fun DateParts.after(segment: DateSegment, count: Int): Int? =
    stepped(segment = segment, count = count, origin = origin)[segment]

class DatePartsTest : FunSpec({
    test("holds no value until every part is filled") {
        partsOf(year = 2026, month = 12, day = null).value(date) shouldBe null
        partsOf(year = 2026, month = null, day = 24).isComplete(date) shouldBe false
        partsOf(year = 202, month = 12, day = 24).value(date) shouldBe null

        val whole = partsOf(year = 2026, month = 12, day = 24)

        whole.isComplete(date) shouldBe true
        whole.value(date) shouldBe LocalDateTime(year = 2026, month = 12, day = 24, hour = 0, minute = 0)
    }

    test("reads the parts of a moment and writes them back") {
        val parts = DateParts.of(value = origin, segments = DateSegment.entries)

        parts[DateSegment.Hour].shouldBe(expected = 9)
        parts[DateSegment.Minute].shouldBe(expected = 41)
        parts.value(DateSegment.entries) shouldBe origin
        DateParts.of(value = null, segments = date) shouldBe DateParts()
    }

    test("steps a part and starts over at the end of its range") {
        val parts = partsOf(year = 2026, month = 12, day = 31)
        val last = partsOf(year = 9999, month = 1, day = 1)

        parts.after(segment = DateSegment.Day, count = 1) shouldBe 1
        parts.after(segment = DateSegment.Month, count = 1) shouldBe 1
        parts.after(segment = DateSegment.Month, count = -1).shouldBe(expected = 11)
        parts.after(segment = DateSegment.Year, count = 1).shouldBe(expected = 2027)
        last.after(segment = DateSegment.Year, count = 1).shouldBe(expected = 9999)
    }

    test("starts an empty part at the part of the current moment") {
        val parts = DateParts()

        parts.after(segment = DateSegment.Year, count = 1).shouldBe(expected = 2026)
        parts.after(segment = DateSegment.Day, count = -1).shouldBe(expected = 20)
        parts.after(segment = DateSegment.Minute, count = 1).shouldBe(expected = 41)
    }

    test("keeps the day inside of its month and knows leap years") {
        val february = partsOf(year = 2026, month = 2, day = null)
        val leap = partsOf(year = 2028, month = 2, day = null)
        val january = partsOf(year = 2026, month = 1, day = 31)
        val april = january.put(segment = DateSegment.Month, value = 4)
        val typed = january.with(segment = DateSegment.Month, value = 4)

        february.rangeOf(DateSegment.Day) shouldBe IntRange(start = 1, endInclusive = 28)
        leap.rangeOf(DateSegment.Day).last.shouldBe(expected = 29)
        april[DateSegment.Day].shouldBe(expected = 30)
        typed[DateSegment.Day].shouldBe(expected = 31)
        typed.value(date) shouldBe null
        typed.after(segment = DateSegment.Day, count = -1).shouldBe(expected = 29)
        february.typingRangeOf(DateSegment.Day) shouldBe IntRange(start = 1, endInclusive = 31)
        february.typingRangeOf(DateSegment.Month) shouldBe IntRange(start = 1, endInclusive = 12)
    }

    test("holds no date with a month that does not exist") {
        val parts = partsOf(year = 2026, month = 13, day = 31)

        parts.value(date) shouldBe null
        parts.rangeOf(DateSegment.Day).last.shouldBe(expected = 31)
        parts.after(segment = DateSegment.Month, count = -1).shouldBe(expected = 11)
    }

    test("empties a part and limits hours and minutes") {
        val parts = partsOf(year = 2026, month = 12, day = 24)

        parts.with(segment = DateSegment.Day, value = null)[DateSegment.Day] shouldBe null
        parts.rangeOf(DateSegment.Hour) shouldBe IntRange(start = 0, endInclusive = 23)
        parts.rangeOf(DateSegment.Minute) shouldBe IntRange(start = 0, endInclusive = 59)
        parts.rangeOf(DateSegment.Year) shouldBe IntRange(start = 1, endInclusive = 9999)
    }
})
