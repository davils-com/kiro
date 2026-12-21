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

package com.davils.kiro.ui.components.timer

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MINUTES: Long = 5L
private const val MILLIS: Long = 7L
private const val DAYS: Long = 1_200L

class TimerTextTest : FunSpec({
    val english = TimerText(formatsOf("en"))

    test("fills the number of a unit with zeros to its usual length") {
        english.digits(unit = TimerUnit.Minutes, value = MINUTES) shouldBe "05"
        english.digits(unit = TimerUnit.Hours, value = DAYS) shouldBe "1200"
        english.digits(unit = TimerUnit.Milliseconds, value = MILLIS) shouldBe "007"
        english.digits(unit = TimerUnit.Days, value = MILLIS) shouldBe "7"
    }

    test("labels every unit") {
        TimerUnit.entries.joinToString(separator = " ", transform = english::label) shouldBe
            "Days Hours Minutes Seconds Milliseconds"
        TimerText(formatsOf("de")).label(TimerUnit.Hours) shouldBe "Stunden"
    }

    test("says the time as a list of its units") {
        val values = mapOf(TimerUnit.Hours to 1L, TimerUnit.Minutes to MINUTES)

        english.description(values) shouldBe "1 Hours, 5 Minutes"
    }

    test("is equal to a text of the same formats") {
        val formats = formatsOf("en")

        (TimerText(formats) == TimerText(formats)) shouldBe true
        TimerText(formats).hashCode() shouldBe TimerText(formats).hashCode()
    }
})
