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

package com.davils.kiro.platform.audio.decode.internal.pcm

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.pcm.internal.PcmCoding

internal class AiffShape(val format: AudioFormat, val coding: PcmCoding, val frames: Long, val isBig: Boolean) {
    companion object {
        private const val FRAMES: Int = 2
        private const val BITS: Int = 6
        private const val EXPONENT: Int = 8
        private const val MANTISSA: Int = 10
        private const val SMALLEST: Int = 18
        private const val KIND_END: Int = 22
        private const val WORD: Int = 4
        private const val LONG: Int = 8
        private const val EXPONENT_MASK: Int = 0x7FFF
        private const val BIAS: Int = 16_383
        private const val MANTISSA_BITS: Int = 63
        private const val BYTE_BITS: Int = 8
        private const val PLAIN: String = "NONE"
        private const val SWAPPED: String = "sowt"
        private const val ORDERED: String = "twos"

        private val named: Map<String, PcmCoding> = mapOf(
            "fl32" to PcmCoding.Float32,
            "FL32" to PcmCoding.Float32,
            "fl64" to PcmCoding.Float64,
            "FL64" to PcmCoding.Float64,
            "in24" to PcmCoding.Signed24,
            "in32" to PcmCoding.Signed32,
            "alaw" to PcmCoding.ALaw,
            "ALAW" to PcmCoding.ALaw,
            "ulaw" to PcmCoding.MuLaw,
            "ULAW" to PcmCoding.MuLaw,
            "raw " to PcmCoding.Unsigned8,
        )

        private val plain: List<PcmCoding> =
            listOf(PcmCoding.Signed8, PcmCoding.Signed16, PcmCoding.Signed24, PcmCoding.Signed32)

        fun of(bytes: ByteArray, position: Long): AiffShape {
            if (bytes.size < SMALLEST) throw AudioException(AudioFailureReason.Damaged, position)
            val kind = bytes.takeIf { chunk -> chunk.size >= KIND_END }?.latin(index = SMALLEST, size = WORD) ?: PLAIN
            val bits = bytes.big(index = BITS, size = 2).toInt()
            val isPlain = kind == PLAIN || kind == SWAPPED || kind == ORDERED
            val coding = named[kind] ?: plain.getOrNull((bits - 1) / BYTE_BITS).takeIf { isPlain && bits > 0 }
            val format = formatOf(
                rate = rate(bytes),
                channels = bytes.big(index = 0, size = 2).toInt(),
                position = position,
            )
            return AiffShape(
                format = format,
                coding = coding ?: throw AudioException(AudioFailureReason.Unsupported, position),
                frames = bytes.big(index = FRAMES, size = WORD),
                isBig = kind != SWAPPED,
            )
        }

        private fun rate(bytes: ByteArray): Long {
            val exponent = (bytes.big(index = EXPONENT, size = 2).toInt() and EXPONENT_MASK) - BIAS
            val mantissa = bytes.big(index = MANTISSA, size = LONG)
            return (mantissa ushr MANTISSA_BITS - exponent).takeIf { exponent in 0..<MANTISSA_BITS } ?: 0L
        }
    }
}
