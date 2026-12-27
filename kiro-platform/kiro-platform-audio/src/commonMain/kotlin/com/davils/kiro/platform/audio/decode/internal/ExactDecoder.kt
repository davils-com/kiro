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

package com.davils.kiro.platform.audio.decode.internal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome

internal class ExactDecoder(private val raw: RawDecoder, private val reader: MediaReader) : AudioDecoder {
    private val channels = raw.info.format.channels
    private val breath = Breath()
    private val end = raw.info.frames ?: ENDLESS
    private var place = 0L
    private var rawPlace = -raw.lead
    private var isClosed = false

    override val info: AudioInfo get() = raw.info

    override suspend fun read(): Outcome<AudioBlock?, AudioFailure> {
        if (isClosed) return closed
        return guarded { next() }
    }

    private suspend fun next(): AudioBlock? {
        var block: AudioBlock? = null
        while (block == null && place < end) {
            breath.take()
            val samples = raw.next() ?: return ended()
            block = cut(samples)
        }
        return block
    }

    private fun ended(): AudioBlock? {
        val isCut = raw.info.codec == AudioCodec.Flac && raw.info.frames != null && rawPlace < end
        if (isCut) throw AudioException(AudioFailureReason.Damaged)
        return null
    }

    private fun cut(samples: FloatArray): AudioBlock? {
        val start = rawPlace
        val count = samples.size / channels
        rawPlace += count
        val from = (place - start).coerceIn(minimumValue = 0L, maximumValue = count.toLong()).toInt()
        val to = (end - start).coerceIn(minimumValue = from.toLong(), maximumValue = count.toLong()).toInt()
        if (to == from) return null
        place = start + to
        val isWhole = to - from == count
        val kept = samples.takeIf { isWhole }
            ?: samples.copyOfRange(fromIndex = from * channels, toIndex = to * channels)
        return AudioBlock(format = info.format, samples = kept)
    }

    override suspend fun seek(frame: Long): Outcome<Unit, AudioFailure> {
        require(frame >= 0L) { "A sound has no frame $frame" }
        if (isClosed) return closed
        return guarded {
            val target = minOf(a = frame, b = end)
            rawPlace = raw.seek(target + raw.lead) - raw.lead
            place = target
        }
    }

    override fun close() {
        if (isClosed) return
        isClosed = true
        val _ = isolated { raw.close() }
        val _ = isolated { reader.close() }
    }

    private companion object {
        const val ENDLESS: Long = Long.MAX_VALUE / 2

        val closed: Outcome.Failure<AudioFailure> = Outcome.Failure(AudioFailure(AudioFailureReason.Closed))
    }
}
