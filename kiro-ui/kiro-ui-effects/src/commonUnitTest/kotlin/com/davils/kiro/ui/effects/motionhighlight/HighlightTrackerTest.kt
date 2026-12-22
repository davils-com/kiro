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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val THIRD: Int = 3
private val first: Rect = Rect(left = 10f, top = 10f, right = 50f, bottom = 30f)
private val second: Rect = Rect(left = 60f, top = 10f, right = 90f, bottom = 30f)

class HighlightTrackerTest : FunSpec({
    test("the hovered item wins over the focused one and the focused one over the selected one") {
        val tracker = HighlightTracker()
        tracker.current shouldBe null
        tracker.selected = 0
        tracker.current shouldBe 0
        tracker.focus(index = 1, hasFocus = true)
        tracker.current shouldBe 1
        tracker.hover(index = 2, isOver = true)
        tracker.current shouldBe 2
        tracker.hover(index = 2, isOver = false)
        tracker.current shouldBe 1
        tracker.focus(index = 1, hasFocus = false)
        tracker.current shouldBe 0
    }

    test("an item that loses the pointer or the focus leaves another one alone") {
        val tracker = HighlightTracker()
        tracker.hover(index = 1, isOver = true)
        tracker.hover(index = 2, isOver = false)
        tracker.hovered shouldBe 1
        tracker.focus(index = THIRD, hasFocus = true)
        tracker.focus(index = 1, hasFocus = false)
        tracker.focused shouldBe THIRD
    }

    test("an item that is gone gives the highlight back") {
        val tracker = HighlightTracker()
        tracker.enter(index = 1)
        tracker.enter(index = 1)
        tracker.place(index = 1, rect = first)
        tracker.hover(index = 1, isOver = true)
        tracker.leave(index = 1)
        tracker.current shouldBe 1
        tracker.leave(index = 1)
        tracker.current shouldBe null
        tracker.selected = 1
        tracker.target shouldBe null
    }

    test("the target is the bounds of the current item relative to the area") {
        val tracker = HighlightTracker()
        tracker.place(index = 0, rect = first)
        tracker.place(index = 1, rect = second)
        tracker.place(index = 1, rect = second)
        tracker.target shouldBe null
        tracker.selected = 1
        tracker.origin = Offset(x = 10f, y = 10f)
        tracker.target shouldBe Rect(left = 50f, top = 0f, right = 80f, bottom = 20f)
        tracker.selected = THIRD
        tracker.target shouldBe null
    }
})
