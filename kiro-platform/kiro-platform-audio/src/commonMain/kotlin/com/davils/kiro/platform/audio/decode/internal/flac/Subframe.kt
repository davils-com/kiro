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

internal class Subframe(private val reader: BitReader, private val size: Int) {
    private val samples = LongArray(size)

    fun read(bits: Int): LongArray {
        val isPadded = reader.bit() == 1
        val kind = reader.bits(KIND_BITS)
        val hasWasted = reader.bit() == 1
        val wasted = reader.takeIf { hasWasted }?.let { source -> source.unary() + 1 } ?: 0
        val depth = bits - wasted
        if (isPadded || depth <= 0) throw AudioException(AudioFailureReason.Damaged)
        when (kind) {
            CONSTANT -> samples.fill(reader.signed(depth))
            VERBATIM -> warmUp(count = size, bits = depth)
            in FIXED -> predicted(order = kind - FIXED.first, bits = depth, weights = null)
            in LINEAR -> predicted(order = kind - LINEAR.first + 1, bits = depth, weights = LinearWeights())
            !in KNOWN -> throw AudioException(AudioFailureReason.Damaged)
        }
        if (wasted > 0) samples.indices.forEach { index -> samples[index] = samples[index] shl wasted }
        return samples
    }

    private fun warmUp(count: Int, bits: Int) {
        if (count > size) throw AudioException(AudioFailureReason.Damaged)
        for (index in 0..<count) samples[index] = reader.signed(bits)
    }

    private fun predicted(order: Int, bits: Int, weights: LinearWeights?) {
        warmUp(count = order, bits = bits)
        weights?.read(order)
        residual(order)
        val factors = weights?.factors ?: fixed[order]
        val shift = weights?.shift ?: 0
        for (index in order..<size) {
            var sum = 0L
            for (step in factors.indices) sum += factors[step] * samples[index - 1 - step]
            samples[index] += sum shr shift
        }
    }

    private fun residual(order: Int) {
        val method = reader.bits(2)
        if (method > 1) throw AudioException(AudioFailureReason.Damaged)
        val parameterBits = SHORT_PARAMETER + method
        val partitions = reader.bits(PARTITION_BITS)
        val length = size shr partitions
        val isUneven = length shl partitions != size || length < order
        if (isUneven) throw AudioException(AudioFailureReason.Damaged)
        repeat(1 shl partitions) { partition ->
            val start = (partition * length).coerceAtLeast(order)
            partition(start = start, end = (partition + 1) * length, parameterBits = parameterBits)
        }
    }

    private fun partition(start: Int, end: Int, parameterBits: Int) {
        val parameter = reader.bits(parameterBits)
        val escape = (1 shl parameterBits) - 1
        val plain = reader.takeIf { parameter == escape }?.bits(ESCAPE_BITS)
        for (index in start..<end) samples[index] = plain?.let(reader::signed) ?: rice(parameter)
    }

    private fun rice(parameter: Int): Long {
        val value = reader.unary().toLong() shl parameter or reader.long(parameter)
        return value ushr 1 xor -(value and 1L)
    }

    private inner class LinearWeights {
        var factors: LongArray = LongArray(0)
            private set
        var shift: Int = 0
            private set

        fun read(order: Int) {
            val precision = reader.bits(PRECISION_BITS) + 1
            shift = reader.signed(SHIFT_BITS).toInt()
            if (precision > LARGEST_PRECISION || shift < 0) throw AudioException(AudioFailureReason.Damaged)
            factors = LongArray(order) { reader.signed(precision) }
        }
    }

    private companion object {
        const val KIND_BITS: Int = 6
        const val CONSTANT: Int = 0
        const val VERBATIM: Int = 1
        const val SHORT_PARAMETER: Int = 4
        const val PARTITION_BITS: Int = 4
        const val ESCAPE_BITS: Int = 5
        const val PRECISION_BITS: Int = 4
        const val SHIFT_BITS: Int = 5
        const val LARGEST_PRECISION: Int = 15
        val FIXED: IntRange = 8..12
        val LINEAR: IntRange = 32..63
        val KNOWN: Set<Int> = buildSet {
            add(CONSTANT)
            add(VERBATIM)
            addAll(FIXED)
            addAll(LINEAR)
        }

        val fixed: List<LongArray> = listOf(
            longArrayOf(),
            longArrayOf(1L),
            longArrayOf(2L, -1L),
            longArrayOf(3L, -3L, 1L),
            longArrayOf(4L, -6L, 4L, -1L),
        )
    }
}
