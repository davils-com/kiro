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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private fun shown(values: Map<TimerUnit, Long>): String =
    values.entries.joinToString(separator = " ") { (unit, value) -> "$unit=$value" }

class TimerPartsTest : FunSpec({
    val clock = TimerParts(listOf(TimerUnit.Hours, TimerUnit.Minutes, TimerUnit.Seconds))
    val time = 2.days + 3.hours + 4.minutes + 5.seconds + 678.milliseconds

    test("splits a time into the units, the longest first") {
        val all = TimerParts(TimerUnit.entries)

        shown(all.of(time = time, isRoundedUp = false)) shouldBe "Days=2 Hours=3 Minutes=4 Seconds=5 Milliseconds=678"
    }

    test("lets the longest unit take what the longer ones would hold") {
        shown(clock.of(time = time, isRoundedUp = false)) shouldBe "Hours=51 Minutes=4 Seconds=5"
        shown(TimerParts(listOf(TimerUnit.Seconds)).of(time = 2.minutes, isRoundedUp = false)) shouldBe "Seconds=120"
    }

    test("rounds a countdown up to its shortest unit and a stopwatch down") {
        shown(clock.of(time = 9.seconds + 1.milliseconds, isRoundedUp = true)) shouldBe "Hours=0 Minutes=0 Seconds=10"
        shown(clock.of(time = 9.seconds + 999.milliseconds, isRoundedUp = false)) shouldBe "Hours=0 Minutes=0 Seconds=9"
        shown(clock.of(time = 59.seconds + 1.milliseconds, isRoundedUp = true)) shouldBe "Hours=0 Minutes=1 Seconds=0"
        shown(clock.of(time = 10.seconds, isRoundedUp = true)) shouldBe "Hours=0 Minutes=0 Seconds=10"
        shown(clock.of(time = Duration.ZERO, isRoundedUp = true)) shouldBe "Hours=0 Minutes=0 Seconds=0"
    }

    test("shows nothing below zero and sorts the units it is given") {
        val unsorted = TimerParts(listOf(TimerUnit.Seconds, TimerUnit.Minutes, TimerUnit.Seconds))

        shown(clock.of(time = (-5).seconds, isRoundedUp = true)) shouldBe "Hours=0 Minutes=0 Seconds=0"
        shown(unsorted.of(time = 90.seconds, isRoundedUp = false)) shouldBe "Minutes=1 Seconds=30"
        (unsorted == TimerParts(listOf(TimerUnit.Minutes, TimerUnit.Seconds))) shouldBe true
        unsorted.hashCode() shouldBe TimerParts(listOf(TimerUnit.Minutes, TimerUnit.Seconds)).hashCode()
    }

    test("refuses no units") {
        shouldThrow<IllegalArgumentException> { TimerParts(emptyList()) }
    }
})
