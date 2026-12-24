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

import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.delay
import kotlin.time.Duration

internal class FakeDecoder(private val film: FakeFilm) : VideoDecoder {
    val frames: MutableList<VideoFrame> = mutableListOf()
    val seeks: MutableList<Duration> = mutableListOf()
    private var place = Duration.ZERO
    private var size = film.size
    var isClosed: Boolean = false
        private set

    override val info: VideoInfo get() = film.info

    override suspend fun read(): Outcome<VideoFrame?, VideoFailure> {
        if (place >= film.broken) return Outcome.Failure(VideoFailure(VideoFailureReason.Damaged))
        return Outcome.Success(next().takeIf { place <= film.length })
    }

    private suspend fun next(): VideoFrame {
        film.error?.let { error -> throw error }
        delay(film.cost)
        if (place == FakeFilm.HARD) delay(film.stall)
        val frame = VideoFrame(size = size, time = place, bytes = ByteArray(size.width * size.height * PIXEL))
        if (place < film.length) frames += frame
        place += FakeFilm.STEP
        return frame
    }

    override suspend fun seek(position: Duration): Outcome<Unit, VideoFailure> {
        seeks += position
        place = FakeFilm.STEP * (position / FakeFilm.STEP).toInt()
        return Outcome.Success(Unit)
    }

    override suspend fun fit(bounds: VideoSize): Outcome<Unit, VideoFailure> {
        size = film.size.within(bounds)
        return Outcome.Success(Unit)
    }

    override fun close() {
        isClosed = true
    }

    private companion object {
        const val PIXEL: Int = 4
    }
}
