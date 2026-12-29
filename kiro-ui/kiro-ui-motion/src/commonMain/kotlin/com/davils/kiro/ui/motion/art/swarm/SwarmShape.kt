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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

internal class SwarmShape(val capacity: Int) {
    val x: FloatArray = FloatArray(size = capacity)
    val y: FloatArray = FloatArray(size = capacity)
    val z: FloatArray = FloatArray(size = capacity)
    val alpha: FloatArray = FloatArray(size = capacity)
    val arrival: FloatArray = FloatArray(size = capacity)
    private val colors = LongArray(size = capacity)

    var count: Int = 0
    var center: Offset = Offset.Zero
    var size: Float = 0f
    var scale: Float = 1f
    var yaw: Float = 0f
    var glow: Color = Color.Transparent
    var symbols: String? = null

    fun colorAt(index: Int): Color = Color(value = colors[index].toULong())

    fun paint(index: Int, color: Color) {
        colors[index] = color.value.toLong()
    }

    fun move(index: Int, x: Float, y: Float, z: Float) {
        this.x[index] = x
        this.y[index] = y
        this.z[index] = z
    }

    fun copy(): SwarmShape {
        val copy = SwarmShape(capacity = count)
        x.copyInto(destination = copy.x, endIndex = count)
        y.copyInto(destination = copy.y, endIndex = count)
        z.copyInto(destination = copy.z, endIndex = count)
        alpha.copyInto(destination = copy.alpha, endIndex = count)
        arrival.copyInto(destination = copy.arrival, endIndex = count)
        colors.copyInto(destination = copy.colors, endIndex = count)
        copy.count = count
        copy.center = center
        copy.size = size
        copy.scale = scale
        copy.yaw = yaw
        copy.glow = glow
        copy.symbols = symbols
        return copy
    }
}
