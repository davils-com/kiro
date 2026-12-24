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
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.pcm.internal.PcmCoding

internal class WaveShape(val format: AudioFormat, val coding: PcmCoding) {
    companion object {
        private const val CHANNELS: Int = 2
        private const val RATE: Int = 4
        private const val RATE_SIZE: Int = 4
        private const val BITS: Int = 14
        private const val SMALLEST: Int = 16
        private const val SUBFORMAT: Int = 24
        private const val LARGEST: Int = 26
        private const val EXTENSIBLE: Int = 0xFFFE

        private val codings: Map<Pair<Int, Int>, PcmCoding> = mapOf(
            1 to 8 to PcmCoding.Unsigned8,
            1 to 16 to PcmCoding.Signed16,
            1 to 24 to PcmCoding.Signed24,
            1 to 32 to PcmCoding.Signed32,
            3 to 32 to PcmCoding.Float32,
            3 to 64 to PcmCoding.Float64,
            6 to 8 to PcmCoding.ALaw,
            7 to 8 to PcmCoding.MuLaw,
        )

        fun of(bytes: ByteArray, position: Long): WaveShape {
            if (bytes.size < SMALLEST) throw AudioException(AudioFailureReason.Damaged, position)
            val outer = bytes.little(index = 0, size = 2).toInt()
            val isLong = outer == EXTENSIBLE && bytes.size >= LARGEST
            val kind = bytes.little(index = SUBFORMAT.takeIf { isLong } ?: 0, size = 2).toInt()
            val bits = bytes.little(index = BITS, size = 2).toInt()
            val coding = codings[kind to bits] ?: throw AudioException(AudioFailureReason.Unsupported, position)
            val format = formatOf(
                rate = bytes.little(index = RATE, size = RATE_SIZE),
                channels = bytes.little(index = CHANNELS, size = 2).toInt(),
                position = position,
            )
            return WaveShape(format = format, coding = coding)
        }
    }
}
