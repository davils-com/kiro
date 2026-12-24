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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.convert.internal.WaveWriter
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.decode.internal.guarded
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kiro.platform.audio.signal.internal.FormatChange
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Turns every sound Kiro can read into a WAV file, such as an MP3 into a WAV.
 *
 * A file that [AudioConversion.limit] allows to grow beyond four gibibytes becomes RF64, the successor of WAV that
 * allows for it.
 *
 * @param decoders opens the sounds.
 * @since 1.0.0
 */
public class AudioConverter(private val decoders: AudioDecoders = AudioDecoders()) {
    /**
     * Converts one sound.
     *
     * The caller closes [target]. After a failure or a cancellation it holds a part of the file, which the caller
     * throws away.
     *
     * @param source where the sound comes from.
     * @param target where the WAV file goes.
     * @param conversion what the sound is converted to.
     * @param onProgress called after every piece with what is done between `0` and `1`, or `null` while the length is
     * not known.
     * @return what was written, or why the sound cannot be converted.
     * @since 1.0.0
     */
    public suspend fun convert(
        source: MediaSource,
        target: MediaSink,
        conversion: AudioConversion = AudioConversion(),
        onProgress: (Float?) -> Unit = {},
    ): Outcome<AudioInfo, AudioFailure> = guarded {
        val opened = decoders.open(source)
        opened.orThrow().use { decoder ->
            val format = formatOf(source = decoder.info.format, conversion = conversion)
            val writer = WaveWriter(target = target, format = format, conversion = conversion)
            write(decoder = decoder, writer = writer, format = format, onProgress = onProgress)
            writer.finish(decoder.info.tags)
        }
    }

    private fun formatOf(source: AudioFormat, conversion: AudioConversion): AudioFormat = AudioFormat(
        sampleRate = conversion.sampleRate ?: source.sampleRate,
        channels = conversion.channels ?: source.channels,
    )

    private suspend fun write(
        decoder: AudioDecoder,
        writer: WaveWriter,
        format: AudioFormat,
        onProgress: (Float?) -> Unit,
    ) {
        val change = FormatChange(from = decoder.info.format, to = format)
        val size = pieceOf(from = decoder.info.format, to = format)
        val total = decoder.info.frames
        var done = 0L
        var block = decoder.read().orThrow()
        while (block != null) {
            val samples = block.samples
            for (start in samples.indices step size) {
                currentCoroutineContext().ensureActive()
                val end = minOf(a = start + size, b = samples.size)
                writer.write(change.process(samples.copyOfRange(fromIndex = start, toIndex = end)))
            }
            done += block.frames
            onProgress(total?.let { frames -> (done.toFloat() / frames.coerceAtLeast(1L)).coerceAtMost(1f) })
            block = decoder.read().orThrow()
        }
        writer.write(change.finish())
    }

    private fun pieceOf(from: AudioFormat, to: AudioFormat): Int {
        val frames = PIECE * from.sampleRate / to.sampleRate
        return frames.coerceIn(minimumValue = 1L, maximumValue = PIECE).toInt() * from.channels
    }

    private companion object {
        const val PIECE: Long = 4_096L
    }
}
