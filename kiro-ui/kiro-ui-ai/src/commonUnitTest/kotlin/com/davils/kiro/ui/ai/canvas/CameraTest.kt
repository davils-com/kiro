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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MIN: Float = 0.5f
private const val MAX: Float = 2f
private const val DOUBLE: Float = 2f
private const val PADDING: Float = 10f

private val still: Camera = Camera(pan = Offset.Zero, zoom = 1f, minZoom = MIN, maxZoom = MAX)
private val viewport: Size = Size(width = 220f, height = 120f)

class CameraTest : FunSpec({
    test("turns positions on the canvas into positions on the screen and back") {
        val camera = still.panBy(Offset(x = 30f, y = -10f)).zoomAt(factor = DOUBLE, focus = Offset.Zero)
        val world = Offset(x = 5f, y = 7f)

        camera.toWorld(camera.toScreen(world)) shouldBe world
        camera.toScreen(world) shouldBe Offset(x = 70f, y = -6f)
    }

    test("keeps the point under the focus while zooming") {
        val focus = Offset(x = 100f, y = 50f)
        val camera = still.panBy(Offset(x = 12f, y = 4f))

        val zoomed = camera.zoomAt(factor = DOUBLE, focus = focus)

        zoomed.zoom shouldBe DOUBLE
        zoomed.toWorld(focus) shouldBe camera.toWorld(focus)
    }

    test("keeps the zoom within its limits") {
        still.zoomAt(factor = 10f, focus = Offset.Zero).zoom shouldBe MAX
        still.zoomAt(factor = 0.1f, focus = Offset.Zero).zoom shouldBe MIN
    }

    test("stays where it is for a factor that is no number and for limits that leave no zoom") {
        still.zoomAt(factor = Float.NaN, focus = Offset.Zero).zoom shouldBe 1f
        val narrow = Camera(pan = Offset.Zero, zoom = 1f, minZoom = MAX, maxZoom = MIN)
        narrow.zoomAt(factor = 1f, focus = Offset.Zero).zoom shouldBe 1f
    }

    test("fits bounds into the middle of the viewport") {
        val bounds = Rect(left = 100f, top = 100f, right = 200f, bottom = 150f)

        val fitted = still.fit(bounds = bounds, viewport = viewport, padding = PADDING)

        fitted.zoom shouldBe DOUBLE
        fitted.toScreen(bounds.center) shouldBe Offset(x = viewport.width / 2f, y = viewport.height / 2f)
    }

    test("leaves the view as it is when there is nothing to fit or no room") {
        still.fit(bounds = Rect.Zero, viewport = viewport, padding = PADDING) shouldBe still
        val bounds = Rect(left = 0f, top = 0f, right = 10f, bottom = 10f)
        still.fit(bounds = bounds, viewport = Size(width = 10f, height = 10f), padding = PADDING) shouldBe still
    }

    test("goes back to no pan and the zoom 1") {
        val moved = still.panBy(Offset(x = 3f, y = 3f)).zoomAt(factor = DOUBLE, focus = Offset.Zero)
        val reset = moved.reset()

        reset.pan shouldBe Offset.Zero
        reset.zoom shouldBe 1f
    }

    test("joins the bounds of nodes with known sizes") {
        val positions = mapOf("a" to Offset(x = 10f, y = 20f), "b" to Offset(x = 50f, y = -5f))
        val sizes = mapOf("a" to IntSize(width = 30, height = 10), "b" to IntSize(width = 20, height = 15))

        boundsOf(positions = positions, sizes = sizes) shouldBe Rect(left = 10f, top = -5f, right = 70f, bottom = 30f)
        boundsOf(positions = emptyMap(), sizes = sizes) shouldBe Rect.Zero
        boundsOf(positions = mapOf("c" to Offset(x = 4f, y = 4f)), sizes = sizes) shouldBe
            Rect(left = 4f, top = 4f, right = 4f, bottom = 4f)
    }
})
