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

import com.davils.kiro.platform.audio.convert.SampleDepth
import kotlin.math.roundToLong

internal object SampleBytes {
    private const val BYTE_BITS: Int = 8

    fun of(samples: FloatArray, depth: SampleDepth): ByteArray {
        val size = depth.bits / BYTE_BITS
        val bytes = ByteArray(samples.size * size)
        samples.forEachIndexed { index, sample ->
            val value = valueOf(sample = sample, depth = depth)
            for (part in 0..<size) bytes[index * size + part] = (value shr part * BYTE_BITS).toByte()
        }
        return bytes
    }

    private fun valueOf(sample: Float, depth: SampleDepth): Long {
        if (depth == SampleDepth.Float32) return sample.toRawBits().toLong()
        val largest = 1L shl depth.bits - 1
        return (sample.toDouble() * largest).roundToLong().coerceIn(minimumValue = -largest, maximumValue = largest - 1)
    }
}
