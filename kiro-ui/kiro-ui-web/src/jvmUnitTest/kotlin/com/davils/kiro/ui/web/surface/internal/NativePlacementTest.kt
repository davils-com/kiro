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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.geometry.Rect
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.ui.web.fixture.FakeView
import com.davils.kiro.ui.web.fixture.FakeWindow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val WINDOW: Long = 7

private val bounds = Rect(left = 10f, top = 20f, right = 210f, bottom = 120f)
private val clip = Rect(left = 10f, top = 40f, right = 110f, bottom = 120f)

class NativePlacementTest : FunSpec({
    test("places the view in points of the window, with the part that can be seen") {
        val view = FakeView()
        val placement = NativePlacement(view = view, window = FakeWindow(WINDOW))

        placement.attach(isLayered = true)
        placement.move(bounds = bounds, clip = clip)

        view.calls shouldContainExactly listOf("attach 7 true")
        view.places.last() shouldContainExactly listOf(
            ViewBounds(left = 8.0, top = 38.0, width = 100.0, height = 50.0),
            ViewBounds(left = 8.0, top = 48.0, width = 50.0, height = 40.0),
        )
    }

    test("shows nothing of a hidden view and all of it again") {
        val view = FakeView()
        val placement = NativePlacement(view = view, window = FakeWindow(WINDOW))
        placement.move(bounds = bounds, clip = clip)

        placement.isHidden = true
        view.places.last().last() shouldBe ViewBounds(left = 8.0, top = 48.0, width = 0.0, height = 0.0)

        placement.isHidden = true
        placement.isHidden = false
        view.places.last().last() shouldBe ViewBounds(left = 8.0, top = 48.0, width = 50.0, height = 40.0)
        view.places.size shouldBe view.places.distinct().size + 1
    }

    test("waits for a window of the system") {
        val view = FakeView()

        NativePlacement(view = view, window = FakeWindow(null)).attach(isLayered = false)

        view.calls.shouldBeEmpty()
    }
})
