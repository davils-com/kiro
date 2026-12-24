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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.video.decode.internal.windows

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kiro.platform.foreign.windows.MediaFoundation
import com.davils.kiro.platform.foreign.windows.MediaFoundationReader
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.CheckedDecoder
import com.davils.kiro.platform.video.decode.internal.NativePicture
import com.davils.kiro.platform.video.decode.internal.RawVideo
import com.davils.kiro.platform.video.decode.internal.SystemFilm
import com.davils.kiro.platform.video.decode.internal.VideoException
import com.davils.kiro.platform.video.decode.internal.watched
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.frame.internal.FramePool
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.time.Duration

@DavilsPlatformBinding
internal class FoundationVideo private constructor(
    private val source: NativeBytes,
    private val reader: MediaFoundationReader,
    private val format: FoundationFormat,
) : RawVideo {
    private val pool = FramePool()
    private var start = Duration.ZERO
    private var size = format.info.size
    private var stride = 0L

    override val info: VideoInfo get() = format.info

    override suspend fun next(): VideoFrame? = source.watched(release = { frame -> frame?.release() }) {
        var frame: VideoFrame? = null
        while (frame == null && !reader.isOver) {
            currentCoroutineContext().ensureActive()
            check(!source.isOverdue) { "Media Foundation does not answer" }
            frame = reader.take(::frameOf)
        }
        frame
    }

    private fun frameOf(sample: ComObject, time: Duration): VideoFrame? {
        val end = time + (MediaFoundationReader.durationOf(sample) ?: Duration.ZERO)
        val isEarly = time < start && end <= start
        if (isEarly) return null
        return MediaFoundationReader.content(sample) { content ->
            val picture = NativePicture(
                memory = content,
                stride = stride,
                size = format.lying(size),
                turns = format.turns,
            )
            picture.frame(time = time, pool = pool)
        }
    }

    override suspend fun seek(position: Duration) {
        source.watched { reader.seek(position) }
        start = position
    }

    override suspend fun fit(size: VideoSize) {
        source.watched { choose(size) }
    }

    private fun choose(wanted: VideoSize) {
        reader.choose(format.wanted(wanted))
        val [width, height, step] = reader.current { type ->
            val [width, height] = MediaFoundation.pair(owner = type, key = FoundationKeys.SIZE)
            val known = isolated { MediaFoundation.number(owner = type, key = FoundationKeys.STRIDE) }
            listOf(width, height, known.getOrDefault(width * Limits.PIXEL))
        }
        size = format.lying(VideoSize(width = width, height = height))
        stride = step.toLong()
    }

    override fun close() {
        reader.close()
    }

    companion object {
        private const val STREAM: Int = -4
        private val types: Map<VideoContainer, String> = mapOf(
            VideoContainer.Mp4 to "video/mp4",
            VideoContainer.QuickTime to "video/quicktime",
            VideoContainer.Matroska to "video/x-matroska",
            VideoContainer.Avi to "video/avi",
            VideoContainer.Ogg to "video/ogg",
        )

        fun open(film: SystemFilm, source: NativeBytes): RawVideo {
            if (!MediaFoundation.isReady) throw VideoException(VideoFailureReason.NoCodecs)
            val reader = readerOf(film = film, source = source)
            return builtOn(reader::close) { videoOf(film = film, source = source, reader = reader) }
        }

        private fun readerOf(film: SystemFilm, source: NativeBytes): MediaFoundationReader {
            val opened = isolated {
                MediaFoundationReader(
                    stream = STREAM,
                    bytes = source,
                    type = types[film.container],
                    options = listOf(FoundationKeys.PROCESSING),
                )
            }
            return opened.getOrElse { throw VideoException(VideoFailureReason.Unsupported) }
        }

        private fun videoOf(film: SystemFilm, source: NativeBytes, reader: MediaFoundationReader): RawVideo {
            val format = reader.native { type ->
                FoundationFormat(type = type, reader = reader, container = film.container)
            }
            val video = FoundationVideo(source = source, reader = reader, format = format)
            val chosen = isolated { video.choose(format.info.size.within(CheckedDecoder.LARGEST)) }
            if (chosen.isFailure) throw VideoException(VideoFailureReason.Unsupported)
            return video
        }
    }
}
