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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.animation.core.LinearEasing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TRAVEL: Long = 1_000L
private const val DWELL: Long = 1_000L
private const val CLICK: Long = 500L
private const val QUARTER: Long = 250L
private const val LEG: Long = TRAVEL + DWELL

private val stops: List<CursorStop> = listOf(
    CursorStop(x = 0.25f, y = 0.25f, label = "Open"),
    CursorStop(x = 0.75f, y = 0.75f, isClick = true),
)

private fun scriptOf(list: List<CursorStop> = stops, click: Long = CLICK): CursorScript =
    CursorScript(stops = list, travel = TRAVEL, dwell = DWELL, click = click, easing = LinearEasing)

private fun CursorScript.at(nanos: Long): String {
    update(nanos)
    return "$x $y $ring"
}

class CursorScriptTest : FunSpec({
    test("the cursor rests at the first stop, travels to the next and comes back after the last") {
        val script = scriptOf()
        script.at(nanos = 0L) shouldBe "0.25 0.25 0.0"
        script.at(nanos = DWELL + TRAVEL / 2) shouldBe "0.5 0.5 0.0"
        script.at(nanos = LEG + DWELL + TRAVEL / 2) shouldBe "0.5 0.5 0.0"
        script.at(nanos = LEG * 2) shouldBe "0.25 0.25 0.0"
    }

    test("a click grows its ring while the cursor rests at its stop") {
        val script = scriptOf()
        script.at(nanos = LEG + QUARTER) shouldBe "0.75 0.75 0.5"
        script.at(nanos = LEG + CLICK) shouldBe "0.75 0.75 0.0"
        scriptOf(click = 0L).at(nanos = LEG + QUARTER) shouldBe "0.75 0.75 0.0"
    }

    test("the current stop is the one the cursor rests at or travels to") {
        val script = scriptOf()
        script.indexAt(nanos = 0L) shouldBe 0
        script.indexAt(nanos = DWELL + QUARTER) shouldBe 1
        script.indexAt(nanos = LEG + QUARTER) shouldBe 1
        script.indexAt(nanos = LEG + DWELL + QUARTER) shouldBe 0
    }

    test("a script without stops stands at the corner") {
        val script = scriptOf(list = emptyList())
        script.at(nanos = QUARTER) shouldBe "0.0 0.0 0.0"
        script.indexAt(nanos = QUARTER) shouldBe 0
    }

    test("a stop equals its copy and names its values") {
        val stop = stops.first()
        stop.copy() shouldBe stop
        stop.copy().hashCode() shouldBe stop.hashCode()
        (stop.copy(isClick = true) == stop) shouldBe false
        (stop == Any()) shouldBe false
        stop.toString() shouldBe "CursorStop(x=0.25, y=0.25, isClick=false, label=Open)"
    }
})
