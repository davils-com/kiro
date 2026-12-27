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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.convert.AudioConversion
import com.davils.kiro.platform.audio.convert.MemorySink
import com.davils.kiro.platform.audio.convert.SampleDepth
import com.davils.kiro.platform.audio.convert.internal.WaveWriter
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.io.bytestring.ByteString
import kotlin.math.PI
import kotlin.math.sin

internal object Waves {
    private const val NOBODY: Long = 0x7A6BL
    private const val EMPTY: Int = 16

    val format: AudioFormat = AudioFormat(sampleRate = 8_000, channels = 2)

    fun sine(frames: Int, start: Int = 0, frequency: Double = 400.0, format: AudioFormat = this.format): FloatArray =
        FloatArray(frames * format.channels) { index ->
            val frame = start + index / format.channels
            (sin(2 * PI * frequency * frame / format.sampleRate) / 2).toFloat()
        }

    suspend fun bytesOf(
        samples: FloatArray,
        format: AudioFormat = this.format,
        depth: SampleDepth = SampleDepth.Float32,
        tags: AudioTags = AudioTags.None,
    ): ByteString {
        val sink = MemorySink()
        val writer = WaveWriter(target = sink, format = format, conversion = AudioConversion(depth))
        writer.write(samples)
        val _ = writer.finish(tags)
        return sink.toByteString()
    }

    suspend fun sourceOf(samples: FloatArray, format: AudioFormat = this.format): MediaSource =
        mediaSourceOf(bytesOf(samples = samples, format = format))

    fun foreign(): ByteArray = bytes {
        latin("RIFF")
        little(value = 52L, size = Bytes.WORD)
        latin("WAVEfmt ")
        little(value = 16L, size = Bytes.WORD)
        listOf(NOBODY, 1L).forEach { value -> little(value = value, size = 2) }
        repeat(2) { little(value = format.sampleRate.toLong(), size = Bytes.WORD) }
        listOf(1L, 0L).forEach { value -> little(value = value, size = 2) }
        latin("data")
        little(value = 16L, size = Bytes.WORD)
        skip(EMPTY)
    }

    fun sourceOf(file: ByteArray): MediaSource = mediaSourceOf(ByteString(file))

    suspend fun open(source: MediaSource): AudioDecoder {
        val opened = AudioDecoders().open(source)
        return opened.getOrNull().shouldNotBeNull()
    }

    suspend fun decoded(source: MediaSource): Decoded =
        open(source).use { decoder -> Decoded(info = decoder.info, samples = rest(decoder)) }

    suspend fun samplesOf(file: ByteArray): List<Float> = decoded(sourceOf(file)).samples.toList()

    suspend fun reasonOf(file: ByteArray): AudioFailureReason? = reasonOf(sourceOf(file))

    suspend fun reasonOf(source: MediaSource, decoders: AudioDecoders = AudioDecoders()): AudioFailureReason? {
        val opened = decoders.open(source)
        return opened.failureOrNull()?.reason
    }

    suspend fun rest(decoder: AudioDecoder): FloatArray {
        val blocks = mutableListOf<FloatArray>()
        var block = decoder.read().orThrow()
        while (block != null) {
            blocks += block.toFloatArray()
            block = decoder.read().orThrow()
        }
        return blocks.fold(FloatArray(0)) { all, samples -> all + samples }
    }
}
