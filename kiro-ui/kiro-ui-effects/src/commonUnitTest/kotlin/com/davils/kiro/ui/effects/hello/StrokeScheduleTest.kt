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

package com.davils.kiro.ui.effects.hello

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val FIRST: Float = 30f
private const val SECOND: Float = 10f
private const val HALF: Float = 0.5f
private const val SIDE: Float = 10f
private const val LATE: Float = 0.8f

private fun StrokeSchedule.state(): String = "$complete $partial"

class StrokeScheduleTest : FunSpec({
    test("the pen completes the strokes in order and draws a part of the current one") {
        val schedule = StrokeSchedule(floatArrayOf(FIRST, SECOND))
        schedule.total shouldBe FIRST + SECOND
        schedule.update(fraction = 0f)
        schedule.state() shouldBe "0 0.0"
        schedule.update(fraction = HALF)
        schedule.state() shouldBe "0 20.0"
        schedule.update(fraction = LATE)
        schedule.state() shouldBe "1 2.0"
        schedule.update(fraction = 1f + HALF)
        schedule.state() shouldBe "2 0.0"
    }

    test("the paths of a drawing are parsed and measured") {
        val strokes = listOf("M 0 0 L 10 0", "M 0 5 L 5 5")
        val paths = HelloPaths(HelloDrawing(width = SIDE, height = SIDE, strokes = strokes))
        paths.strokes.size shouldBe 2
        paths.schedule.total shouldBe SIDE + SIDE / 2
        HelloPaths(HelloDrawing.Greeting).schedule.total shouldBeGreaterThan 0f
    }

    test("a drawing equals its copy and names its size") {
        val drawing = HelloDrawing.Greeting
        drawing.copy() shouldBe drawing
        drawing.copy().hashCode() shouldBe drawing.hashCode()
        (drawing.copy(width = SIDE) == drawing) shouldBe false
        (drawing == Any()) shouldBe false
        drawing.toString() shouldBe "HelloDrawing(width=160.0, height=70.0, strokes=1)"
    }
})
