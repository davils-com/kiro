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

package com.davils.kiro.ui.audio.fixture

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoderFactory
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString
import kotlin.math.PI
import kotlin.math.sin

internal class ToneDecoder(seconds: Int) : AudioDecoder {
    private val format = AudioFormat(sampleRate = RATE, channels = 2)
    private val frames = seconds.toLong() * RATE
    private var place = 0L

    override val info: AudioInfo = AudioInfo(
        container = AudioContainer.Other,
        codec = AudioCodec.Other,
        format = format,
        frames = frames,
    )

    override suspend fun read(): Outcome<AudioBlock?, AudioFailure> {
        val count = minOf(a = PIECE.toLong(), b = frames - place).toInt()
        val samples = FloatArray(count * 2) { index -> LOUDNESS * sin(2 * PI * PITCH * (place + index / 2)).toFloat() }
        place += count
        return Outcome.Success(AudioBlock(format, samples).takeIf { count > 0 })
    }

    override suspend fun seek(frame: Long): Outcome<Unit, AudioFailure> {
        place = frame.coerceAtMost(frames)
        return Outcome.Success(Unit)
    }

    override fun close(): Unit = Unit

    private class Factory : AudioDecoderFactory {
        override suspend fun open(source: MediaSource, head: ByteString): AudioDecoder? {
            if (head.size != 1) return null
            return ToneDecoder(head[0].toInt())
        }
    }

    companion object {
        const val LOUDNESS: Float = 0.5f
        private const val RATE: Int = 8_000
        private const val PIECE: Int = 1_024
        private const val PITCH: Double = 0.125

        val broken: MediaSource = mediaSourceOf(ByteString())

        fun source(seconds: Int): MediaSource = mediaSourceOf(ByteString(seconds.toByte()))

        fun decoders(): AudioDecoders = AudioDecoders(factories = listOf(Factory()), isAskingSystem = false)
    }
}
