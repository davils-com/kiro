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

package com.davils.kiro.platform.audio.decode.internal.flac

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.BitReader
import com.davils.kiro.platform.audio.decode.internal.formatOf

internal class FlacShape(
    val format: AudioFormat,
    val bits: Int,
    val blockSize: Int,
    val largestFrame: Int,
    val frames: Long?,
) {
    companion object {
        const val SIZE: Int = 34
        private const val SIZE_BITS: Int = 16
        private const val FRAME_BITS: Int = 24
        private const val RATE_BITS: Int = 20
        private const val CHANNEL_BITS: Int = 3
        private const val DEPTH_BITS: Int = 5
        private const val COUNT_BITS: Int = 36
        private const val LEAST_BITS: Int = 4
        private const val HEAD: Int = 4
        private const val MOST_BYTES: Int = 5
        private const val SPARE: Int = 64

        fun of(bytes: ByteArray, position: Long): FlacShape {
            if (bytes.size < SIZE) throw AudioException(AudioFailureReason.Damaged, position)
            val reader = BitReader(bytes = bytes, start = 0, end = bytes.size)
            reader.bits(SIZE_BITS)
            val blockSize = reader.bits(SIZE_BITS)
            reader.skip(FRAME_BITS * 2)
            val rate = reader.long(RATE_BITS)
            val channels = reader.bits(CHANNEL_BITS) + 1
            val bits = reader.bits(DEPTH_BITS) + 1
            val frames = reader.long(COUNT_BITS)
            if (bits < LEAST_BITS) throw AudioException(AudioFailureReason.Unsupported, position)
            return FlacShape(
                format = formatOf(rate = rate, channels = channels, position = position),
                bits = bits,
                blockSize = blockSize,
                largestFrame = boundOf(blockSize = blockSize, channels = channels),
                frames = frames.takeIf { count -> count > 0L },
            )
        }

        private fun boundOf(blockSize: Int, channels: Int): Int = (blockSize * MOST_BYTES + HEAD) * channels + SPARE
    }
}
