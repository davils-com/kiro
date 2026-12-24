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
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.BitReader
import com.davils.kiro.platform.audio.decode.internal.Checksum

internal class FlacFrame(private val shape: FlacShape) {
    var size: Int = 0
        private set

    fun decode(bytes: ByteArray, start: Int, end: Int): FloatArray {
        val head = headOf(bytes = bytes, start = start, end = end)
        val channels = channelsOf(head)
        val reader = BitReader(bytes = bytes, start = start + head.size, end = end)
        val parts = List(channels) { channel ->
            Subframe(reader = reader, size = head.blockSize).read(head.bits + sideBits(head.assignment, channel))
        }
        reader.align()
        val last = reader.position / BYTE_BITS
        val sum = Checksum.FlacFrame.of(bytes = bytes, start = start, end = last)
        if (reader.bits(SUM_BITS) != sum) throw AudioException(AudioFailureReason.Damaged)
        size = last + 2 - start
        joined(assignment = head.assignment, parts = parts)
        return interleaved(parts = parts, bits = head.bits)
    }

    private fun headOf(bytes: ByteArray, start: Int, end: Int): FlacHead {
        val head = FlacHead.of(bytes = bytes, start = start, end = end, shape = shape)
            ?: throw AudioException(AudioFailureReason.Damaged)
        val isOther = channelsOf(head) != shape.format.channels || head.bits != shape.bits
        if (isOther) throw AudioException(AudioFailureReason.Unsupported)
        return head
    }

    private fun channelsOf(head: FlacHead): Int = 2.takeIf { head.assignment >= LEFT_SIDE } ?: (head.assignment + 1)

    private fun sideBits(assignment: Int, channel: Int): Int = 1.takeIf { assignment to channel in sides } ?: 0

    private fun joined(assignment: Int, parts: List<LongArray>) {
        if (assignment < LEFT_SIDE) return
        val [first, second] = parts
        for (index in first.indices) {
            val a = first[index]
            val b = second[index]
            when (assignment) {
                LEFT_SIDE -> {
                    second[index] = a - b
                }

                SIDE_RIGHT -> {
                    first[index] = a + b
                }

                MIDDLE_SIDE -> {
                    val sum = a shl 1 or (b and 1L)
                    first[index] = sum + b shr 1
                    second[index] = sum - b shr 1
                }
            }
        }
    }

    private fun interleaved(parts: List<LongArray>, bits: Int): FloatArray {
        val scale = 1.0 / (1L shl bits - 1)
        val samples = FloatArray(parts.size * parts.first().size)
        parts.forEachIndexed { channel, part ->
            for (index in part.indices) samples[index * parts.size + channel] = (part[index] * scale).toFloat()
        }
        return samples
    }

    private companion object {
        const val BYTE_BITS: Int = 8
        const val SUM_BITS: Int = 16
        const val LEFT_SIDE: Int = 8
        const val SIDE_RIGHT: Int = 9
        const val MIDDLE_SIDE: Int = 10
        val sides: Set<Pair<Int, Int>> = setOf(LEFT_SIDE to 1, SIDE_RIGHT to 0, MIDDLE_SIDE to 1)
    }
}
