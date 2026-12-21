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

package com.davils.kiro.ui.components.dock

import androidx.compose.animation.core.Easing
import kotlin.math.abs

internal class DockMagnifier(private val magnification: Float, private val reach: Float, private val curve: Easing) {
    fun scaleAt(distance: Float?): Float {
        if (distance == null || reach <= 0f) return 1f
        val closeness = (1f - abs(distance) / reach).coerceIn(minimumValue = 0f, maximumValue = 1f)
        return 1f + (magnification - 1f) * curve.transform(closeness)
    }

    fun centersOf(sizes: List<Float>, gap: Float): List<Float> {
        var offset = 0f
        return sizes.map { size ->
            val center = offset + size / 2
            offset += size + gap
            center
        }
    }
}
