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

package com.davils.kiro.ui.motion.art.swarm

import kotlin.math.cos
import kotlin.math.sin

internal const val POINTS: Int = 240

private const val RING: Float = 0.8f
private const val SQUARE: Int = 15

internal fun ring(count: Int = POINTS): SwarmFigure {
    val points = List(count) { index ->
        val angle = index * TAU / count
        SwarmPoint(x = cos(angle) * RING, y = sin(angle) * RING, z = sin(angle * 2f), tone = index.toFloat() / count)
    }
    return SwarmFigure(points)
}

internal fun square(): SwarmFigure {
    val points = List(POINTS) { index ->
        SwarmPoint(
            x = index % SQUARE * 2f / SQUARE - 1f,
            y = index / SQUARE * 2f / SQUARE - 1f,
            tone = index.toFloat() / POINTS,
        )
    }
    return SwarmFigure(points)
}
