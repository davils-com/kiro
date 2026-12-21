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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate

private const val DAYS: Int = 5

class MiniCalendarStateTest : FunSpec({
    val start = LocalDate(year = 2026, month = 3, day = 9)

    test("shows as many days as it is told, and at least one") {
        val state = MiniCalendarState(initialStart = start, days = DAYS)

        state.start shouldBe start
        state.end shouldBe LocalDate(year = 2026, month = 3, day = 13)
        MiniCalendarState(initialStart = start, days = 0).days.shouldBe(expected = 1)
    }

    test("turns a page back and forth") {
        val state = MiniCalendarState(initialStart = start, days = DAYS)

        state.showNext()
        state.start shouldBe LocalDate(year = 2026, month = 3, day = 14)
        state.showPrevious()
        state.showPrevious()
        state.start shouldBe LocalDate(year = 2026, month = 3, day = 4)
    }

    test("turns whole pages until a day is shown and stays where the day is shown already") {
        val state = MiniCalendarState(initialStart = start, days = DAYS)

        state.show(LocalDate(year = 2026, month = 3, day = 11))
        state.start shouldBe start
        state.show(LocalDate(year = 2026, month = 3, day = 20))
        state.start shouldBe LocalDate(year = 2026, month = 3, day = 19)
        state.show(LocalDate(year = 2026, month = 3, day = 8))
        state.start shouldBe LocalDate(year = 2026, month = 3, day = 4)
    }

    test("describes itself by its first day and its length") {
        MiniCalendarState(initialStart = start, days = DAYS).toString() shouldBe
            "MiniCalendarState(start=2026-03-09, days=5)"
    }
})
