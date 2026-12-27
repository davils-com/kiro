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

package com.davils.kiro.platform.video.decode

import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.CheckedDecoder
import com.davils.kiro.platform.video.decode.internal.ReaderLease
import com.davils.kiro.platform.video.decode.internal.SystemFilm
import com.davils.kiro.platform.video.decode.internal.VideoException
import com.davils.kiro.platform.video.decode.internal.guarded
import com.davils.kiro.platform.video.decode.internal.headOf
import com.davils.kiro.platform.video.decode.internal.orThrow
import com.davils.kiro.platform.video.decode.internal.pictureAt
import com.davils.kiro.platform.video.decode.internal.readable
import com.davils.kiro.platform.video.decode.internal.systemDecoderOf
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

/**
 * Opens videos. It knows a file by its content, never by its name.
 *
 * The factories of the application come first. Everything else is decoded by the operating system: AVFoundation on
 * macOS, Media Foundation on Windows, GStreamer on Linux, and the browser. Which codecs there are is up to the system;
 * H.264 in MP4 plays nearly everywhere. These decoders are native code Kiro cannot check, so an application that opens
 * videos of strangers may leave them out.
 *
 * @property factories the formats the application adds, asked in their order.
 * @property isAskingSystem whether the operating system reads videos.
 * @since 1.0.0
 */
public class VideoDecoders(
    public val factories: List<VideoDecoderFactory> = emptyList(),
    public val isAskingSystem: Boolean = true,
) {
    /**
     * Opens a video.
     *
     * @param source where the bytes come from.
     * @return the decoder, which the caller closes, or why the video cannot be read.
     * @since 1.0.0
     */
    public suspend fun open(source: MediaSource): Outcome<VideoDecoder, VideoFailure> =
        guarded(argument = source, block = ::opened)

    private suspend fun opened(source: MediaSource): VideoDecoder {
        val lease = ReaderLease(readable(source::open))
        try {
            return decoderOf(source = source, lease = lease)
        } finally {
            lease.end()
        }
    }

    private suspend fun decoderOf(source: MediaSource, lease: ReaderLease): VideoDecoder {
        val head = headOf(lease.reader)
        return added(source = source, head = head) ?: system(lease = lease, head = head)
    }

    private suspend fun added(source: MediaSource, head: ByteString): VideoDecoder? =
        factories.firstNotNullOfOrNull { factory -> asking(factory, source, head) }

    private suspend fun system(lease: ReaderLease, head: ByteString): VideoDecoder {
        if (!isAskingSystem) throw VideoException(VideoFailureReason.Unsupported)
        val raw = systemDecoderOf(SystemFilm.of(reader = lease.reader, head = head))
        lease.keep()
        return CheckedDecoder(raw = raw, reader = lease.reader)
    }

    internal suspend fun isAdded(source: MediaSource, head: ByteString): Boolean = factories.any { factory ->
        val isKnown = factory.open(source = source, head = head)?.use { true }
        isKnown == true
    }

    /**
     * Takes one picture out of a video, such as for a preview.
     *
     * @param source where the bytes come from.
     * @param position the place of the picture, from the start of the video. Behind the end it is the last one.
     * @param bounds the space there is. The picture keeps its shape and is never enlarged.
     * @return the picture, or why there is none.
     * @throws IllegalArgumentException if [position] lies before the start.
     * @since 1.0.0
     */
    public suspend fun still(
        source: MediaSource,
        position: Duration = Duration.ZERO,
        bounds: VideoSize? = null,
    ): Outcome<VideoFrame, VideoFailure> {
        require(position >= Duration.ZERO) { "A video has no picture at $position" }
        return guarded {
            val opened = open(source).orThrow()
            opened.use { decoder ->
                bounds?.let { space -> decoder.fit(space).orThrow() }
                val frame = stillOf(decoder = decoder, position = position, bounds = bounds)
                frame ?: throw VideoException(VideoFailureReason.Damaged)
            }
        }
    }

    private suspend fun first(decoder: VideoDecoder, position: Duration): VideoFrame? {
        if (position == Duration.ZERO) return decoder.read().orThrow()
        return decoder.pictureAt(position)
    }

    private suspend fun stillOf(decoder: VideoDecoder, position: Duration, bounds: VideoSize?): VideoFrame? {
        var frame = first(decoder = decoder, position = position)
        var left = TRIES
        while (left > 0 && frame != null && frame.size != frame.size.within(bounds ?: frame.size)) {
            left--
            frame.release()
            frame = decoder.pictureAt(position)
        }
        return frame
    }

    private companion object {
        const val TRIES: Int = 4
        val asking: suspend (VideoDecoderFactory, MediaSource, ByteString) -> VideoDecoder? = VideoDecoderFactory::open
    }
}
