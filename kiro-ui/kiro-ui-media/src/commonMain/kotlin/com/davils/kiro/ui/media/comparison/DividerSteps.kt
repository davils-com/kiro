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

package com.davils.kiro.ui.media.comparison

import androidx.compose.ui.input.key.Key

internal class DividerSteps(private val step: Float, private val largeStep: Float) {
    fun next(value: Float, key: Key, isShifted: Boolean, isRtl: Boolean): Float? {
        val forward = 1f.takeIf { !isRtl } ?: -1f
        val stride = largeStep.takeIf { isShifted } ?: step
        val targets = mapOf(
            Key.DirectionRight to value + stride * forward,
            Key.DirectionLeft to value - stride * forward,
            Key.PageUp to value + largeStep,
            Key.PageDown to value - largeStep,
            Key.MoveHome to 0f,
            Key.MoveEnd to 1f,
        )
        return targets[key]?.coerceIn(minimumValue = 0f, maximumValue = 1f)
    }
}

internal fun fractionOf(x: Float, width: Float, isRtl: Boolean): Float {
    if (width <= 0f) return 0f
    val fraction = (x / width).coerceIn(minimumValue = 0f, maximumValue = 1f)
    return (1f - fraction).takeIf { isRtl } ?: fraction
}
