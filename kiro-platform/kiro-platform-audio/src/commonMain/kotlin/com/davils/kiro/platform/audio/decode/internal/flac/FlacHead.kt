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

import com.davils.kiro.platform.audio.decode.internal.BitReader
import com.davils.kiro.platform.audio.decode.internal.Checksum

internal class FlacHead(val sample: Long, val blockSize: Int, val assignment: Int, val bits: Int, val size: Int) {
    companion object {
        const val LARGEST: Int = 16
        private const val SMALLEST: Int = 6
        private const val SYNC_BITS: Int = 15
        private const val SYNC: Int = 0x7FFC
        private const val FIELD: Int = 4
        private const val DEPTH: Int = 3
        private const val BYTE_BITS: Int = 8
        private const val RATE_IN_BYTE: Int = 12
        private const val RATE_INVALID: Int = 15
        private const val LAST_ASSIGNMENT: Int = 10
        private const val BASE: Int = 192
        private const val STEP: Int = 576
        private const val POWER: Int = 256
        private const val LAST_STEP: Int = 5
        private const val IN_BYTE: Int = 6
        private const val IN_SHORT: Int = 7
        private const val INVALID: Int = -1
        private const val CONTENT: Int = 0x3F
        private const val FULL: Int = 0xFF

        private val depths: List<Int> = listOf(0, 8, 12, INVALID, 16, 20, 24, 32)

        fun of(bytes: ByteArray, start: Int, end: Int, shape: FlacShape): FlacHead? {
            val reader = BitReader(bytes = bytes, start = start, end = minOf(a = end, b = start + LARGEST))
            val isFrame = end - start >= SMALLEST && reader.bits(SYNC_BITS) == SYNC
            if (!isFrame) return null
            val isVariable = reader.bit() == 1
            return read(reader = reader, bytes = bytes, start = start, shape = shape, isVariable = isVariable)
        }

        private fun read(
            reader: BitReader,
            bytes: ByteArray,
            start: Int,
            shape: FlacShape,
            isVariable: Boolean,
        ): FlacHead? {
            val sizeCode = reader.bits(FIELD)
            val rateCode = reader.bits(FIELD)
            val assignment = reader.bits(FIELD)
            val depth = depths[reader.bits(DEPTH)]
            val isReserved = reader.bit() != 0 || sizeCode == 0 || rateCode == RATE_INVALID
            if (isReserved || assignment > LAST_ASSIGNMENT || depth == INVALID) return null
            val number = numberOf(reader)
            val blockSize = blockSizeOf(reader = reader, code = sizeCode)
            if (rateCode >= RATE_IN_BYTE) reader.bits(BYTE_BITS * (2.takeIf { rateCode > RATE_IN_BYTE } ?: 1))
            val end = reader.position / BYTE_BITS
            val sum = Checksum.FlacHeader.of(bytes = bytes, start = start, end = end)
            val isRight = number != null && sum == reader.bits(BYTE_BITS)
            val sample = (number ?: 0L) * (1.takeIf { isVariable } ?: shape.blockSize)
            return FlacHead(
                sample = sample,
                blockSize = blockSize,
                assignment = assignment,
                bits = depth.takeIf { bits -> bits > 0 } ?: shape.bits,
                size = end + 1 - start,
            ).takeIf { isRight }
        }

        private fun blockSizeOf(reader: BitReader, code: Int): Int {
            if (code == IN_BYTE || code == IN_SHORT) return reader.bits(BYTE_BITS * (code - IN_BYTE + 1)) + 1
            val small = (STEP shl code - 2).takeIf { code <= LAST_STEP } ?: (POWER shl code - BYTE_BITS)
            return BASE.takeIf { code == 1 } ?: small
        }

        private fun numberOf(reader: BitReader): Long? {
            val first = reader.bits(BYTE_BITS)
            val unset = first.inv() and FULL
            val ones = unset.countLeadingZeroBits() - (Int.SIZE_BITS - BYTE_BITS)
            if (ones == 1 || ones == BYTE_BITS) return null
            val head = (first and (1 shl (BYTE_BITS - 1 - ones).coerceAtLeast(0)) - 1).toLong()
            val value = (1..<ones).fold(head) { value: Long?, _ -> value?.let { found -> continued(reader, found) } }
            return value.takeIf { ones > 0 } ?: first.toLong().takeIf { ones == 0 }
        }

        private fun continued(reader: BitReader, value: Long): Long? {
            val byte = reader.bits(BYTE_BITS)
            val isRight = byte shr IN_BYTE == 2
            return (value shl IN_BYTE or (byte and CONTENT).toLong()).takeIf { isRight }
        }
    }
}
