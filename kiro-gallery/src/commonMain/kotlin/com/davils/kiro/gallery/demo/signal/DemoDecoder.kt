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

package com.davils.kiro.gallery.demo.signal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kore.core.outcome.Outcome
import kotlin.time.Duration
import kotlin.time.DurationUnit

private const val PIECE: Int = 2_048

internal class DemoDecoder(private val recording: DemoRecording, length: Duration) : AudioDecoder {
    private val format = AudioFormat(sampleRate = recording.sampleRate, channels = 2)
    private val frames = (length.toDouble(DurationUnit.SECONDS) * recording.sampleRate).toLong()
    private var place = 0L

    override val info: AudioInfo =
        AudioInfo(container = AudioContainer.Other, codec = AudioCodec.Other, format = format, frames = frames)

    override suspend fun read(): Outcome<AudioBlock?, AudioFailure> {
        val count = minOf(a = PIECE.toLong(), b = frames - place).toInt()
        val samples = FloatArray(count * 2)
        for (index in 0..<count) {
            val frame = ((place + index) % recording.left.size).toInt()
            samples[index * 2] = recording.left[frame]
            samples[index * 2 + 1] = recording.right[frame]
        }
        place += count
        return Outcome.Success(AudioBlock(format, samples).takeIf { count > 0 })
    }

    override suspend fun seek(frame: Long): Outcome<Unit, AudioFailure> {
        place = frame.coerceAtMost(frames)
        return Outcome.Success(Unit)
    }

    override fun close(): Unit = Unit
}
