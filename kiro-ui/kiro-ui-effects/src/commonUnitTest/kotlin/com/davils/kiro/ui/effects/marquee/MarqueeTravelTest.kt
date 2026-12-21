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

package com.davils.kiro.ui.effects.marquee

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SECOND: Long = 1_000_000_000L
private const val EXTENT: Float = 100f
private const val SPEED: Float = 40f
private const val LAPS: Int = 3
private const val WIDE: Float = 250f
private const val MIDDLE: Float = 150f
private const val WIDE_COPIES: Int = 4
private const val MIDDLE_COPIES: Int = 3
private const val REST: Float = -20f

class MarqueeTravelTest : FunSpec({
    test("the content moves towards the start by its speed and starts over after its length") {
        val travel = MarqueeTravel()
        travel.extent = EXTENT
        travel.shiftOf(nanos = SECOND, speed = SPEED, isForward = true) shouldBe -SPEED
        travel.shiftOf(nanos = SECOND * LAPS, speed = SPEED, isForward = true) shouldBe REST
    }

    test("reversed content comes in from before the start") {
        val travel = MarqueeTravel()
        travel.extent = EXTENT
        travel.shiftOf(nanos = 0L, speed = SPEED, isForward = false) shouldBe -EXTENT
        travel.shiftOf(nanos = SECOND, speed = SPEED, isForward = false) shouldBe SPEED - EXTENT
    }

    test("content without a length rests") {
        MarqueeTravel().shiftOf(nanos = SECOND, speed = SPEED, isForward = true) shouldBe 0f
    }

    test("the content is repeated until the marquee is covered while it moves") {
        copiesOf(container = WIDE, extent = EXTENT) shouldBe WIDE_COPIES
        copiesOf(container = EXTENT, extent = EXTENT) shouldBe 2
        copiesOf(container = EXTENT, extent = 0f) shouldBe 1
        val travel = MarqueeTravel()
        travel.extent = EXTENT
        travel.container = MIDDLE
        travel.copies shouldBe MIDDLE_COPIES
    }
})
