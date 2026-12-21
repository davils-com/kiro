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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val AREA_WIDTH: Float = 400f
private const val AREA_HEIGHT: Float = 300f
private const val MIN: Float = 100f
private const val MAX: Float = 250f
private const val FAR: Float = 1_000f

private fun frame(left: Float, top: Float, width: Float, height: Float): Rect =
    Rect(offset = Offset(x = left, y = top), size = Size(width = width, height = height))

class FrameBoundsTest : FunSpec({
    val bounds = FrameBounds(
        area = Size(width = AREA_WIDTH, height = AREA_HEIGHT),
        min = Size(width = MIN, height = MIN),
        max = Size(width = MAX, height = MAX),
    )
    val start = frame(left = 50f, top = 50f, width = 200f, height = 150f)

    test("keeps a frame inside the area and its size between the smallest and the largest") {
        bounds.fit(start) shouldBe start
        bounds.fit(frame(left = 350f, top = -20f, width = 200f, height = 150f)) shouldBe
            frame(left = 200f, top = 0f, width = 200f, height = 150f)
        bounds.fit(frame(left = 0f, top = 0f, width = 20f, height = FAR)).size shouldBe Size(width = MIN, height = MAX)
    }

    test("lets an area that is smaller than the smallest size win") {
        val narrow = FrameBounds(
            area = Size(width = 60f, height = AREA_HEIGHT),
            min = Size(width = MIN, height = MIN),
            max = Size(width = MAX, height = MAX),
        )

        narrow.fit(start) shouldBe frame(left = 0f, top = 50f, width = 60f, height = 150f)
    }

    test("places a size as near to an offset as the area allows") {
        val size = Size(width = 200f, height = 150f)

        bounds.place(offset = Offset(x = FAR, y = FAR), size = size).topLeft shouldBe Offset(x = 200f, y = 150f)
        bounds.place(offset = Offset(x = -FAR, y = -FAR), size = size).topLeft shouldBe Offset.Zero
    }

    test("moves the end and the bottom edge and stops at the limits and at the area") {
        val delta = Offset(x = 30f, y = 40f)

        bounds.resize(frame = start, edge = ResizeEdge.BottomEnd, delta = delta) shouldBe
            frame(left = 50f, top = 50f, width = 230f, height = 190f)
        bounds.resize(frame = start, edge = ResizeEdge.End, delta = Offset(x = FAR, y = FAR)) shouldBe
            frame(left = 50f, top = 50f, width = MAX, height = 150f)
        bounds.resize(frame = start, edge = ResizeEdge.Bottom, delta = Offset(x = FAR, y = -FAR)) shouldBe
            frame(left = 50f, top = 50f, width = 200f, height = MIN)
    }

    test("moves the start and the top edge and keeps the opposite edges where they are") {
        val delta = Offset(x = -20f, y = 30f)

        bounds.resize(frame = start, edge = ResizeEdge.TopStart, delta = delta) shouldBe
            frame(left = 30f, top = 80f, width = 220f, height = 120f)
        bounds.resize(frame = start, edge = ResizeEdge.Start, delta = Offset(x = -FAR, y = 0f)) shouldBe
            frame(left = 0f, top = 50f, width = MAX, height = 150f)
        bounds.resize(frame = start, edge = ResizeEdge.Top, delta = Offset(x = 0f, y = FAR)) shouldBe
            frame(left = 50f, top = 100f, width = 200f, height = MIN)
    }

    test("stops a growing frame at the edge of the area") {
        val wide = FrameBounds(
            area = Size(width = AREA_WIDTH, height = AREA_HEIGHT),
            min = Size.Zero,
            max = Size(width = FAR, height = FAR),
        )

        wide.resize(frame = start, edge = ResizeEdge.BottomEnd, delta = Offset(x = FAR, y = FAR)) shouldBe
            frame(left = 50f, top = 50f, width = 350f, height = 250f)
        wide.resize(frame = start, edge = ResizeEdge.TopStart, delta = Offset(x = -FAR, y = -FAR)) shouldBe
            frame(left = 0f, top = 0f, width = 250f, height = 200f)
    }

    test("fills the area, and keeps the size of a frame where the area has no end") {
        val endless = FrameBounds(
            area = Size(width = AREA_WIDTH, height = Float.POSITIVE_INFINITY),
            min = Size.Zero,
            max = Size(width = FAR, height = FAR),
        )

        bounds.filled(start) shouldBe frame(left = 0f, top = 0f, width = AREA_WIDTH, height = AREA_HEIGHT)
        endless.filled(start) shouldBe frame(left = 0f, top = 0f, width = AREA_WIDTH, height = 150f)
    }
})
