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

package com.davils.kiro.platform.audio.decode.internal.system.measure

import com.davils.kiro.platform.audio.decode.internal.BitReader
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal object AdtsFrames {
    private const val HEAD: Int = 7
    private const val FULL: Int = 0xFF
    private const val SYNC: Int = 0xF0
    private const val SYNC_MASK: Int = 0xF6
    private const val PROFILE_BITS: Int = 18
    private const val RATE_BITS: Int = 4
    private const val LAYOUT_BITS: Int = 3
    private const val FLAG_BITS: Int = 4
    private const val SIZE_BITS: Int = 13
    private const val FULLNESS_BITS: Int = 11
    private const val COUNT_BITS: Int = 2

    fun measure(bytes: ByteArray): Measure? {
        if (!isFrame(bytes = bytes, at = 0)) return null
        var seconds = 0.0
        var channels = 1
        var at = 0
        while (at + HEAD <= bytes.size) {
            val isFrame = isFrame(bytes = bytes, at = at)
            if (isFrame) {
                val bits = BitReader(bytes = bytes, start = at, end = at + HEAD)
                bits.skip(PROFILE_BITS)
                val rate = AacShape.rateOf(bits.bits(RATE_BITS))
                bits.skip(1)
                channels = maxOf(a = channels, b = AacShape.channelsOf(bits.bits(LAYOUT_BITS)))
                bits.skip(FLAG_BITS)
                at += bits.bits(SIZE_BITS).coerceAtLeast(HEAD)
                bits.skip(FULLNESS_BITS)
                seconds += (bits.bits(COUNT_BITS) + 1) * AacShape.FRAMES.toDouble() / rate
            }
            if (!isFrame) at++
        }
        return Measure(seconds = seconds, channels = channels)
    }

    fun layoutOf(head: ByteArray): Int? {
        if (!isFrame(bytes = head, at = 0)) return null
        val bits = BitReader(bytes = head, start = 0, end = HEAD)
        bits.skip(PROFILE_BITS + RATE_BITS + 1)
        return bits.bits(LAYOUT_BITS)
    }

    private fun isFrame(bytes: ByteArray, at: Int): Boolean =
        at + HEAD <= bytes.size && bytes.unsigned(at) == FULL && bytes.unsigned(at + 1) and SYNC_MASK == SYNC
}
