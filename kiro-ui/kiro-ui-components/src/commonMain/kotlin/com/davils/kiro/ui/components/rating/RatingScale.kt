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

package com.davils.kiro.ui.components.rating

import com.davils.kiro.ui.components.primitive.number.within
import kotlin.math.floor
import kotlin.math.roundToInt

private const val HALF: Float = 0.5f

internal class RatingScale(max: Int, val isHalfAllowed: Boolean) {
    val max: Int = max.coerceAtLeast(minimumValue = 0)

    val step: Float get() = HALF.takeIf { isHalfAllowed } ?: 1f

    val steps: Int get() = ((max / step).roundToInt() - 1).coerceAtLeast(minimumValue = 0)

    fun snapped(value: Float): Float {
        val stepped = (limited(value) / step).roundToInt() * step
        return limited(stepped)
    }

    fun limited(value: Float): Float = value.within(0f..max.toFloat())

    fun at(position: Float, star: Float, gap: Float): Float {
        val pitch = star + gap
        val index = floor(position / pitch)
        val within = (position - index * pitch) / star
        val part = HALF.takeIf { isHalfAllowed && within < HALF } ?: 1f
        return limited(snapped(index + part).coerceAtLeast(minimumValue = step))
    }

    fun chosen(current: Float, target: Float, isClearable: Boolean): Float {
        if (isClearable && target == current) return 0f
        return target
    }
}
