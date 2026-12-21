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
import androidx.compose.ui.graphics.Path
import kotlin.math.abs

private const val HALF: Float = 0.5f
private const val THREE: Float = 3f

internal class EdgeCurve(val start: Offset, val end: Offset, curve: Float) {
    private val reach = maxOf(a = abs(end.x - start.x) * HALF, b = curve)
    val first: Offset = Offset(x = start.x + reach, y = start.y)
    val second: Offset = Offset(x = end.x - reach, y = end.y)

    fun pointAt(fraction: Float): Offset {
        val t = fraction.coerceIn(minimumValue = 0f, maximumValue = 1f)
        val rest = 1f - t
        val a = rest * rest * rest
        val b = THREE * rest * rest * t
        val c = THREE * rest * t * t
        val d = t * t * t
        return start * a + first * b + second * c + end * d
    }

    fun pathInto(path: Path) {
        path.reset()
        path.moveTo(x = start.x, y = start.y)
        path.cubicTo(x1 = first.x, y1 = first.y, x2 = second.x, y2 = second.y, x3 = end.x, y3 = end.y)
    }
}
