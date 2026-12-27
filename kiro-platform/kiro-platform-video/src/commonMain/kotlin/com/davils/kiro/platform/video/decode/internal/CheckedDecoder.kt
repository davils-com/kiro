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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlin.time.Duration

internal class CheckedDecoder(private val raw: RawVideo, private val reader: MediaReader) : VideoDecoder {
    private var size: VideoSize? = raw.info.size.within(LARGEST)
    private var isClosed = false

    override val info: VideoInfo get() = raw.info

    override suspend fun read(): Outcome<VideoFrame?, VideoFailure> = checked { raw.next() }

    override suspend fun seek(position: Duration): Outcome<Unit, VideoFailure> {
        require(position >= Duration.ZERO) { "A video has no place at $position" }
        return checked { raw.seek(minOf(a = position, b = info.length ?: position)) }
    }

    override suspend fun fit(bounds: VideoSize): Outcome<Unit, VideoFailure> = checked {
        val wanted = info.size.within(bounds).within(LARGEST)
        val isOther = wanted != size
        size = null
        if (isOther) raw.fit(wanted)
        size = wanted
    }

    private suspend inline fun <T> checked(block: () -> T): Outcome<T, VideoFailure> {
        if (isClosed) return closed
        return guarded(block)
    }

    override fun close() {
        if (isClosed) return
        isClosed = true
        val _ = isolated { raw.close() }
        val _ = isolated { reader.close() }
    }

    companion object {
        val LARGEST: VideoSize = VideoSize(width = 1_920, height = 1_920)
        private val closed: Outcome.Failure<VideoFailure> = Outcome.Failure(VideoFailure(VideoFailureReason.Closed))
    }
}
