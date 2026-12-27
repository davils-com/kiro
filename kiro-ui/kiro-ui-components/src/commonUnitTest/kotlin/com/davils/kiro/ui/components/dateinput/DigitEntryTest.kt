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

private val days: IntRange = 1..31
private val hours: IntRange = 0..23
private val years: IntRange = 1..9999
private val three: List<Int> = listOf(3)
private val four: List<Int> = listOf(4)
private val thirtyFive: List<Int> = listOf(3, 5)
private val twoHundredTwo: List<Int> = listOf(2, 0, 2)

private fun entryOf(range: IntRange, digits: List<Int>): DigitEntry =
    digits.fold(DigitEntry(buffer = "", range = range)) { entry, digit -> entry.typed(digit) }

class DigitEntryTest : FunSpec({
    test("waits for a second digit while one still fits and is done when none does") {
        val waiting = entryOf(range = days, digits = three)
        val full = entryOf(range = days, digits = four)

        waiting.value.shouldBe(expected = 3)
        waiting.isDone shouldBe false
        waiting.typed(1).value.shouldBe(expected = 31)
        waiting.typed(1).isDone shouldBe true
        full.value.shouldBe(expected = 4)
        full.isDone shouldBe true
    }

    test("keeps every digit that was typed, inside of the range or not") {
        val entry = entryOf(range = days, digits = thirtyFive)
        val zeros = entryOf(range = days, digits = listOf(0, 0))

        entry.value.shouldBe(expected = 35)
        entry.isDone shouldBe true
        zeros.value shouldBe 0
        zeros.isDone shouldBe true
    }

    test("holds no number for a zero below the range and takes a leading zero") {
        val zero = entryOf(range = days, digits = listOf(0))
        val seven = zero.typed(digit = 7)

        zero.value shouldBe null
        zero.isDone shouldBe false
        seven.value.shouldBe(expected = 7)
        seven.isDone shouldBe true
        entryOf(range = hours, digits = listOf(0)).value shouldBe 0
        entryOf(range = hours, digits = listOf(0)).isDone shouldBe false
        entryOf(range = hours, digits = three).isDone shouldBe true
    }

    test("takes four digits for a year") {
        val year = entryOf(range = years, digits = twoHundredTwo)
        val whole = year.typed(digit = 6)

        year.value.shouldBe(expected = 202)
        year.isDone shouldBe false
        whole.value.shouldBe(expected = 2026)
        whole.isDone shouldBe true
        whole.typed(1).value shouldBe 1
    }
})
