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

package com.davils.kiro.platform.audio.decode.internal.mpeg

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.tan

internal class JointStereo(private val left: FloatArray, private val right: FloatArray, private val head: MpegHead) {
    private val found = BooleanArray(Bands.WINDOWS)
    private var hasLong = false

    fun apply(slots: List<Slot>, factors: ScaleFactors, scaleCode: Int) {
        for (index in slots.indices.reversed()) {
            val slot = slots[index]
            val source = index.takeIf { place -> place < slots.size - strideOf(slot) } ?: (index - strideOf(slot))
            val place = factors.values[source]
            val isLegal = place != factors.highest[source]
            val isSpread = head.isIntensity && isSilent(slot) && isLegal
            if (isSpread) spread(slot = slot, place = place, scale = scaleCode and 1)
            if (!isSpread && head.isMiddleSide) separate(slot)
        }
    }

    private fun strideOf(slot: Slot): Int = 1.takeIf { slot.isLong } ?: Bands.WINDOWS

    private fun isSilent(slot: Slot): Boolean {
        val isPassed = found.getOrNull(slot.window) ?: found.any { window -> window }
        if (hasLong || isPassed) return false
        val isEmpty = (slot.start..<slot.end).all { line -> right[line] == 0f }
        if (!isEmpty && slot.isLong) hasLong = true
        if (!isEmpty && !slot.isLong) found[slot.window] = true
        return isEmpty
    }

    private fun spread(slot: Slot, place: Int, scale: Int) {
        val [toLeft, toRight] = fullRatio(place).takeIf { head.isFull } ?: halfRatio(place = place, scale = scale)
        for (line in slot.start..<slot.end) {
            val value = left[line]
            left[line] = value * toLeft
            right[line] = value * toRight
        }
    }

    private fun separate(slot: Slot) {
        for (line in slot.start..<slot.end) {
            val middle = left[line]
            val side = right[line]
            left[line] = (middle + side) * HALF_POWER
            right[line] = (middle - side) * HALF_POWER
        }
    }

    private companion object {
        const val LAST_PLACE: Int = 6
        const val PLACES: Double = 12.0
        const val QUARTER: Double = 0.25
        val HALF_POWER: Float = sqrt(0.5f)

        fun fullRatio(place: Int): Pair<Float, Float> {
            if (place >= LAST_PLACE) return 1f to 0f
            val ratio = tan(place * PI / PLACES)
            return (ratio / (1 + ratio)).toFloat() to (1 / (1 + ratio)).toFloat()
        }

        fun halfRatio(place: Int, scale: Int): Pair<Float, Float> {
            val ratio = 2.0.pow(-((place + 1) / 2 shl scale) * QUARTER).toFloat()
            return (ratio to 1f).takeIf { place % 2 == 1 } ?: (1f to ratio)
        }
    }
}
