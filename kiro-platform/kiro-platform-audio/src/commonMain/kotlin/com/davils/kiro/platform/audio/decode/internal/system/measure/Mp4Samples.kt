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

package com.davils.kiro.platform.audio.decode.internal.system.measure

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.decode.internal.big

internal class Mp4Samples(private val bytes: ByteArray) {
    private var samples = 0L
    private var seconds = 0.0
    private var channels = 1

    fun measure(codec: AudioCodec?): Measure? {
        val name = shapes[codec] ?: return null
        for (at in 0..bytes.size - WORD) {
            counts.forEach { [table, place] ->
                if (bytes.names(at = at, name = table)) samples += numberOf(index = at + place, size = WORD)
            }
            if (bytes.names(at = at, name = name)) shape(codec = codec, start = at + WORD)
        }
        return Measure(seconds = samples * seconds, channels = channels).takeIf { seconds > 0.0 }
    }

    private fun shape(codec: AudioCodec?, start: Int) {
        if (codec == AudioCodec.Aac) return aac(start)
        if (codec == AudioCodec.Alac) return lossless(start)
        keep(longest = OpusPacket.LONGEST, count = numberOf(index = start + 1, size = 1).toInt())
    }

    private fun aac(start: Int) {
        val config = AacConfig.of(bytes = bytes, start = start + WORD)
        keep(longest = config.seconds, count = config.channels)
    }

    private fun lossless(start: Int) {
        val rate = numberOf(index = start + LOSSLESS_RATE, size = WORD)
        val frames = numberOf(index = start + WORD, size = WORD)
        val count = numberOf(index = start + LOSSLESS_CHANNELS, size = 1).toInt()
        val isShape = rate in 1L..HIGHEST && frames in 1L..HIGHEST
        if (isShape) keep(longest = frames.toDouble() / rate, count = count)
    }

    private fun keep(longest: Double, count: Int) {
        seconds = maxOf(a = seconds, b = longest)
        channels = maxOf(a = channels, b = count)
    }

    private fun numberOf(index: Int, size: Int): Long =
        bytes.takeIf { file -> index + size <= file.size }?.big(index = index, size = size) ?: 0L

    private companion object {
        const val WORD: Int = 4
        const val LOSSLESS_CHANNELS: Int = 13
        const val LOSSLESS_RATE: Int = 24
        const val HIGHEST: Long = 1L shl 24
        val counts: Map<String, Int> = mapOf("stsz" to 12, "stz2" to 12, "trun" to 8)
        val shapes: Map<AudioCodec, String> =
            mapOf(AudioCodec.Aac to "esds", AudioCodec.Alac to "alac", AudioCodec.Opus to "dOps")
    }
}
