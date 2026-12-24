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

package com.davils.kiro.platform.audio.play.internal

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.decode.internal.guarded
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kore.core.outcome.failureOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.yield
import kotlin.time.Duration
import kotlin.time.DurationUnit

internal class QueueReader(private val decoders: AudioDecoders, private val queue: PlayerQueue) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun read(scope: CoroutineScope, index: Int, position: Duration): ReceiveChannel<Piece> =
        scope.produce(capacity = PIECES) {
            var place: Int? = index
            var from = position
            while (place != null) {
                val failure = item(pieces = this, index = place, position = from)
                if (failure != null) send(Piece.Broken(index = place, failure = failure))
                if (failure == null) send(Piece.End(place))
                place = queue.after(place).takeIf { failure == null }
                from = Duration.ZERO
            }
        }

    private suspend fun item(pieces: SendChannel<Piece>, index: Int, position: Duration): AudioFailure? {
        val item = queue.items.getOrNull(index) ?: return null
        val outcome = guarded {
            val opened = decoders.open(item.source)
            opened.orThrow().use { decoder ->
                val rate = decoder.info.format.sampleRate
                val asked = (position.toDouble(DurationUnit.SECONDS) * rate).toLong()
                val frame = asked.coerceIn(minimumValue = 0L, maximumValue = decoder.info.frames ?: Long.MAX_VALUE)
                if (frame > 0) decoder.seek(frame).orThrow()
                pieces.send(Piece.Start(index = index, info = decoder.info, frame = frame))
                sound(pieces = pieces, decoder = decoder, start = frame)
            }
        }
        return outcome.failureOrNull()
    }

    private suspend fun sound(pieces: SendChannel<Piece>, decoder: AudioDecoder, start: Long) {
        val format = decoder.info.format
        val size = minOf(a = MOST_FRAMES, b = format.sampleRate / PIECES_A_SECOND) * format.channels
        var frame = start
        var block = decoder.read().orThrow()
        while (block != null) {
            val samples = block.samples
            for (from in samples.indices step size) {
                val to = minOf(a = from + size, b = samples.size)
                val isWhole = to - from == samples.size
                val part = samples.takeIf { isWhole } ?: samples.copyOfRange(fromIndex = from, toIndex = to)
                pieces.send(Piece.Sound(frame = frame + from / decoder.info.format.channels, samples = part))
            }
            frame += block.frames
            yield()
            block = decoder.read().orThrow()
        }
    }

    private companion object {
        const val PIECES: Int = 128
        const val PIECES_A_SECOND: Int = 50
        const val MOST_FRAMES: Int = 1_024
    }
}
