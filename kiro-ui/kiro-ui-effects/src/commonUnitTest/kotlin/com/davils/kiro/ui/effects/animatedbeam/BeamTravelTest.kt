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

package com.davils.kiro.ui.effects.animatedbeam

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PERIOD: Long = 1_000L
private const val DELAY: Long = 500L
private const val LENGTH: Float = 0.25f
private const val QUARTER: Long = 250L
private const val HALF: Long = 500L

class BeamTravelTest : FunSpec({
    test("the beam enters at the start, travels and leaves at the end") {
        val travel = BeamTravel()
        travel.update(nanos = 0L, period = PERIOD, delay = 0L, length = LENGTH, isReversed = false)
        travel.isShown shouldBe false
        travel.update(nanos = QUARTER, period = PERIOD, delay = 0L, length = LENGTH, isReversed = false)
        "${travel.tail} ${travel.head}" shouldBe "0.0625 0.3125"
        travel.update(nanos = PERIOD - 1L, period = PERIOD, delay = 0L, length = LENGTH, isReversed = false)
        travel.head shouldBe 1f
    }

    test("a reversed beam travels from the end to the start") {
        val travel = BeamTravel()
        travel.update(nanos = QUARTER, period = PERIOD, delay = 0L, length = LENGTH, isReversed = true)
        "${travel.tail} ${travel.head}" shouldBe "0.6875 0.9375"
    }

    test("the beam waits for its delay before every journey") {
        val travel = BeamTravel()
        travel.update(nanos = QUARTER, period = PERIOD, delay = DELAY, length = LENGTH, isReversed = false)
        travel.isShown shouldBe false
        travel.update(nanos = DELAY + HALF, period = PERIOD, delay = DELAY, length = LENGTH, isReversed = false)
        travel.isShown shouldBe true
        val next = PERIOD + DELAY + QUARTER
        travel.update(nanos = next, period = PERIOD, delay = DELAY, length = LENGTH, isReversed = false)
        travel.isShown shouldBe false
    }

    test("a beam without a period rests") {
        val travel = BeamTravel()
        travel.update(nanos = QUARTER, period = 0L, delay = 0L, length = LENGTH, isReversed = false)
        travel.isShown shouldBe false
    }
})
