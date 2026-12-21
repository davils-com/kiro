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
import kotlin.time.Duration.Companion.seconds

class TimerStateTest : FunSpec({
    test("counts a countdown down to zero and stops there") {
        val state = TimerState(duration = 10.seconds)

        state.advance(by = 4.seconds)
        state.elapsed shouldBe 4.seconds
        state.remaining shouldBe 6.seconds
        state.time shouldBe 6.seconds
        state.isComplete shouldBe false
        state.advance(by = 30.seconds)
        state.elapsed shouldBe 10.seconds
        state.remaining shouldBe Duration.ZERO
        state.isComplete shouldBe true
    }

    test("counts a stopwatch up without an end") {
        val state = TimerState()

        state.advance(by = 90.seconds)
        state.time shouldBe 90.seconds
        state.remaining shouldBe Duration.INFINITE
        state.isComplete shouldBe false
    }

    test("starts, pauses, resumes and resets") {
        val state = TimerState(duration = 10.seconds)

        state.isRunning shouldBe false
        state.resume()
        state.isRunning shouldBe true
        state.advance(by = 4.seconds)
        state.pause()
        state.isRunning shouldBe false
        state.elapsed shouldBe 4.seconds
        state.start()
        state.elapsed shouldBe Duration.ZERO
        state.isRunning shouldBe true
        state.advance(by = 4.seconds)
        state.reset()
        state.isRunning shouldBe false
        state.elapsed shouldBe Duration.ZERO
    }

    test("stays ended when it is resumed, and runs again when it is started") {
        val state = TimerState(duration = 2.seconds, isInitiallyRunning = true)

        state.isRunning shouldBe true
        state.advance(by = 2.seconds)
        state.resume()
        state.isRunning shouldBe false
        state.start()
        state.isRunning shouldBe true
        state.isComplete shouldBe false
        state.toString() shouldBe "TimerState(duration=2s, elapsed=0s, isRunning=true)"
    }

    test("refuses a negative duration") {
        shouldThrow<IllegalArgumentException> { TimerState(duration = (-1).seconds) }
    }
})
