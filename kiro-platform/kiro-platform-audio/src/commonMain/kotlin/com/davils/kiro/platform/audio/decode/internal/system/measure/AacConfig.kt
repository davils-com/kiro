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

internal class AacConfig(val seconds: Double, val layout: Int) {
    val channels: Int get() = AacShape.channelsOf(layout)

    companion object {
        private const val MORE: Int = 0x80
        private const val MOST_SIZE_BYTES: Int = 4
        private const val KIND_BITS: Int = 5
        private const val MORE_KINDS: Int = 31
        private const val MORE_KIND_BITS: Int = 6
        private const val UNIFIED: Int = 10
        private const val UNIFIED_FRAMES: Int = 4_096
        private const val RATE_BITS: Int = 4
        private const val OWN_RATE: Int = 15
        private const val OWN_RATE_BITS: Int = 24
        private const val LAYOUT_BITS: Int = 4
        private const val ROOM: Int = 8
        private const val CONFIG: Int = 5
        private val parents: List<Pair<Int, Int>> = listOf(3 to 3, 4 to 13)

        fun of(bytes: ByteArray, start: Int): AacConfig {
            val parent = parents.fold(start as Int?) { at, [tag, head] ->
                contentOf(bytes = bytes, at = at, tag = tag)?.plus(head)
            }
            val place = contentOf(bytes = bytes, at = parent, tag = CONFIG)
            val end = minOf(a = (place ?: 0) + ROOM, b = bytes.size)
            val config = place?.let { at -> bytes.copyOfRange(fromIndex = minOf(a = at, b = end), toIndex = end) }
            return config?.let { found -> read(found.copyOf(ROOM)) }
                ?: AacConfig(seconds = UNIFIED_FRAMES.toDouble() / AacShape.LOWEST, layout = 0)
        }

        private fun contentOf(bytes: ByteArray, at: Int?, tag: Int): Int? {
            val isTag = at != null && at < bytes.size && bytes.unsigned(at) == tag
            if (!isTag) return null
            val sizes = at + 1..<minOf(a = at + 1 + MOST_SIZE_BYTES, b = bytes.size)
            return sizes.firstOrNull { index -> bytes.unsigned(index) and MORE == 0 }?.plus(1)
        }

        private fun read(config: ByteArray): AacConfig {
            val bits = BitReader(bytes = config, start = 0, end = config.size)
            val isUnified = bits.bits(KIND_BITS) == MORE_KINDS && bits.bits(MORE_KIND_BITS) == UNIFIED
            val index = bits.bits(RATE_BITS)
            val own = index.takeIf { found -> found == OWN_RATE }?.let { bits.bits(OWN_RATE_BITS) }
            val rate = own?.coerceAtLeast(1) ?: AacShape.rateOf(index)
            val frames = UNIFIED_FRAMES.takeIf { isUnified } ?: AacShape.FRAMES
            return AacConfig(seconds = frames.toDouble() / rate, layout = bits.bits(LAYOUT_BITS))
        }
    }
}
