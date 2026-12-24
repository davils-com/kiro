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
import com.davils.kiro.platform.audio.decode.internal.flac.FlacBlocks
import com.davils.kiro.platform.audio.decode.internal.flac.FlacHead
import com.davils.kiro.platform.audio.decode.internal.flac.FlacShape

internal class FlacSums private constructor(private val heads: Map<Int, FlacHead>, private val ends: List<Int>) {
    fun repair(file: ByteArray) {
        heads.entries.forEachIndexed { index, [start, head] ->
            val headEnd = start + head.size - 1
            file[headEnd] = Checksum.FlacHeader.of(bytes = file, start = start, end = headEnd).toByte()
            val end = ends[index] - SUM
            val sum = Checksum.FlacFrame.of(bytes = file, start = start, end = end)
            file[end] = (sum shr Byte.SIZE_BITS).toByte()
            file[end + 1] = sum.toByte()
        }
    }

    companion object {
        private const val MARK: Int = 4
        private const val SUM: Int = 2

        val none: FlacSums = FlacSums(heads = emptyMap(), ends = emptyList())

        fun of(file: ByteArray): FlacSums {
            val start = MARK + FlacBlocks.HEAD
            val first = start + FlacShape.SIZE
            val shape = FlacShape.of(bytes = file.copyOfRange(fromIndex = start, toIndex = first), position = 0L)
            val heads = mutableMapOf<Int, FlacHead>()
            var sample = 0L
            for (index in first..<file.size) {
                val head = FlacHead.of(bytes = file, start = index, end = file.size, shape = shape)
                val isNext = head != null && head.sample == sample
                if (isNext) {
                    heads[index] = head
                    sample += head.blockSize
                }
            }
            return FlacSums(heads = heads, ends = heads.keys.drop(1) + file.size)
        }
    }
}
