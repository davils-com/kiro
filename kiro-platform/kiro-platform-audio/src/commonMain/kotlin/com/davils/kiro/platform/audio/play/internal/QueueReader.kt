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
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.yield
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

internal class QueueReader(private val decoders: AudioDecoders, private val queue: PlayerQueue) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun read(scope: CoroutineScope, index: Int, position: Duration): ReceiveChannel<Piece> =
        scope.produce(capacity = PIECES) {
            var place: Int? = index
            var from = position
            var round = LEAST_ROUND
            while (place != null) {
                val read = item(pieces = this, index = place, position = from)
                val failure = read.failureOrNull()
                if (failure != null) send(Piece.Broken(index = place, failure = failure))
                if (failure == null) send(Piece.End(place))
                round += read.getOrNull() ?: Duration.ZERO
                val next = queue.after(place).takeIf { failure == null }
                val isTurning = next != null && next <= place
                place = next.takeUnless { isTurning && round < LEAST_ROUND }
                if (isTurning) round = Duration.ZERO
                from = Duration.ZERO
            }
        }

    private suspend fun item(
        pieces: SendChannel<Piece>,
        index: Int,
        position: Duration,
    ): Outcome<Duration, AudioFailure> {
        val source = queue.items.getOrNull(index)?.source
        return guarded {
            val length = source?.let { sound ->
                whole(pieces = pieces, source = sound, index = index, position = position)
            }
            length ?: Duration.ZERO
        }
    }

    private suspend fun whole(
        pieces: SendChannel<Piece>,
        source: MediaSource,
        index: Int,
        position: Duration,
    ): Duration {
        val opened = decoders.open(source)
        return opened.orThrow().use { decoder ->
            val rate = decoder.info.format.sampleRate
            val asked = (position.toDouble(DurationUnit.SECONDS) * rate).toLong()
            val frame = asked.coerceIn(minimumValue = 0L, maximumValue = decoder.info.frames ?: Long.MAX_VALUE)
            if (frame > 0) decoder.seek(frame).orThrow()
            pieces.send(Piece.Start(index = index, info = decoder.info, frame = frame))
            val read = sound(pieces = pieces, decoder = decoder, start = frame)
            (read.toDouble() / rate).seconds
        }
    }

    private suspend fun sound(pieces: SendChannel<Piece>, decoder: AudioDecoder, start: Long): Long {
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
        return frame - start
    }

    private companion object {
        const val PIECES: Int = 128
        const val PIECES_A_SECOND: Int = 50
        const val MOST_FRAMES: Int = 1_024
        val LEAST_ROUND: Duration = 10.milliseconds
    }
}
