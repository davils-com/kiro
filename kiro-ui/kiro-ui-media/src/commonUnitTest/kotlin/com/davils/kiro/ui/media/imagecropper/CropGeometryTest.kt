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

package com.davils.kiro.ui.media.imagecropper

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.math.roundToInt

private const val LEAST: Float = 0.1f
private const val WIDE: Float = 2f
private const val PERCENT: Float = 100f
private const val STEP: Float = 0.01f
private const val LARGE_STEP: Float = 0.1f
private const val DOUBLE_STEP: Float = 0.2f
private const val SMALL: String = "20 20 40 40"
private const val MIDDLE: String = "40 40 60 60"

private val free: CropGeometry = CropGeometry(ratio = null, least = Size(width = LEAST, height = LEAST))
private val wide: CropGeometry = CropGeometry(ratio = WIDE, least = Size(width = LEAST, height = LEAST))

private fun rect(text: String): Rect {
    val [left, top, right, bottom] = text.split(" ").map { part -> part.toFloat() / PERCENT }
    return Rect(left = left, top = top, right = right, bottom = bottom)
}

private fun Rect.text(): String =
    listOf(left, top, right, bottom).joinToString(separator = " ") { edge -> (edge * PERCENT).roundToInt().toString() }

private fun point(text: String): Offset {
    val [x, y] = text.split(" ").map { part -> part.toFloat() / PERCENT }
    return Offset(x = x, y = y)
}

private fun CropGeometry.pulling(corner: CropCorner, to: String): String =
    resized(rect = rect(SMALL), corner = corner, point = point(to)).text()

class CropGeometryTest : FunSpec({
    test("a crop area is kept inside the picture and at least the least size") {
        free.fitted(rect("90 90 130 130")).text() shouldBe "60 60 100 100"
        free.fitted(rect("50 50 52 52")).text() shouldBe "46 46 56 56"
        free.fitted(rect("-20 0 140 50")).text() shouldBe "0 0 100 50"
    }

    test("an aspect ratio takes the largest area of that ratio around the middle") {
        wide.fitted(rect("20 20 60 60")).text() shouldBe "20 30 60 50"
        wide.fitted(rect("0 0 100 20")).text() shouldBe "30 0 70 20"
    }

    test("a move stops at the edges of the picture") {
        free.moved(rect = rect(SMALL), delta = point("10 -5")).text() shouldBe "30 15 50 35"
        free.moved(rect = rect(SMALL), delta = point("-50 90")).text() shouldBe "0 80 20 100"
    }

    test("a resize keeps the middle, the proportions and the edges") {
        free.scaled(rect = rect(MIDDLE), delta = LARGE_STEP).text() shouldBe "35 35 65 65"
        free.scaled(rect = rect(MIDDLE), delta = -LARGE_STEP).text() shouldBe "45 45 55 55"
        free.scaled(rect = rect("0 0 50 100"), delta = LARGE_STEP).text() shouldBe "0 0 60 100"
        wide.scaled(rect = rect("20 30 60 50"), delta = DOUBLE_STEP).text() shouldBe "10 25 70 55"
    }

    test("a corner follows the pointer and the opposite corner stays") {
        free.pulling(corner = CropCorner.BottomRight, to = "90 80") shouldBe "20 20 90 80"
        free.pulling(corner = CropCorner.TopLeft, to = "0 10") shouldBe "0 10 40 40"
        free.pulling(corner = CropCorner.TopRight, to = "20 40") shouldBe "20 30 30 40"
        free.pulling(corner = CropCorner.BottomLeft, to = "10 50") shouldBe "10 20 40 50"
    }

    test("a picture smaller than the least size is taken as a whole") {
        val tiny = CropGeometry(ratio = null, least = Size(width = WIDE, height = LEAST))

        tiny.fitted(rect(SMALL)).text() shouldBe "0 20 100 40"
        tiny.scaled(rect = rect(SMALL), delta = LARGE_STEP).text() shouldBe "0 20 100 40"
        tiny.pulling(corner = CropCorner.BottomRight, to = "90 80") shouldBe "0 20 100 80"
    }

    test("a corner keeps the aspect ratio and the room of the picture") {
        val square = CropGeometry(ratio = 1f, least = Size(width = LEAST, height = LEAST))

        square.pulling(corner = CropCorner.BottomRight, to = "90 60") shouldBe "20 20 90 90"
        square.pulling(corner = CropCorner.BottomRight, to = "100 100") shouldBe "20 20 100 100"
    }

    test("the corner near a point is the closest within reach") {
        val area = Rect(left = 0f, top = 0f, right = PERCENT, bottom = PERCENT)

        CropCorner.near(point = Offset(x = 2f, y = 3f), rect = area, reach = 5f) shouldBe CropCorner.TopLeft
        CropCorner.near(
            point = Offset(x = PERCENT, y = PERCENT),
            rect = area,
            reach = 5f,
        ) shouldBe CropCorner.BottomRight
        CropCorner.near(point = Offset(x = PERCENT / 2f, y = PERCENT / 2f), rect = area, reach = 5f) shouldBe null
    }

    test("the picture fills the cropper in its proportions and in the middle") {
        val area = Size(width = 200f, height = PERCENT)

        pictureIn(area = area, intrinsic = Size(width = PERCENT, height = PERCENT)) shouldBe
            Rect(left = 50f, top = 0f, right = 150f, bottom = PERCENT)
        pictureIn(
            area = area,
            intrinsic = Size.Unspecified,
        ) shouldBe Rect(left = 0f, top = 0f, right = 200f, bottom = PERCENT)
        val picture = Rect(left = 0f, top = 0f, right = 200f, bottom = PERCENT)
        fractionRatio(aspectRatio = 1f, picture = picture) shouldBe picture.height / picture.width
        fractionRatio(aspectRatio = null, picture = Rect.Zero) shouldBe null
        fractionRatio(aspectRatio = 1f, picture = Rect.Zero) shouldBe null
    }

    test("the keys move and resize the crop area and shift takes the large step") {
        val keys = CropKeys(geometry = free, step = STEP, largeStep = LARGE_STEP)
        val start = rect(MIDDLE)
        val moves = listOf(Key.DirectionLeft, Key.DirectionRight, Key.DirectionUp, Key.DirectionDown)
            .map { key -> keys.next(rect = start, key = key, isShifted = false)?.text() }

        moves.joinToString(separator = ", ") shouldBe "39 40 59 60, 41 40 61 60, 40 39 60 59, 40 41 60 61"
        keys.next(rect = start, key = Key.DirectionRight, isShifted = true)?.text() shouldBe "50 40 70 60"
        val larger = listOf(
            Key.Plus,
            Key.Equals,
            Key.NumPadAdd,
        ).map { key -> keys.next(rect = start, key = key, isShifted = true)?.text() }
        val smaller = listOf(
            Key.Minus,
            Key.NumPadSubtract,
        ).map { key -> keys.next(rect = start, key = key, isShifted = true)?.text() }

        larger.toSet() shouldBe setOf("35 35 65 65")
        smaller.toSet() shouldBe setOf("45 45 55 55")
        keys.next(rect = start, key = Key.A, isShifted = false) shouldBe null
    }
})
