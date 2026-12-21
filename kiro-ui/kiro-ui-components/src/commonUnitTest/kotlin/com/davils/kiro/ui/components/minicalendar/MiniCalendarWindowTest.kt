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

package com.davils.kiro.ui.components.minicalendar

import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate

private const val DAYS: Int = 5

class MiniCalendarWindowTest : FunSpec({
    val start = LocalDate(year = 2026, month = 3, day = 9)
    val last = LocalDate(year = 2026, month = 3, day = 13)
    val open = MiniCalendarWindow(start = start, days = DAYS, min = null, max = null)
    val bounded = MiniCalendarWindow(
        start = start,
        days = DAYS,
        min = LocalDate(year = 2026, month = 3, day = 10),
        max = LocalDate(year = 2026, month = 3, day = 12),
    )

    test("shows the days that follow its first day") {
        open.dates.size shouldBe DAYS
        open.dates.first() shouldBe start
        open.dates.last() shouldBe last
    }

    test("closes the days before the first and after the last day that can be chosen") {
        bounded.isEnabled(start) shouldBe false
        bounded.isEnabled(LocalDate(year = 2026, month = 3, day = 11)) shouldBe true
        bounded.isEnabled(last) shouldBe false
        open.isEnabled(last) shouldBe true
    }

    test("knows whether days lie before and after it") {
        open.isBefore shouldBe true
        open.isAfter shouldBe true
        bounded.isBefore shouldBe false
        bounded.isAfter shouldBe false
    }

    test("gives the tab stop to the first candidate it shows, else to its first open day") {
        open.tabbable(candidates = listOf(null, last, start)) shouldBe last
        open.tabbable(candidates = listOf(LocalDate(year = 2027, month = 1, day = 1))) shouldBe start
        bounded.tabbable(candidates = listOf(start)) shouldBe LocalDate(year = 2026, month = 3, day = 10)
    }

    test("moves by a day with the arrow keys, also past its ends, and mirrored from right to left") {
        open.target(key = Key.DirectionRight, date = start, isReversed = false) shouldBe start.next()
        open.target(key = Key.DirectionLeft, date = start, isReversed = true) shouldBe start.next()
        open.target(key = Key.DirectionRight, date = last, isReversed = false) shouldBe last.next()
        open.target(key = Key.DirectionUp, date = start, isReversed = false) shouldBe null
    }

    test("goes to its first and last open day with Home and End and stops at a closed day") {
        val closed = LocalDate(year = 2026, month = 3, day = 12)
        open.target(key = Key.MoveHome, date = last, isReversed = false) shouldBe start
        bounded.target(key = Key.MoveEnd, date = start, isReversed = false) shouldBe closed
        bounded.target(key = Key.DirectionRight, date = closed, isReversed = false) shouldBe null
    }
})

private fun LocalDate.next(): LocalDate = LocalDate.fromEpochDays(toEpochDays() + 1)
