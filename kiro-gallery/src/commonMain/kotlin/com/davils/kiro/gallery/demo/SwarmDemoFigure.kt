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

package com.davils.kiro.gallery.demo

import com.davils.kiro.ui.motion.art.swarm.SwarmFigure
import com.davils.kiro.ui.motion.art.swarm.SwarmPoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.seconds

private const val POINTS: Int = 900
private const val GOLDEN_ANGLE: Double = 2.399963229728653
private const val TURN: Double = PI * 2
private const val RADIUS: Double = 0.68
private const val THICKNESS: Double = 0.3
private const val WINDINGS: Int = 31
private const val TILT: Float = 28f

internal enum class SwarmDemoFigure(val figure: SwarmFigure) {
    Globe(figure = SwarmFigure(points = List(size = POINTS, init = ::globePoint), pitch = TILT, spin = 24.seconds)),
    Ring(figure = SwarmFigure(points = List(size = POINTS, init = ::ringPoint), pitch = TILT * 2, spin = 24.seconds)),
}

private fun globePoint(index: Int): SwarmPoint {
    val height = 1.0 - 2.0 * (index + 1.0 / 2) / POINTS
    val radius = sqrt(1.0 - height * height)
    val angle = index * GOLDEN_ANGLE
    return pointOf(x = cos(angle) * radius, y = height, z = sin(angle) * radius, index = index)
}

private fun ringPoint(index: Int): SwarmPoint {
    val around = index * TURN / POINTS
    val across = index * TURN * WINDINGS / POINTS
    val radius = RADIUS + cos(across) * THICKNESS
    return pointOf(x = cos(around) * radius, y = sin(across) * THICKNESS, z = sin(around) * radius, index = index)
}

private fun pointOf(x: Double, y: Double, z: Double, index: Int): SwarmPoint = SwarmPoint(
    x = x.toFloat(),
    y = y.toFloat(),
    z = z.toFloat(),
    tone = index.toFloat() / POINTS,
)
