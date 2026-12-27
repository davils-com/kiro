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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val STEP: Float = 2f

class NodeCanvasStateTest : FunSpec({
    test("zooms in and out by its step around the middle") {
        val state = NodeCanvasState(zoomStep = STEP)
        state.viewport = IntSize(width = 200, height = 100)

        state.zoomIn()

        state.zoom shouldBe STEP
        state.pan shouldBe Offset(x = -100f, y = -50f)
        state.zoomOut()
        state.zoom shouldBe 1f
        state.pan shouldBe Offset.Zero
    }

    test("stops zooming at its limits") {
        val state = NodeCanvasState(minZoom = 1f, maxZoom = STEP, zoomStep = STEP)

        state.zoomOut()
        state.zoom shouldBe 1f
        state.zoomIn()
        state.zoomIn()
        state.zoom shouldBe STEP
    }

    test("pans, fits the nodes and resets") {
        val state = NodeCanvasState()
        state.viewport = IntSize(width = 200, height = 100)
        state.positions = mapOf("a" to Offset(x = 50f, y = 25f))
        state.measure(id = "a", owner = state, size = IntSize(width = 100, height = 50))

        state.panBy(Offset(x = 5f, y = 6f))
        state.pan shouldBe Offset(x = 5f, y = 6f)
        state.fit()
        state.zoom shouldBe STEP
        state.reset()
        state.pan shouldBe Offset.Zero
        state.zoom shouldBe 1f
    }

    test("a node that leaves one place keeps the size it has at the other") {
        val state = NodeCanvasState()
        val size = IntSize(width = 100, height = 50)
        val [first, second] = List(2) { Any() }

        state.measure(id = "a", owner = first, size = IntSize.Zero)
        state.measure(id = "a", owner = second, size = size)
        state.forget(id = "a", owner = first)
        state.sizeOf("a") shouldBe size
        state.forget(id = "a", owner = second)
        state.sizeOf("a") shouldBe null
    }
})
