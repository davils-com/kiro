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

package com.davils.kiro.platform.audio.convert.internal

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.convert.SampleDepth

internal class WaveHead(private val format: AudioFormat, private val depth: SampleDepth) {
    val frameSize: Int = format.channels * depth.bits / BYTE_BITS

    fun of(fileSize: Long, dataSize: Long): ByteArray {
        val isLong = fileSize - CHUNK_HEAD > LARGEST
        val head = HeadBytes()
        head.name("RF64".takeIf { isLong } ?: "RIFF")
        head.number(value = LARGEST.takeIf { isLong } ?: (fileSize - CHUNK_HEAD), size = WORD)
        head.name("WAVE")
        head.name("ds64".takeIf { isLong } ?: "JUNK")
        head.number(value = LONG_SIZES, size = WORD)
        head.number(value = (fileSize - CHUNK_HEAD).takeIf { isLong } ?: 0L, size = LONG)
        head.number(value = dataSize.takeIf { isLong } ?: 0L, size = LONG)
        head.number(value = (dataSize / frameSize).takeIf { isLong } ?: 0L, size = LONG)
        head.number(value = 0L, size = WORD)
        shape(head)
        head.name("data")
        head.number(value = LARGEST.takeIf { isLong } ?: dataSize, size = WORD)
        return head.toByteArray()
    }

    private fun shape(head: HeadBytes) {
        head.name("fmt ")
        head.number(value = SHAPE_SIZE, size = WORD)
        head.number(value = EXTENSIBLE, size = 2)
        head.number(value = format.channels.toLong(), size = 2)
        head.number(value = format.sampleRate.toLong(), size = WORD)
        head.number(value = format.sampleRate.toLong() * frameSize, size = WORD)
        head.number(value = frameSize.toLong(), size = 2)
        head.number(value = depth.bits.toLong(), size = 2)
        head.number(value = EXTENSION_SIZE, size = 2)
        head.number(value = depth.bits.toLong(), size = 2)
        head.number(value = speakers[format.channels - 1], size = WORD)
        head.number(value = FLOAT.takeIf { depth == SampleDepth.Float32 } ?: WHOLE, size = 2)
        kind.forEach { value -> head.number(value = value.toLong(), size = 1) }
    }

    companion object {
        const val SIZE: Long = 104L
        private const val BYTE_BITS: Int = 8
        private const val WORD: Int = 4
        private const val LONG: Int = 8
        private const val CHUNK_HEAD: Long = 8L
        private const val LARGEST: Long = 0xFFFFFFFFL
        private const val LONG_SIZES: Long = 28L
        private const val SHAPE_SIZE: Long = 40L
        private const val EXTENSION_SIZE: Long = 22L
        private const val EXTENSIBLE: Long = 0xFFFEL
        private const val WHOLE: Long = 1L
        private const val FLOAT: Long = 3L
        private val speakers: List<Long> = listOf(0x04L, 0x03L, 0x07L, 0x33L, 0x37L, 0x3FL, 0x70FL, 0x63FL)
        private val kind: List<Int> = listOf(0, 0, 0, 0, 0x10, 0, 0x80, 0, 0, 0xAA, 0, 0x38, 0x9B, 0x71)
    }
}
