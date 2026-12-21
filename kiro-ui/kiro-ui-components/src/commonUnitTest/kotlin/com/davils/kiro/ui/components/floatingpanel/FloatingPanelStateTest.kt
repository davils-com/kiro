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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val AREA_WIDTH: Float = 400f
private const val AREA_HEIGHT: Float = 300f
private const val HEADER: Float = 40f

private val area: Size = Size(width = AREA_WIDTH, height = AREA_HEIGHT)

private fun state(): FloatingPanelState {
    val state = FloatingPanelState(
        initialOffset = DpOffset(x = 50.dp, y = 50.dp),
        initialSize = DpSize(width = 200.dp, height = 150.dp),
        minSize = DpSize(width = 120.dp, height = 80.dp),
        maxSize = DpSize(width = 300.dp, height = 250.dp),
    )
    state.contain(area = area, floor = Size.Zero)
    state.header = HEADER
    return state
}

class FloatingPanelStateTest : FunSpec({
    test("starts open and floating at its offset with its size") {
        val state = state()

        state.offset shouldBe DpOffset(x = 50.dp, y = 50.dp)
        state.size shouldBe DpSize(width = 200.dp, height = 150.dp)
        state.mode shouldBe FloatingPanelMode.Floating
        state.isOpen shouldBe true
        state.isDragging shouldBe false
    }

    test("moves inside its container") {
        val state = state()

        state.moveBy(x = 30.dp, y = (-20).dp)
        state.offset shouldBe DpOffset(x = 80.dp, y = 30.dp)
        state.moveTo(DpOffset(x = 900.dp, y = 900.dp))
        state.offset shouldBe DpOffset(x = 200.dp, y = 150.dp)
        state.moveBy(x = (-900).dp, y = (-900).dp)
        state.offset shouldBe DpOffset.Zero
    }

    test("resizes between its limits and inside its container") {
        val state = state()

        state.resizeBy(width = 40.dp, height = 20.dp)
        state.size shouldBe DpSize(width = 240.dp, height = 170.dp)
        state.resizeTo(DpSize(width = 10.dp, height = 10.dp))
        state.size shouldBe DpSize(width = 120.dp, height = 80.dp)
        state.resizeTo(DpSize(width = 900.dp, height = 900.dp))
        state.size shouldBe DpSize(width = 300.dp, height = 250.dp)
    }

    test("takes the larger of its smallest size and the floor of the style") {
        val state = state()

        state.contain(area = area, floor = Size(width = 150f, height = 60f))
        state.resizeTo(DpSize.Zero)
        state.size shouldBe DpSize(width = 150.dp, height = 80.dp)
    }

    test("fits itself into a container that shrinks") {
        val state = state()

        state.contain(area = Size(width = 180f, height = 100f), floor = Size.Zero)
        state.offset shouldBe DpOffset.Zero
        state.size shouldBe DpSize(width = 180.dp, height = 100.dp)
    }

    test("is as large as its container at most without a largest size") {
        val wide = DpSize(width = 900.dp, height = 90.dp)
        val state = FloatingPanelState(initialOffset = DpOffset.Zero, initialSize = wide)

        state.size shouldBe wide
        state.contain(area = area, floor = Size.Zero)
        state.size shouldBe DpSize(width = 400.dp, height = 90.dp)
    }

    test("reduces itself to its header, keeps its size for later and moves further down meanwhile") {
        val state = state()

        state.minimize()
        state.mode shouldBe FloatingPanelMode.Minimized
        state.shown(area = area, floor = Size.Zero) shouldBe
            Rect(offset = Offset(x = 50f, y = 50f), size = Size(width = 200f, height = HEADER))
        state.resizeBy(width = 40.dp, height = 40.dp)
        state.moveTo(DpOffset(x = 0.dp, y = 900.dp))
        state.shown(area = area, floor = Size.Zero).top shouldBe AREA_HEIGHT - HEADER
        state.restore()
        state.mode shouldBe FloatingPanelMode.Floating
        state.size shouldBe DpSize(width = 200.dp, height = 150.dp)
        state.offset shouldBe DpOffset(x = 0.dp, y = 150.dp)
    }

    test("fills its container, where it neither moves nor is resized, and floats again as before") {
        val state = state()

        state.maximize()
        state.shown(area = area, floor = Size.Zero) shouldBe Rect(offset = Offset.Zero, size = area)
        state.moveBy(x = 10.dp, y = 10.dp)
        state.resizeBy(width = 10.dp, height = 10.dp)
        state.stretchTo(edge = ResizeEdge.End, delta = Offset(x = 10f, y = 0f))
        state.restore()
        state.shown(area = area, floor = Size.Zero) shouldBe
            Rect(offset = Offset(x = 50f, y = 50f), size = Size(width = 200f, height = 150f))
    }

    test("follows a drag from where it began") {
        val state = state()

        state.begin()
        state.isDragging shouldBe true
        state.dragTo(Offset(x = 900f, y = 0f))
        state.dragTo(Offset(x = 20f, y = 10f))
        state.offset shouldBe DpOffset(x = 70.dp, y = 60.dp)
        state.end()
        state.begin()
        state.stretchTo(edge = ResizeEdge.TopStart, delta = Offset(x = -900f, y = 0f))
        state.stretchTo(edge = ResizeEdge.TopStart, delta = Offset(x = -20f, y = 10f))
        state.end()
        state.isDragging shouldBe false
        state.offset shouldBe DpOffset(x = 50.dp, y = 70.dp)
        state.size shouldBe DpSize(width = 220.dp, height = 140.dp)
    }

    test("closes and opens again where it was") {
        val state = state()

        state.close()
        state.isOpen shouldBe false
        state.open()
        state.isOpen shouldBe true
        state.offset shouldBe DpOffset(x = 50.dp, y = 50.dp)
    }

    test("describes itself by its offset, its size, its mode and whether it is open") {
        val state = state()

        state.toString() shouldBe
            "FloatingPanelState(offset=${state.offset}, size=${state.size}, mode=Floating, isOpen=true)"
    }

    test("refuses a largest size below the smallest") {
        shouldThrow<IllegalArgumentException> {
            FloatingPanelState(
                initialOffset = DpOffset.Zero,
                initialSize = DpSize(width = 100.dp, height = 100.dp),
                minSize = DpSize(width = 200.dp, height = 50.dp),
                maxSize = DpSize(width = 100.dp, height = 100.dp),
            )
        }
    }
})
