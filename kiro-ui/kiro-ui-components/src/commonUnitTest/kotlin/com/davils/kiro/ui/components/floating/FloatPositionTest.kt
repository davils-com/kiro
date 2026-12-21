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

package com.davils.kiro.ui.components.floating

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HALF: Float = 0.5f
private const val INWARD: Int = 3

class FloatPositionTest : FunSpec({
    val content = IntSize(width = 100, height = 60)
    val floating = IntSize(width = 20, height = 10)
    val centered = FloatPosition(outside = HALF, offset = IntOffset.Zero)

    fun FloatPosition.at(placement: FloatPlacement): String {
        val position = of(placement = placement, content = content, floating = floating)
        return "${position.x} ${position.y}"
    }

    test("centers the element on the corner or the edge of each placement") {
        centered.at(FloatPlacement.TopStart) shouldBe "-10 -5"
        centered.at(FloatPlacement.TopCenter) shouldBe "40 -5"
        centered.at(FloatPlacement.TopEnd) shouldBe "90 -5"
        centered.at(FloatPlacement.CenterStart) shouldBe "-10 25"
        centered.at(FloatPlacement.Center) shouldBe "40 25"
        centered.at(FloatPlacement.CenterEnd) shouldBe "90 25"
        centered.at(FloatPlacement.BottomStart) shouldBe "-10 55"
        centered.at(FloatPlacement.BottomCenter) shouldBe "40 55"
        centered.at(FloatPlacement.BottomEnd) shouldBe "90 55"
    }

    test("keeps the element inside or puts it outside by the fraction") {
        FloatPosition(outside = 0f, offset = IntOffset.Zero).at(FloatPlacement.TopEnd) shouldBe "80 0"
        FloatPosition(outside = 1f, offset = IntOffset.Zero).at(FloatPlacement.BottomStart) shouldBe "-20 60"
    }

    test("moves the element towards the middle by the offsets, except along a centered axis") {
        val moved = FloatPosition(outside = HALF, offset = IntOffset(x = INWARD, y = INWARD))

        moved.at(FloatPlacement.TopEnd) shouldBe "87 -2"
        moved.at(FloatPlacement.BottomStart) shouldBe "-7 52"
        moved.at(FloatPlacement.Center) shouldBe "40 25"
    }
})
