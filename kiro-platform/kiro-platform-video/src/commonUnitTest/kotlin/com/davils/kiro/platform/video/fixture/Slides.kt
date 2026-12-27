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

import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoderFactory
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.delay
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal class Slides(
    private val length: Duration = 300.seconds,
    private val step: Duration = 60.seconds,
    private val latency: Duration = Duration.ZERO,
) : VideoDecoderFactory {
    val seeks: MutableList<Duration> = mutableListOf()

    override suspend fun open(source: MediaSource, head: ByteString): VideoDecoder = object : VideoDecoder {
        private var place = Duration.ZERO

        override val info: VideoInfo = VideoInfo(
            container = VideoContainer.Mp4,
            codec = VideoCodec.H264,
            size = VideoSize(width = 1, height = 1),
            frameRate = 25.0,
            length = this@Slides.length,
        )

        override suspend fun read(): Outcome<VideoFrame?, VideoFailure> {
            delay(1.milliseconds + latency.takeIf { place == step }.orZero())
            val frame = VideoFrame(size = info.size, time = place, bytes = ByteArray(PIXEL))
            place += step
            return Outcome.Success(frame.takeIf { frame.time < this@Slides.length })
        }

        override suspend fun seek(position: Duration): Outcome<Unit, VideoFailure> {
            seeks += position
            place = step * (position / step).toInt()
            return Outcome.Success(Unit)
        }

        override suspend fun fit(bounds: VideoSize): Outcome<Unit, VideoFailure> = Outcome.Success(Unit)

        override fun close(): Unit = Unit
    }

    private fun Duration?.orZero(): Duration = this ?: Duration.ZERO

    private companion object {
        const val PIXEL: Int = 4
    }
}
