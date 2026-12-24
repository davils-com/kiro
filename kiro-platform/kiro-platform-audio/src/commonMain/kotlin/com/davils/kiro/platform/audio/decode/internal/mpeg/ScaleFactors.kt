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

import com.davils.kiro.platform.audio.decode.internal.BitReader

internal class ScaleFactors {
    val values: IntArray = IntArray(MOST)
    val highest: IntArray = IntArray(MOST)
    var hasBoost: Boolean = false
        private set

    fun readFull(reader: BitReader, granule: Granule, shared: BooleanArray, earlier: ScaleFactors?) {
        hasBoost = granule.hasBoost
        val sizes = intArrayOf(firstSizes[granule.scaleCode], secondSizes[granule.scaleCode])
        highest.fill(FULL_HIGHEST)
        if (granule.isShort) {
            val first = MIXED_FIRST.takeIf { granule.isMixed } ?: SHORT_HALF
            fill(reader = reader, start = 0, count = first, bits = sizes[0])
            fill(reader = reader, start = first, count = SHORT_HALF, bits = sizes[1])
            clear(first + SHORT_HALF)
            return
        }
        groups.zipWithNext().forEachIndexed { index, [start, end] ->
            val source = earlier.takeIf { shared[index] }
            val kept = source?.values ?: values
            for (band in start..<end) values[band] = kept[band]
            if (source == null) fill(reader = reader, start = start, count = end - start, bits = sizes[index / 2])
        }
        clear(groups.last())
    }

    fun readHalf(reader: BitReader, granule: Granule, isIntensity: Boolean) {
        val plan = HalfPlan.of(code = granule.scaleCode, isIntensity = isIntensity)
        hasBoost = plan.hasBoost
        val kind = 2.takeIf { granule.isShort && granule.isMixed } ?: 1.takeIf { granule.isShort } ?: 0
        var start = 0
        plan.countsOf(kind).forEachIndexed { part, count ->
            val bits = plan.sizes[part]
            highest.fill(element = (1 shl bits) - 1, fromIndex = start, toIndex = start + count)
            if (bits == 0) highest.fill(element = -1, fromIndex = start, toIndex = start + count)
            fill(reader = reader, start = start, count = count, bits = bits)
            start += count
        }
        clear(start)
    }

    private fun fill(reader: BitReader, start: Int, count: Int, bits: Int) {
        for (index in start..<start + count) values[index] = reader.bits(bits)
    }

    private fun clear(start: Int) {
        values.fill(element = 0, fromIndex = start, toIndex = MOST)
    }

    private companion object {
        const val MOST: Int = 40
        const val FULL_HIGHEST: Int = 7
        const val SHORT_HALF: Int = 18
        const val MIXED_FIRST: Int = 17
        val firstSizes: List<Int> = listOf(0, 0, 0, 0, 3, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4)
        val secondSizes: List<Int> = listOf(0, 1, 2, 3, 0, 1, 2, 3, 1, 2, 3, 1, 2, 3, 2, 3)
        val groups: List<Int> = listOf(0, 6, 11, 16, 21)
    }
}
