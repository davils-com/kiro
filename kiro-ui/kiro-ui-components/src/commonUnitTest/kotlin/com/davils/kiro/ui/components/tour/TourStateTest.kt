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

package com.davils.kiro.ui.components.tour

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Side
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SEARCH: String = "search"
private const val INBOX: String = "inbox"

private fun steps(): List<TourStep> = listOf(
    TourStep(key = SEARCH, title = "Search", description = "Find a message."),
    TourStep(key = INBOX, title = "Inbox", description = "Read what is new.", side = Side.End, align = Align.Start),
    TourStep(key = "compose", title = "Compose", description = "Write a message."),
)

private fun rect(left: Float, top: Float, width: Float, height: Float): Rect =
    Rect(offset = Offset(x = left, y = top), size = Size(width = width, height = height))

class TourStateTest : FunSpec({
    test("rests until it is started and then shows its first step") {
        val state = TourState(steps())

        state.isOpen shouldBe false
        state.current shouldBe null
        state.start()
        state.isOpen shouldBe true
        state.index shouldBe 0
        state.current?.key shouldBe SEARCH
    }

    test("goes on and back between its steps and stays on the first") {
        val state = TourState(steps())

        state.start()
        state.next()
        state.current?.key shouldBe INBOX
        state.current?.side shouldBe Side.End
        state.back()
        state.back()
        state.index shouldBe 0
        state.isOpen shouldBe true
    }

    test("ends after its last step and when it is closed") {
        val state = TourState(steps())

        state.start(index = 2)
        state.next()
        state.isOpen shouldBe false
        state.current shouldBe null
        state.start(index = 1)
        state.close()
        state.isOpen shouldBe false
        state.index shouldBe 1
    }

    test("refuses a step it does not have") {
        shouldThrow<IllegalArgumentException> { TourState(steps()).start(index = 3) }
        shouldThrow<IllegalArgumentException> { TourState(emptyList()).start() }
    }

    test("keeps the steps it was given and describes itself without them") {
        val given = steps().toMutableList()
        val state = TourState(given)

        given.clear()
        state.steps.size.shouldBe(expected = 3)
        state.toString() shouldBe "TourState(index=0, steps=3, isOpen=false)"
    }

    test("cuts out the part of a target that lies in the tour, relative to it") {
        val state = TourState(steps())

        state.area = rect(left = 100f, top = 50f, width = 400f, height = 300f)
        state.targets[SEARCH] = rect(left = 120f, top = 70f, width = 80f, height = 30f)
        state.targets[INBOX] = rect(left = 460f, top = 300f, width = 80f, height = 100f)
        state.cutout(SEARCH) shouldBe rect(left = 20f, top = 20f, width = 80f, height = 30f)
        state.cutout(INBOX) shouldBe rect(left = 360f, top = 250f, width = 40f, height = 50f)
    }

    test("has no cut-out for a target that is unknown, hidden or outside of the tour") {
        val state = TourState(steps())

        state.area = rect(left = 0f, top = 0f, width = 400f, height = 300f)
        state.targets[SEARCH] = Rect.Zero
        state.targets[INBOX] = rect(left = 500f, top = 20f, width = 80f, height = 30f)
        state.cutout(SEARCH) shouldBe null
        state.cutout(INBOX) shouldBe null
        state.cutout("compose") shouldBe null
    }
})
