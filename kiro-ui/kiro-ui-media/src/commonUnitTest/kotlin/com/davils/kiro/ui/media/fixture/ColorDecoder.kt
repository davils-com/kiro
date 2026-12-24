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

package com.davils.kiro.ui.media.fixture

import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.Outcome
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal class ColorDecoder(private val film: ColorFilm) : VideoDecoder {
    private var place = Duration.ZERO

    override val info: VideoInfo get() = film.info

    override suspend fun read(): Outcome<VideoFrame?, VideoFailure> {
        val isOver = info.length?.let { length -> place >= length } ?: false
        val time = place
        place += STEP
        return Outcome.Success(frameOf(size = film.size, time = time).takeUnless { isOver })
    }

    override suspend fun seek(position: Duration): Outcome<Unit, VideoFailure> {
        place = STEP * (position / STEP).toInt()
        return Outcome.Success(Unit)
    }

    override suspend fun fit(bounds: VideoSize): Outcome<Unit, VideoFailure> {
        film.size = info.size.within(bounds)
        return Outcome.Success(Unit)
    }

    override fun close(): Unit = Unit

    companion object {
        val TURN: Duration = 30.seconds
        private val STEP: Duration = 40.milliseconds
        private val blue: List<Byte> = listOf(-1, 0, 0, -1)
        private val red: List<Byte> = listOf(0, 0, -1, -1)

        fun frameOf(size: VideoSize, time: Duration = Duration.ZERO): VideoFrame {
            val color = red.takeIf { time < TURN } ?: blue
            val bytes = ByteArray(size.width * size.height * color.size) { index -> color[index % color.size] }
            return VideoFrame(size = size, time = time, bytes = bytes)
        }
    }
}
