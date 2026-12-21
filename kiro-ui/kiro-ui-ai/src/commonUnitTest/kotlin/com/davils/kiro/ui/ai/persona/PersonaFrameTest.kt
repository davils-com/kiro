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

package com.davils.kiro.ui.ai.persona

import androidx.compose.ui.geometry.Offset
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import kotlin.math.hypot

private const val RADIUS: Float = 100f
private const val RING: Float = 4f
private const val DOT: Float = 6f
private const val DOTS: Int = 3
private const val TOLERANCE: Float = 0.001f
private const val QUARTER: Float = 0.25f

private val frame: PersonaFrame = PersonaFrame(
    radius = RADIUS,
    ringWidth = RING,
    dotRadius = DOT,
    dotCount = DOTS,
    breathSeconds = 4f,
    pulseSeconds = 1f,
    orbitSeconds = 3f,
)

private val center: Offset = Offset(x = RADIUS, y = RADIUS)

class PersonaFrameTest : FunSpec({
    test("holds a still pose for each state at the time zero") {
        val idle = frame.discRadius(seconds = 0f, mix = PersonaMix())

        frame.discRadius(seconds = 0f, mix = PersonaMix(speaking = 1f)) shouldBeGreaterThan idle
        frame.discRadius(seconds = 0f, mix = PersonaMix(asleep = 1f)) shouldBeLessThan idle
        frame.ringRadius(seconds = 0f, mix = PersonaMix(listening = 1f)) shouldBeGreaterThan
            frame.ringRadius(seconds = 0f, mix = PersonaMix())
    }

    test("breathes while it waits and rests while it sleeps") {
        val still = frame.discRadius(seconds = 0f, mix = PersonaMix())

        frame.discRadius(seconds = 1f, mix = PersonaMix()) shouldBeGreaterThan still
        frame.discRadius(seconds = 1f, mix = PersonaMix(asleep = 1f)) shouldBe
            frame.discRadius(seconds = 0f, mix = PersonaMix(asleep = 1f))
    }

    test("beats while it speaks") {
        val mix = PersonaMix(speaking = 1f)

        frame.discRadius(seconds = QUARTER, mix = mix) shouldBeGreaterThan frame.discRadius(seconds = 0f, mix = mix)
    }

    test("keeps the ring inside its bounds") {
        val reach = frame.ringRadius(seconds = QUARTER, mix = PersonaMix(listening = 1f))

        reach + RING / 2f shouldBeLessThanOrEqual RADIUS
    }

    test("thins the ring away while it sleeps and shows the dots only while it thinks") {
        frame.ringWidth(PersonaMix()) shouldBe RING
        frame.ringWidth(PersonaMix(asleep = 1f)) shouldBe 0f
        frame.dotRadius(PersonaMix()) shouldBe 0f
        frame.dotRadius(PersonaMix(thinking = 1f)) shouldBe DOT
    }

    test("spreads the dots evenly on an orbit inside its bounds") {
        val first = frame.dot(index = 0, seconds = 0f, center = center)
        val second = frame.dot(index = 1, seconds = 0f, center = center)
        val later = frame.dot(index = 0, seconds = 1f, center = center)

        first.x shouldBe (RADIUS * 2f - DOT).plusOrMinus(TOLERANCE)
        first.y shouldBe RADIUS.plusOrMinus(TOLERANCE)
        hypot(x = second.x - RADIUS, y = second.y - RADIUS) shouldBe (RADIUS - DOT).plusOrMinus(TOLERANCE)
        later.x shouldBe second.x.plusOrMinus(TOLERANCE)
    }
})
