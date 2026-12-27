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

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kore.core.outcome.fold
import kotlinx.io.bytestring.ByteString
import java.security.MessageDigest
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

internal class Sounds private constructor(val info: AudioInfo, val samples: FloatArray) {
    val seconds: Double get() = samples.size.toDouble() / info.format.channels / info.format.sampleRate

    fun digest(): String {
        val size = (info.bitDepth ?: 0) / Byte.SIZE_BITS
        val scale = 1L shl size * Byte.SIZE_BITS - 1
        val bytes = ByteArray(samples.size * size) { index ->
            ((samples[index / size] * scale.toDouble()).toLong() shr index % size * Byte.SIZE_BITS).toByte()
        }
        val digest = MessageDigest.getInstance("MD5")
        return digest.digest(bytes).toHexString()
    }

    fun from(frame: Int): Sounds {
        val rest = samples.copyOfRange(fromIndex = frame * info.format.channels, toIndex = samples.size)
        return Sounds(info = info, samples = rest)
    }

    fun largestDifference(other: Sounds): Double =
        samples.indices.maxOf { index -> differenceAt(other = other, index = index) }

    fun meanDifference(other: Sounds): Double {
        val sum = samples.indices.sumOf { index -> differenceAt(other = other, index = index).pow(2) }
        return sqrt(sum / samples.size)
    }

    fun pitchOf(channel: Int): Double {
        val own = samples.filterIndexed { index, _ -> index % info.format.channels == channel }
        val rises = mutableListOf<Int>()
        var isLow = false
        own.forEachIndexed { index, sample ->
            if (isLow && sample > AUDIBLE) rises += index
            isLow = sample < -AUDIBLE || (isLow && sample <= AUDIBLE)
        }
        return (rises.size - 1).toDouble() * info.format.sampleRate / (rises.last() - rises.first())
    }

    private fun differenceAt(other: Sounds, index: Int): Double =
        abs(samples[index].coerceIn(minimumValue = -1f, maximumValue = 1f).toDouble() - other.samples[index])

    companion object {
        private const val AUDIBLE: Float = 0.05f

        fun bytesOf(name: String): ByteArray =
            requireNotNull(Sounds::class.java.getResourceAsStream("/sound/$name")).use { stream -> stream.readBytes() }

        fun sourceOf(name: String): MediaSource = mediaSourceOf(ByteString(bytesOf(name)))

        suspend fun of(name: String): Sounds = Waves.open(sourceOf(name)).use { decoder -> of(decoder) }

        suspend fun of(decoder: AudioDecoder): Sounds = Sounds(info = decoder.info, samples = rest(decoder))

        suspend fun rest(decoder: AudioDecoder): FloatArray {
            val samples = mutableListOf<Float>()
            var block = next(decoder)
            while (block != null) {
                samples += block.toFloatArray().asIterable()
                block = next(decoder)
            }
            return samples.toFloatArray()
        }

        private suspend fun next(decoder: AudioDecoder): AudioBlock? =
            decoder.read().fold(onSuccess = { block -> block }, onFailure = { failure -> error("$failure") })
    }
}
