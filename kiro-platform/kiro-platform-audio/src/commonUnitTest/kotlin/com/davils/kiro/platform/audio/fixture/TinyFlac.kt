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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.decode.internal.Checksum

internal object TinyFlac {
    private const val INFO_SIZE: Long = 34L
    private const val LAST_BLOCK: Int = 0x80
    private const val DEPTH: Long = 8L
    private const val VALUE: Int = 3
    private const val DIGEST: Int = 16
    private const val PLAIN: Byte = 2

    fun file(
        frames: Int,
        blockSize: Int,
        channels: Int = 1,
        sampleRate: Int = 44_100,
        largestFrame: Long = 0L,
    ): ByteArray = bytes {
        val shape = sampleRate.toLong() shl 44 or (channels - 1L shl 41) or (DEPTH - 1 shl 36)
        latin("fLaC")
        of(LAST_BLOCK)
        big(value = INFO_SIZE, size = 3)
        repeat(2) { big(value = blockSize.coerceIn(minimumValue = 16, maximumValue = 65_535).toLong(), size = 2) }
        big(value = 0L, size = 3)
        big(value = largestFrame, size = 3)
        big(value = shape, size = Long.SIZE_BYTES)
        skip(DIGEST)
        repeat(frames) { number -> add(frame(number = number, blockSize = blockSize, channels = channels)) }
    }

    fun spoken(blocks: List<ByteArray>): ByteArray {
        val size = blocks.first().size
        val frames = blocks.mapIndexed { number, block ->
            val head = head(number = number, blockSize = size, channels = 1)
            summed(head + PLAIN + block)
        }
        return frames.fold(file(frames = 0, blockSize = size), ByteArray::plus)
    }

    fun head(number: Int, blockSize: Int, channels: Int): ByteArray {
        val head = bytes {
            of(0xFF, 0xF8, 0x70, channels - 1 shl 4)
            of(0xE0 or (number shr 12), 0x80 or (number shr 6 and 0x3F), 0x80 or (number and 0x3F))
            big(value = blockSize - 1L, size = 2)
        }
        val headSum = Checksum.FlacHeader.of(bytes = head, start = 0, end = head.size)
        return head + headSum.toByte()
    }

    private fun frame(number: Int, blockSize: Int, channels: Int): ByteArray {
        val head = head(number = number, blockSize = blockSize, channels = channels)
        return summed(head + ByteArray(channels * 2) { index -> (index % 2 * VALUE).toByte() })
    }

    private fun summed(sound: ByteArray): ByteArray {
        val sum = Checksum.FlacFrame.of(bytes = sound, start = 0, end = sound.size)
        return bytes {
            add(sound)
            big(value = sum.toLong(), size = 2)
        }
    }
}
