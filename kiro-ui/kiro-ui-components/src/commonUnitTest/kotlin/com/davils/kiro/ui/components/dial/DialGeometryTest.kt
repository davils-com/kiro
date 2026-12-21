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

import androidx.compose.ui.geometry.Offset
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val TOP: Float = -90f
private const val TURN: Float = 360f
private const val KNOB_START: Float = 135f
private const val KNOB_SWEEP: Float = 270f
private const val TOLERANCE: Float = 0.001f

private fun near(value: Float) = value plusOrMinus TOLERANCE

class DialGeometryTest : FunSpec({
    val center = Offset(x = 50f, y = 50f)
    val turn = DialGeometry(startAngle = TOP, sweepAngle = TURN)
    val knob = DialGeometry(startAngle = KNOB_START, sweepAngle = KNOB_SWEEP)

    test("reads the fraction of a full turn under a position, clockwise from the top") {
        turn.fractionAt(position = Offset(x = 50f, y = 0f), center = center) shouldBe near(value = 0f)
        turn.fractionAt(position = Offset(x = 100f, y = 50f), center = center) shouldBe near(value = 0.25f)
        turn.fractionAt(position = Offset(x = 50f, y = 100f), center = center) shouldBe near(value = 0.5f)
        turn.fractionAt(position = Offset(x = 0f, y = 50f), center = center) shouldBe near(value = 0.75f)
    }

    test("gives the nearer end for a position in the gap of a track") {
        knob.fractionAt(position = Offset(x = 50f, y = 0f), center = center) shouldBe near(value = 0.5f)
        knob.fractionAt(position = Offset(x = 40f, y = 100f), center = center).shouldBe(expected = 0f)
        knob.fractionAt(position = Offset(x = 60f, y = 100f), center = center).shouldBe(expected = 1f)
    }

    test("places a fraction on the circle") {
        val top = turn.pointOf(fraction = 0f, center = center, radius = 40f)
        val right = turn.pointOf(fraction = 0.25f, center = center, radius = 40f)

        top.x shouldBe near(value = 50f)
        top.y shouldBe near(value = 10f)
        right.x shouldBe near(value = 90f)
        right.y shouldBe near(value = 50f)
        knob.angleOf(fraction = 0.5f).shouldBe(expected = 270f)
    }

    test("is equal to a geometry with the same angles") {
        (knob == DialGeometry(startAngle = KNOB_START, sweepAngle = KNOB_SWEEP)) shouldBe true
        (knob == turn) shouldBe false
        knob.hashCode() shouldBe DialGeometry(startAngle = KNOB_START, sweepAngle = KNOB_SWEEP).hashCode()
    }
})
