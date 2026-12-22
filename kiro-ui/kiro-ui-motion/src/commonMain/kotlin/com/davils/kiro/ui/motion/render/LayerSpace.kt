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

package com.davils.kiro.ui.motion.render

import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.motion.scene.LayerTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val HALF_TURN: Float = 180f

internal class LayerSpace(transform: LayerTransform, private val translation: Offset, private val pivot: Offset) {
    private val scale: Float = transform.scale
    private val radians: Float = (-transform.rotation / HALF_TURN * PI).toFloat()

    fun inside(position: Offset): Offset = pivot + turned(position - translation - pivot)

    fun turned(direction: Offset): Offset {
        if (scale == 0f) return Offset.Zero
        val turned = Offset(
            x = direction.x * cos(radians) - direction.y * sin(radians),
            y = direction.x * sin(radians) + direction.y * cos(radians),
        )
        return turned / scale
    }
}
