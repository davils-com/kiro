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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.observed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val WIDTH: Float = 200f

private const val HEIGHT: Float = 100f

private const val CLOSE: Float = 0.01f

private const val PROBE: Float = 0.25f

private val density = Density(density = 1f)

private val size = Size(width = WIDTH, height = HEIGHT)

private val middle = Offset(x = WIDTH / 2, y = HEIGHT / 2)

private val topLeft = Offset(x = 1f, y = 1f)

private val topRight = Offset(x = WIDTH - 1f, y = 1f)

private val bottomRight = Offset(x = WIDTH - 1f, y = HEIGHT - 1f)

private val bottomLeft = Offset(x = 1f, y = HEIGHT - 1f)

private val insideTheArc = Offset(x = 8f, y = 8f)

private val outsideTheArc = Offset(x = 6f, y = 6f)

private val whereOnlyASmoothCornerHasBegun = Offset(x = 20f, y = 0.7f)

private val oneRoundCorner =
    ContinuousShape(topStart = 0.dp, topEnd = 24.dp, bottomEnd = 0.dp, bottomStart = 0.dp)

private fun pathOf(shape: ContinuousShape, direction: LayoutDirection): Path {
    val outline = shape.createOutline(size = size, layoutDirection = direction, density = density)
    return outline.shouldBeInstanceOf<Outline.Generic>().path
}

private fun Path.holds(point: Offset): Boolean {
    val probe = Path().apply { addRect(Rect(center = point, radius = PROBE)) }
    val cut = Path().apply { op(path1 = probe, path2 = this@holds, operation = PathOperation.Intersect) }
    return !cut.isEmpty
}

private fun heldWhileComposing(
    shape: ContinuousShape,
    points: List<Offset>,
    direction: LayoutDirection = LayoutDirection.Ltr,
): List<Boolean> = observed(initial = emptyList()) { observe ->
    val path = pathOf(shape = shape, direction = direction)
    observe(points.map { point -> path.holds(point) })
}

private fun boundsOf(shape: ContinuousShape): Rect = observed(initial = Rect.Zero) { observe ->
    observe(pathOf(shape = shape, direction = LayoutDirection.Ltr).getBounds())
}

class ContinuousOutlineTest : FunSpec({
    context("the outline of a continuous shape") {
        test("fills the bounds of the surface and leaves out its corners") {
            val shape = ContinuousShape(radius = 24.dp)
            val bounds = boundsOf(shape)
            val points = listOf(middle, topLeft, topRight, bottomRight, bottomLeft)

            bounds.left shouldBe (0f plusOrMinus CLOSE)
            bounds.top shouldBe (0f plusOrMinus CLOSE)
            bounds.right shouldBe (WIDTH plusOrMinus CLOSE)
            bounds.bottom shouldBe (HEIGHT plusOrMinus CLOSE)
            heldWhileComposing(shape, points) shouldBe listOf(true, false, false, false, false)
        }

        test("cuts a smooth corner as deep as a circle of the same radius and starts it earlier") {
            val points = listOf(insideTheArc, outsideTheArc, whereOnlyASmoothCornerHasBegun)
            val round = ContinuousShape(radius = 24.dp, smoothing = 0f)
            val smooth = ContinuousShape(radius = 24.dp, smoothing = 1f)

            heldWhileComposing(round, points) shouldBe listOf(true, false, true)
            heldWhileComposing(smooth, points) shouldBe listOf(true, false, false)
        }

        test("keeps a corner without a radius sharp") {
            val points = listOf(topLeft, topRight, bottomRight)

            heldWhileComposing(oneRoundCorner, points) shouldBe listOf(true, false, true)
        }

        test("mirrors its corners where text runs from right to left") {
            val points = listOf(topLeft, topRight)

            heldWhileComposing(oneRoundCorner, points, direction = LayoutDirection.Rtl) shouldBe listOf(false, true)
        }
    }
})
