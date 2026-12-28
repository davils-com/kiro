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

package com.davils.kiro.ui.components.chart.polar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private const val OUTER: Float = 100f
private const val INNER: Float = 50f
private const val GAP: Float = 4f
private const val QUARTER: Float = 90f
private const val FULL_TURN: Int = 360
private const val STEPS: Int = 400
private const val CLOSE: Float = 0.6f

private fun pointsOf(path: Path): List<Offset> {
    val measure = PathMeasure()
    measure.setPath(path, forceClosed = true)
    return List(STEPS) { index -> measure.getPosition(measure.length * index / STEPS) }
}

private fun slice(inner: Float): List<Offset> = pointsOf(
    PolarMath.gapped(
        center = Offset.Zero,
        inner = inner,
        outer = OUTER,
        start = GAP / 2,
        sweep = QUARTER - GAP,
        gap = GAP,
    ),
)

private val half: Float = OUTER * sin(GAP * PI / FULL_TURN).toFloat()

private fun edgeOf(points: List<Offset>, from: Float, reach: Float): List<Offset> =
    points.filter { point -> point.x in from..OUTER - half && abs(point.y) < reach }

class PieGapTest : FunSpec({
    context("the gap between two slices") {
        test("is as wide at the hole as at the edge") {
            val along = edgeOf(points = slice(INNER), from = INNER + half, reach = INNER / 2)

            along.isEmpty() shouldBe false
            along.forEach { point -> abs(point.y) shouldBe (half plusOrMinus CLOSE) }
        }

        test("is as wide at the center of a pie without a hole") {
            val along = edgeOf(points = slice(inner = 0f), from = half * 2, reach = half * 2)

            along.isEmpty() shouldBe false
            along.forEach { point -> abs(point.y) shouldBe (half plusOrMinus CLOSE) }
        }

        test("is missing without a gap") {
            val path = PolarMath.gapped(
                center = Offset.Zero,
                inner = INNER,
                outer = OUTER,
                start = 0f,
                sweep = QUARTER,
                gap = 0f,
            )

            pointsOf(path).minOf { point -> abs(point.y) } shouldBe (0f plusOrMinus CLOSE)
        }
    }
})
