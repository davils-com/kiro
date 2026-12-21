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

package com.davils.kiro.ui.components.dial

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

internal const val FULL_TURN: Float = 360f
private const val HALF_TURN: Float = 180f

internal class DialGeometry(val startAngle: Float, val sweepAngle: Float) {
    fun fractionAt(position: Offset, center: Offset): Float {
        val radians = atan2(y = position.y - center.y, x = position.x - center.x)
        val turned = (degreesOf(radians) - startAngle).mod(FULL_TURN)
        if (turned <= sweepAngle) return turned / sweepAngle
        val isNearEnd = turned - sweepAngle < (FULL_TURN - sweepAngle) / 2f
        return 1f.takeIf { isNearEnd } ?: 0f
    }

    fun angleOf(fraction: Float): Float = startAngle + fraction * sweepAngle

    fun pointOf(fraction: Float, center: Offset, radius: Float): Offset {
        val radians = radiansOf(angleOf(fraction))
        return Offset(x = center.x + cos(radians) * radius, y = center.y + sin(radians) * radius)
    }

    override fun equals(other: Any?): Boolean =
        other is DialGeometry && startAngle == other.startAngle && sweepAngle == other.sweepAngle

    override fun hashCode(): Int = listOf(startAngle, sweepAngle).hashCode()
}

private fun degreesOf(radians: Float): Float = radians * HALF_TURN / PI.toFloat()

private fun radiansOf(degrees: Float): Float = degrees * PI.toFloat() / HALF_TURN
