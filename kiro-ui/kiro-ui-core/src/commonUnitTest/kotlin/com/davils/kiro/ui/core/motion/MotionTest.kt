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

package com.davils.kiro.ui.core.motion

import androidx.compose.ui.unit.dp
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val BARELY_SMALLER: Float = 0.9f

class MotionTest : FunSpec({
    context("defaults") {
        val motion = Motion()

        test("steps the durations from short to long") {
            motion.durations shouldBe Durations(
                short = 150.milliseconds,
                medium = 250.milliseconds,
                long = 350.milliseconds,
                caretBlink = 1.seconds,
                refusal = 3.seconds,
                confirmation = 3.seconds,
            )
        }

        test("damps both springs critically and moves effects faster than space") {
            val springs = motion.springs

            springs.spatial.dampingRatio shouldBe 1f
            springs.effects.dampingRatio shouldBe 1f
            (springs.effects.stiffness > springs.spatial.stiffness) shouldBe true
        }

        test("animates overlays like tw-animate with fade, zoom-in-95 and slide-in-2") {
            motion.overlay shouldBe OverlayMotion(
                enterDuration = 180.milliseconds,
                exitDuration = 40.milliseconds,
                initialAlpha = 0f,
                initialScale = 0.95f,
                slideDistance = 8.dp,
            )
        }

        test("lets a control give way a little and spring back with a slight overshoot") {
            (motion.press.scale < 1f) shouldBe true
            (motion.press.scale > BARELY_SMALLER) shouldBe true
            (motion.press.spring.dampingRatio < 1f) shouldBe true
        }

        test("moves the leading edge of a selection mark ahead of its trailing edge") {
            (motion.indicator.leading.stiffness > motion.indicator.trailing.stiffness) shouldBe true
        }

        test("grows a surface out of what opened it and staggers the items of a list") {
            motion.morph shouldBe MorphMotion(
                spring = MotionSpring(dampingRatio = 0.86f, stiffness = 380f),
                fade = 120.milliseconds,
                initialScale = 0.9f,
            )
            motion.stagger shouldBe StaggerMotion(step = 28.milliseconds, limit = 12)
        }

        test("staggers no negative number of items") {
            shouldThrow<IllegalArgumentException> { StaggerMotion(limit = -1) }
        }

        test("plays ambient motion such as backgrounds at its natural speed") {
            motion.ambient shouldBe AmbientMotion(speed = 1f)
        }

        test("eases the expo curve of the website") {
            val halfway = 0.5f
            val expected = 0.92f

            (motion.easings.outExpo.transform(halfway) > expected) shouldBe true
        }

        test("emphasizes the end of a movement") {
            val halfway = 0.5f
            val expected = 0.8f

            (motion.easings.emphasized.transform(halfway) > expected) shouldBe true
        }
    }
})
