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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val HALF_TURN_DEGREES: Double = 180.0

private const val FULL: Float = 360f

private const val CLOSED_FROM: Float = 359.9f
private const val RIGHT_ANGLE: Float = 90f

internal object PolarMath {
    fun degreesOf(center: Offset, position: Offset): Float {
        val delta = position - center
        val degrees = (atan2(y = -delta.y, x = delta.x).toDouble() * HALF_TURN_DEGREES / PI).toFloat()
        return (degrees + FULL) % FULL
    }

    fun pointOf(center: Offset, radius: Float, degrees: Float): Offset {
        val radians = degrees.toDouble() * PI / HALF_TURN_DEGREES
        return Offset(x = center.x + radius * cos(radians).toFloat(), y = center.y - radius * sin(radians).toFloat())
    }

    fun sector(center: Offset, inner: Float, outer: Float, start: Float, sweep: Float): Path {
        if (sweep >= CLOSED_FROM) return ring(center = center, inner = inner, outer = outer)
        return slice(center = center, inner = inner, outer = outer, start = start, sweep = sweep)
    }

    private fun slice(center: Offset, inner: Float, outer: Float, start: Float, sweep: Float): Path {
        val path = Path()
        path.arcTo(
            rect = square(center, outer),
            startAngleDegrees = -start,
            sweepAngleDegrees = -sweep,
            forceMoveTo = true,
        )
        if (inner <= 0f) {
            path.lineTo(x = center.x, y = center.y)
            path.close()
            return path
        }
        path.arcTo(
            rect = square(center, inner),
            startAngleDegrees = -(start + sweep),
            sweepAngleDegrees = sweep,
            forceMoveTo = false,
        )
        path.close()
        return path
    }

    fun gapped(center: Offset, inner: Float, outer: Float, start: Float, sweep: Float, gap: Float): Path {
        if (gap <= 0f || sweep >= CLOSED_FROM) {
            return sector(center = center, inner = inner, outer = outer, start = start, sweep = sweep)
        }
        val whole = sweep + gap
        val from = start - gap / 2
        val half = outer * sin(radiansOf(gap / 2)).toFloat()
        val inset = degreesOfArc(opposite = half, radius = inner)
        val path = Path()
        path.arcTo(
            rect = square(center, outer),
            startAngleDegrees = -start,
            sweepAngleDegrees = -sweep,
            forceMoveTo = true,
        )
        if (inset * 2 < whole) {
            path.arcTo(
                rect = square(center, inner),
                startAngleDegrees = -(from + whole - inset),
                sweepAngleDegrees = whole - inset * 2,
                forceMoveTo = false,
            )
        }
        if (inset * 2 >= whole) {
            val reach = half / sin(radiansOf(minOf(a = whole / 2, b = RIGHT_ANGLE))).toFloat()
            val tip = pointOf(center = center, radius = minOf(a = reach, b = outer), degrees = from + whole / 2)
            path.lineTo(x = tip.x, y = tip.y)
        }
        path.close()
        return path
    }

    private fun radiansOf(degrees: Float): Double = degrees.toDouble() * PI / HALF_TURN_DEGREES

    private fun degreesOfArc(opposite: Float, radius: Float): Float {
        if (radius <= opposite) return FULL
        return (asin((opposite / radius).toDouble()) * HALF_TURN_DEGREES / PI).toFloat()
    }

    private fun ring(center: Offset, inner: Float, outer: Float): Path {
        val path = Path()
        path.fillType = PathFillType.EvenOdd
        path.addOval(square(center, outer))
        if (inner > 0f) path.addOval(square(center, inner))
        return path
    }

    fun square(center: Offset, radius: Float): Rect = Rect(
        center - Offset(radius, radius),
        Size(radius * 2, radius * 2),
    )

    fun contains(start: Float, sweep: Float, degrees: Float): Boolean {
        val relative = ((degrees - start) % FULL + FULL) % FULL
        return relative <= sweep
    }
}
