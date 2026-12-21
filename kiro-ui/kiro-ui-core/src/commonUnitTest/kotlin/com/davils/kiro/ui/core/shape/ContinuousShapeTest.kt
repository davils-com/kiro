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

package com.davils.kiro.ui.core.shape

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private val density = Density(density = 2f)

private val size = Size(width = 400f, height = 200f)

private val clockwise: List<Float> = listOf(4f, 6f, 8f, 2f)

private val mirrored: List<Float> = listOf(2f, 8f, 6f, 4f)

class ContinuousShapeTest : FunSpec({
    context("a continuous shape") {
        test("gives every corner the one radius it was made with") {
            val shape = ContinuousShape(radius = 8.dp)

            shape shouldBe ContinuousShape(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 8.dp)
            shape.smoothing shouldBe ContinuousShape.DEFAULT_SMOOTHING
        }

        test("measures its corners clockwise from the top right, in pixels") {
            val shape = ContinuousShape(
                topStart = 1.dp,
                topEnd = 2.dp,
                bottomEnd = 3.dp,
                bottomStart = 4.dp,
                smoothing = 0f,
            )

            val corners = shape.corners(size = size, layoutDirection = LayoutDirection.Ltr, density = density)

            corners.map { corner -> corner.extent } shouldBe clockwise
        }

        test("mirrors its corners where text runs from right to left") {
            val shape = ContinuousShape(
                topStart = 1.dp,
                topEnd = 2.dp,
                bottomEnd = 3.dp,
                bottomStart = 4.dp,
                smoothing = 0f,
            )

            val corners = shape.corners(size = size, layoutDirection = LayoutDirection.Rtl, density = density)

            corners.map { corner -> corner.extent } shouldBe mirrored
        }

        test("never lets a corner reach past the middle of the shorter side") {
            val shape = ContinuousShape(radius = 500.dp)

            val corners = shape.corners(size = size, layoutDirection = LayoutDirection.Ltr, density = density)

            corners.map { corner -> corner.extent }.distinct() shouldBe listOf(size.minDimension / 2)
        }

        test("equals its copy, differs from a changed copy and describes itself") {
            val shape = ContinuousShape(radius = 8.dp)

            shape.copy() shouldBe shape
            shape.copy().hashCode() shouldBe shape.hashCode()
            shape.copy(smoothing = 0f) shouldNotBe shape
            shape.copy(topStart = 0.dp, topEnd = 1.dp, bottomEnd = 2.dp, bottomStart = 3.dp) shouldNotBe shape
            shape.equals(Any()) shouldBe false
            "$shape" shouldBe "ContinuousShape(topStart=8.0.dp, topEnd=8.0.dp, bottomEnd=8.0.dp, " +
                "bottomStart=8.0.dp, smoothing=0.6)"
        }
    }
})
