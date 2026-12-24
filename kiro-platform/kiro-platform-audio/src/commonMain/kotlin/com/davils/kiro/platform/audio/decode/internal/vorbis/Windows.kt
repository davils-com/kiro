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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import kotlin.math.PI
import kotlin.math.sin

internal class Windows(shortSize: Int, longSize: Int) {
    private val short = slopeOf(shortSize / 2)
    private val long = slopeOf(longSize / 2)

    fun apply(samples: FloatArray, isLongLeft: Boolean, isLongRight: Boolean) {
        val left = long.takeIf { isLongLeft } ?: short
        val right = long.takeIf { isLongRight } ?: short
        val quarter = samples.size / QUARTERS
        val leftStart = quarter - left.size / 2
        val rightStart = samples.size - quarter - right.size / 2
        samples.fill(element = 0f, fromIndex = 0, toIndex = leftStart)
        for (index in left.indices) samples[leftStart + index] *= left[index]
        for (index in right.indices) samples[rightStart + index] *= right[right.lastIndex - index]
        samples.fill(element = 0f, fromIndex = rightStart + right.size, toIndex = samples.size)
    }

    private fun slopeOf(size: Int): FloatArray = FloatArray(size) { index ->
        val inner = sin((index + HALF) / size * PI / 2)
        sin(PI / 2 * inner * inner).toFloat()
    }

    private companion object {
        const val QUARTERS: Int = 4
        const val HALF: Double = 0.5
    }
}
