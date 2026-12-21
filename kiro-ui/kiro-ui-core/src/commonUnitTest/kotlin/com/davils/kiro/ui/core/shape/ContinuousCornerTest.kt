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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlin.math.pow

private const val RADIUS: Float = 10f

private const val ROOM: Float = 100f

private const val NARROW: Float = 16f

private const val SMOOTH: Float = 0.6f

private const val CIRCLE: Float = 2f

private const val SOFTEST: Float = 4f

private const val CLOSE: Float = 0.001f

private const val BEYOND: Float = 7f

private fun cornerOf(smoothing: Float, radius: Float = RADIUS, limit: Float = ROOM): ContinuousCorner =
    ContinuousCorner.of(radius = radius, limit = limit, smoothing = smoothing)

private fun sagOf(corner: ContinuousCorner): Float = corner.extent * (1f - CIRCLE.pow(-1f / corner.exponent))

class ContinuousCornerTest : FunSpec({
    context("a corner") {
        test("is the arc of a circle without smoothing") {
            val corner = cornerOf(smoothing = 0f)

            corner.extent shouldBe (RADIUS plusOrMinus CLOSE)
            corner.exponent shouldBe (CIRCLE plusOrMinus CLOSE)
        }

        test("reaches further along its edges the smoother it is and cuts as deep as the circle") {
            val circle = cornerOf(smoothing = 0f)
            val smooth = cornerOf(smoothing = SMOOTH)
            val smoothest = cornerOf(smoothing = 1f)

            smooth.extent shouldBeGreaterThan circle.extent
            smoothest.extent shouldBeGreaterThan smooth.extent
            smoothest.exponent shouldBe (SOFTEST plusOrMinus CLOSE)
            sagOf(smooth) shouldBe (sagOf(circle) plusOrMinus CLOSE)
        }

        test("falls back towards a circle where the surface is too small for its reach") {
            val pill = cornerOf(smoothing = SMOOTH, radius = ROOM, limit = NARROW)

            pill.extent shouldBe NARROW
            pill.exponent shouldBe (CIRCLE plusOrMinus CLOSE)
        }

        test("is sharp without a radius or without room") {
            cornerOf(smoothing = SMOOTH, radius = 0f) shouldBe ContinuousCorner.Sharp
            cornerOf(smoothing = SMOOTH, limit = 0f) shouldBe ContinuousCorner.Sharp
        }

        test("takes a smoothing outside its range as the nearest end of it") {
            cornerOf(smoothing = BEYOND) shouldBe cornerOf(smoothing = 1f)
            cornerOf(smoothing = -1f).exponent shouldBe (CIRCLE plusOrMinus CLOSE)
        }

        test("equals a corner of the same reach and curve, and describes itself") {
            val corner = ContinuousCorner(extent = SOFTEST, exponent = CIRCLE)

            corner shouldBe ContinuousCorner(extent = SOFTEST, exponent = CIRCLE)
            corner.hashCode() shouldBe ContinuousCorner(extent = SOFTEST, exponent = CIRCLE).hashCode()
            (corner == ContinuousCorner(extent = RADIUS, exponent = CIRCLE)) shouldBe false
            (corner == ContinuousCorner(extent = SOFTEST, exponent = SOFTEST)) shouldBe false
            corner.equals(Any()) shouldBe false
            "$corner" shouldBe "ContinuousCorner(extent=4.0, exponent=2.0)"
        }
    }
})
