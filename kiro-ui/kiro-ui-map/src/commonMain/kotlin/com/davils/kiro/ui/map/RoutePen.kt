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

package com.davils.kiro.ui.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import kotlin.math.floor

internal class RoutePen(private val path: Path, private val camera: MapCamera, private val size: Size) {
    fun draw(xs: DoubleArray, ys: DoubleArray, world: Int) {
        var last: Double? = null
        for (index in 1 until xs.size) {
            val home = floor(xs[index - 1])
            val shift = world - home
            if (home != last) {
                val start = pointOf(x = xs[index - 1] + shift, y = ys[index - 1])
                path.moveTo(x = start.x, y = start.y)
            }
            val end = pointOf(x = xs[index] + shift, y = ys[index])
            path.lineTo(x = end.x, y = end.y)
            last = home
        }
    }

    private fun pointOf(x: Double, y: Double): Offset = Offset(
        x = camera.placeXOf(worldX = x, width = size.width),
        y = camera.screenYOf(worldY = y, height = size.height),
    )
}
