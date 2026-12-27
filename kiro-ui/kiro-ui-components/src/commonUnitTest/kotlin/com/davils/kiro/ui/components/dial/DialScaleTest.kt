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

package com.davils.kiro.ui.components.dial

import androidx.compose.ui.input.key.Key
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TURN: Float = 360f
private const val LARGE: Int = 10

class DialScaleTest : FunSpec({
    val knob = DialScale(range = 0f..100f, step = 5f)
    val angle = DialScale(range = 0f..TURN, step = 1f, isWrapping = true)

    test("snaps a value onto a step and keeps it in the range") {
        knob.snapped(value = 12f).shouldBe(expected = 10f)
        knob.snapped(value = 13f).shouldBe(expected = 15f)
        knob.snapped(value = -4f).shouldBe(expected = 0f)
        knob.snapped(value = 140f).shouldBe(expected = 100f)
    }

    test("goes around when it wraps, and ends on the last step below a full turn") {
        angle.last.shouldBe(expected = 359f)
        angle.snapped(value = 360f).shouldBe(expected = 0f)
        angle.snapped(value = 359.6f).shouldBe(expected = 0f)
        angle.snapped(value = -1f).shouldBe(expected = 359f)
        angle.stepped(value = 355f, count = LARGE).shouldBe(expected = 5f)
        angle.stepped(value = 0f, count = -1).shouldBe(expected = 359f)
        DialScale(range = 0f..TURN, step = 15f, isWrapping = true).last.shouldBe(expected = 345f)
    }

    test("counts the values between its ends for a screen reader") {
        knob.steps.shouldBe(expected = 19)
        angle.steps.shouldBe(expected = 358)
        DialScale(range = 0f..1f, step = 1f).steps.shouldBe(expected = 0)
    }

    test("turns a value into a fraction of the track and back") {
        knob.fractionOf(value = 25f).shouldBe(expected = 0.25f)
        knob.fractionOf(value = 400f).shouldBe(expected = 1f)
        knob.valueAt(fraction = 0.52f).shouldBe(expected = 50f)
        angle.valueAt(fraction = 0.25f).shouldBe(expected = 90f)
        angle.valueAt(fraction = 1f).shouldBe(expected = 0f)
    }

    test("keeps a drag at the end it passed unless the dial wraps") {
        knob.dragged(previous = 0.9f, next = 0f).shouldBe(expected = 1f)
        knob.dragged(previous = 0.1f, next = 1f).shouldBe(expected = 0f)
        knob.dragged(previous = 0.4f, next = 0.6f).shouldBe(expected = 0.6f)
        angle.dragged(previous = 0.9f, next = 0f).shouldBe(expected = 0f)
    }

    test("moves by a step with the arrows, by a large step with Shift and the Page keys, and to the ends") {
        val targets = listOf(
            knob.keyTarget(key = Key.DirectionUp, value = 50f, largeSteps = LARGE, isLarge = false),
            knob.keyTarget(key = Key.DirectionRight, value = 50f, largeSteps = LARGE, isLarge = false),
            knob.keyTarget(key = Key.DirectionDown, value = 50f, largeSteps = LARGE, isLarge = false),
            knob.keyTarget(key = Key.DirectionLeft, value = 50f, largeSteps = LARGE, isLarge = true),
            knob.keyTarget(key = Key.PageUp, value = 20f, largeSteps = LARGE, isLarge = false),
            knob.keyTarget(key = Key.PageDown, value = 20f, largeSteps = LARGE, isLarge = false),
            knob.keyTarget(key = Key.MoveHome, value = 20f, largeSteps = LARGE, isLarge = false),
            knob.keyTarget(key = Key.MoveEnd, value = 20f, largeSteps = LARGE, isLarge = false),
            angle.keyTarget(key = Key.MoveEnd, value = 20f, largeSteps = LARGE, isLarge = false),
            angle.keyTarget(key = Key.DirectionRight, value = 359f, largeSteps = LARGE, isLarge = false),
        )

        targets.joinToString(separator = " ") shouldBe "55.0 55.0 45.0 0.0 70.0 0.0 0.0 100.0 359.0 0.0"
        knob.keyTarget(key = Key.A, value = 20f, largeSteps = LARGE, isLarge = false) shouldBe null
    }

    test("is equal to a scale with the same values") {
        (knob == DialScale(range = 0f..100f, step = 5f)) shouldBe true
        (knob == angle) shouldBe false
        knob.hashCode() shouldBe DialScale(range = 0f..100f, step = 5f).hashCode()
    }

    test("refuses a step that is not positive and a range that is empty") {
        shouldThrow<IllegalArgumentException> { DialScale(range = 0f..1f, step = 0f) }
        shouldThrow<IllegalArgumentException> { DialScale(range = 1f..1f, step = 1f) }
    }

    test("shows the start of its range for a value that is no number") {
        val ending = DialScale(range = 10f..20f, step = 1f)
        val turning = DialScale(range = 0f..20f, step = 1f, isWrapping = true)

        ending.snapped(Float.NaN).shouldBe(expected = 10f)
        ending.snapped(Float.POSITIVE_INFINITY).shouldBe(expected = 20f)
        turning.snapped(Float.POSITIVE_INFINITY).shouldBe(expected = 0f)
    }
})
