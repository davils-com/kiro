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

internal class Granule(reader: BitReader, head: MpegHead) {
    val size: Int = reader.bits(SIZE_BITS)
    val pairs: Int = reader.bits(PAIR_BITS).coerceAtMost(MOST_PAIRS)
    val gain: Int = reader.bits(GAIN_BITS)
    val scaleCode: Int = reader.bits(FULL_CODE_BITS.takeIf { head.isFull } ?: HALF_CODE_BITS)

    private val isSwitched = reader.bit() == 1

    val kind: Int = reader.bits(KIND_BITS.takeIf { isSwitched } ?: 0)
    val isMixed: Boolean = isSwitched && reader.bit() == 1
    val tables: IntArray = IntArray(REGIONS.takeUnless { isSwitched } ?: 2) { reader.bits(TABLE_BITS) }
    val windowGains: IntArray = IntArray(REGIONS) { reader.bits(WINDOW_GAIN_BITS.takeIf { isSwitched } ?: 0) }
    val regionEnds: IntArray = regionsOf(reader = reader, bands = Bands.of(head.rateIndex))
    val hasBoost: Boolean = head.isFull && reader.bit() == 1
    val isCoarse: Boolean = reader.bit() == 1
    val hasFlatQuads: Boolean = reader.bit() == 1

    val isShort: Boolean get() = kind == SHORT

    private fun regionsOf(reader: BitReader, bands: Bands): IntArray {
        if (isSwitched) return switchedRegions(bands)
        val first = reader.bits(FIRST_REGION_BITS) + 1
        val second = first + reader.bits(SECOND_REGION_BITS) + 1
        return intArrayOf(bands.long[first], bands.long[second.coerceAtMost(Bands.LONG_COUNT)], MpegHead.GRANULE)
    }

    private fun switchedRegions(bands: Bands): IntArray {
        val short = bands.short[SHORT_BANDS] * Bands.WINDOWS
        return intArrayOf(short.takeIf { kind == SHORT } ?: bands.long[LONG_BANDS], MpegHead.GRANULE)
    }

    private companion object {
        const val SHORT: Int = 2
        const val SIZE_BITS: Int = 12
        const val PAIR_BITS: Int = 9
        const val GAIN_BITS: Int = 8
        const val FULL_CODE_BITS: Int = 4
        const val HALF_CODE_BITS: Int = 9
        const val KIND_BITS: Int = 2
        const val TABLE_BITS: Int = 5
        const val WINDOW_GAIN_BITS: Int = 3
        const val FIRST_REGION_BITS: Int = 4
        const val SECOND_REGION_BITS: Int = 3
        const val REGIONS: Int = 3
        const val LONG_BANDS: Int = 8
        const val SHORT_BANDS: Int = 3
        const val MOST_PAIRS: Int = 288
    }
}
