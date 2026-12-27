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

package com.davils.kiro.platform.video.play.internal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kore.core.outcome.Outcome
import kotlin.math.roundToLong
import kotlin.time.Duration
import kotlin.time.DurationUnit

internal class LateDecoder(private val sound: AudioDecoder, start: Duration) : AudioDecoder {
    private val silence = (start.toDouble(DurationUnit.SECONDS) * sound.info.format.sampleRate).roundToLong()
    private var place = 0L

    override val info: AudioInfo = sound.info.run {
        copy(frames = frames?.plus(silence), length = length?.plus(start))
    }

    override suspend fun read(): Outcome<AudioBlock?, AudioFailure> {
        val count = minOf(a = silence - place, b = PIECE).toInt()
        if (count <= 0) return sound.read()
        place += count
        return Outcome.Success(AudioBlock(format = info.format, samples = FloatArray(count * info.format.channels)))
    }

    override suspend fun seek(frame: Long): Outcome<Unit, AudioFailure> {
        require(frame >= 0L) { "A sound has no frame $frame" }
        place = minOf(a = frame, b = silence)
        return sound.seek(frame - place)
    }

    override fun close() {
        sound.close()
    }

    private companion object {
        const val PIECE: Long = 1_024L
    }
}
