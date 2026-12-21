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

package com.davils.kiro.ui.media.comparison

import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val STEP: Float = 0.25f
private const val LARGE: Float = 0.5f
private const val QUARTER: Float = 0.25f
private const val THREE_QUARTERS: Float = 0.75f
private const val WIDTH: Float = 200f
private const val X: Float = 50f

class DividerStepsTest : FunSpec({
    val steps = DividerSteps(step = STEP, largeStep = LARGE)

    test("the arrow keys follow the reading direction and stop at the edges") {
        steps.next(value = QUARTER, key = Key.DirectionRight, isShifted = false, isRtl = false) shouldBe LARGE
        steps.next(value = QUARTER, key = Key.DirectionRight, isShifted = false, isRtl = true) shouldBe 0f
        steps.next(value = QUARTER, key = Key.DirectionLeft, isShifted = false, isRtl = true) shouldBe LARGE
        steps.next(value = QUARTER, key = Key.DirectionRight, isShifted = true, isRtl = false) shouldBe THREE_QUARTERS
        steps.next(value = THREE_QUARTERS, key = Key.PageUp, isShifted = false, isRtl = false) shouldBe 1f
        steps.next(value = QUARTER, key = Key.PageDown, isShifted = false, isRtl = false) shouldBe 0f
    }

    test("home and end reach the edges and other keys move nothing") {
        steps.next(value = QUARTER, key = Key.MoveEnd, isShifted = false, isRtl = false) shouldBe 1f
        steps.next(value = QUARTER, key = Key.MoveHome, isShifted = false, isRtl = true) shouldBe 0f
        steps.next(value = QUARTER, key = Key.A, isShifted = false, isRtl = false) shouldBe null
    }

    test("a place on the comparison becomes the fraction from its start edge") {
        fractionOf(x = X, width = WIDTH, isRtl = false) shouldBe QUARTER
        fractionOf(x = X, width = WIDTH, isRtl = true) shouldBe THREE_QUARTERS
        fractionOf(x = -X, width = WIDTH, isRtl = false) shouldBe 0f
        fractionOf(x = X, width = 0f, isRtl = false) shouldBe 0f
    }
})
