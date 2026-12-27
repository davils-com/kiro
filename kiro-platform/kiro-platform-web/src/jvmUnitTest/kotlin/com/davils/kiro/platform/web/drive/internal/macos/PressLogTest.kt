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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.web.fixture.LoggedPresses
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.lang.foreign.MemorySegment

private const val FIRST: Long = 100
private const val SECOND: Long = 110
private const val MANY: Int = 20
private const val KEPT: Int = 16

private fun pressOf(number: Long): MemorySegment = MemorySegment.ofAddress(number)

class PressLogTest : FunSpec({
    test("a press is found by the time the application says") {
        val pressed = LoggedPresses()

        pressed.at(moment = FIRST, press = pressOf(FIRST)) shouldBe true

        pressed.log.take(FIRST - 1).shouldBeNull()
        pressed.log.take(FIRST + 1) shouldBe pressOf(FIRST)
        pressed.log.take(FIRST + 1).shouldBeNull()
        pressed.dropped.shouldBeEmpty()
    }

    test("two presses in a row come in their order") {
        val pressed = LoggedPresses()
        listOf(FIRST, SECOND).forEach { moment -> pressed.at(moment = moment, press = pressOf(moment)) }

        pressed.log.take(FIRST) shouldBe pressOf(FIRST)
        pressed.log.isEmpty shouldBe false
        pressed.log.take(SECOND) shouldBe pressOf(SECOND)
        pressed.log.isEmpty shouldBe true
    }

    test("a press beside the page is never handed out, nor is one before it instead") {
        val pressed = LoggedPresses()
        pressed.at(moment = FIRST, press = pressOf(FIRST))
        pressed.at(moment = SECOND, press = null) shouldBe false

        pressed.log.take(SECOND).shouldBeNull()

        pressed.dropped shouldContainExactly listOf(pressOf(FIRST))
    }

    test("a press the page did not get goes with the next one it gets") {
        val pressed = LoggedPresses()
        listOf(FIRST, SECOND).forEach { moment -> pressed.at(moment = moment, press = pressOf(moment)) }

        pressed.log.take(SECOND) shouldBe pressOf(SECOND)

        pressed.dropped shouldContainExactly listOf(pressOf(FIRST))
    }

    test("a press that is asked about twice is kept once") {
        val pressed = LoggedPresses()
        pressed.at(moment = FIRST, press = null) shouldBe false
        pressed.at(moment = FIRST, press = pressOf(FIRST)) shouldBe true
        pressed.at(moment = FIRST, press = pressOf(FIRST)) shouldBe false
        pressed.at(moment = FIRST, press = null) shouldBe false

        pressed.log.take(FIRST) shouldBe pressOf(FIRST)
        pressed.log.isEmpty shouldBe true
    }

    test("presses nobody asks for are given back") {
        val pressed = LoggedPresses()
        repeat(MANY) { number -> pressed.at(moment = FIRST + number, press = pressOf(FIRST + number)) }
        pressed.dropped.size shouldBe MANY - KEPT

        pressed.log.clear()

        pressed.dropped.size shouldBe MANY
        pressed.log.isEmpty shouldBe true
    }
})
