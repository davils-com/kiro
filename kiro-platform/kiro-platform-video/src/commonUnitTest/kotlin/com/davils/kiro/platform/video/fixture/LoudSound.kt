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

package com.davils.kiro.platform.video.fixture

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoderFactory
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString

internal class LoudSound(private val frames: Long = RATE * 2L) : AudioDecoderFactory {
    var opened: Int = 0
        private set
    var closed: Int = 0
        private set

    override suspend fun open(source: MediaSource, head: ByteString): AudioDecoder {
        opened++
        return object : AudioDecoder {
            private var place = 0L

            override val info: AudioInfo = AudioInfo(
                container = AudioContainer.Mp4,
                codec = AudioCodec.Aac,
                format = AudioFormat(sampleRate = RATE, channels = 1),
                frames = frames,
            )

            override suspend fun read(): Outcome<AudioBlock?, AudioFailure> {
                val count = minOf(a = BLOCK.toLong(), b = frames - place).toInt()
                place += count
                val block = AudioBlock(format = info.format, samples = FloatArray(count) { LOUD })
                return Outcome.Success(block.takeIf { count > 0 })
            }

            override suspend fun seek(frame: Long): Outcome<Unit, AudioFailure> {
                place = minOf(a = frame, b = frames)
                return Outcome.Success(Unit)
            }

            override fun close() {
                closed++
            }
        }
    }

    companion object {
        const val RATE: Int = 8_000
        private const val BLOCK: Int = 100
        private const val LOUD: Float = 0.5f
    }
}
