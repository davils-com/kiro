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

package com.davils.kiro.platform.video.decode.internal.linux

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.linux.GStreamer
import com.davils.kiro.platform.foreign.linux.GStreamerPipeline
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.CheckedDecoder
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
import java.util.UUID
import kotlin.time.Duration

@DavilsPlatformBinding
internal class GstVideo private constructor(
    private val source: NativeBytes,
    private val pipeline: GStreamerPipeline,
) : RawVideo {
    private val pool = FramePool()
    private var waiting: VideoFrame? = null
    private var known: VideoInfo? = null

    override val info: VideoInfo get() = checkNotNull(known) { "The video is not open" }

    private suspend fun prepare(container: VideoContainer) {
        pipeline.start()
        val [first, rate] = firstOf() ?: throw VideoException(VideoFailureReason.Unsupported)
        waiting = first
        val found = VideoInfo(
            container = container,
            codec = codecOf(pipeline.videoCodec().orEmpty()),
            size = first.size,
            frameRate = rate,
            length = pipeline.length(),
        )
        known = found
        shrink(found.size)
    }

    private suspend fun firstOf(): Pair<VideoFrame, Double?>? {
        var found: Pair<VideoFrame, Double?>? = null
        var isOpen = true
        while (found == null && isOpen) {
            currentCoroutineContext().ensureActive()
            val taken = isolated {
                pipeline.take { sample ->
                    GstPicture.frameOf(sample = sample, pool = pool) to GstPicture.rateOf(sample)
                }
            }
            found = taken.getOrNull()
            isOpen = taken.isSuccess && !pipeline.isOver && !source.isOverdue
        }
        return found
    }

    private fun shrink(size: VideoSize) {
        val small = size.within(CheckedDecoder.LARGEST)
        if (small == size) return
        resize(small)
        go(Duration.ZERO)
    }

    private fun resize(size: VideoSize) {
        val caps = "$CAPS,width=${size.width},height=${size.height}"
        pipeline.change(element = LAST, property = "caps", value = caps)
    }

    private fun go(position: Duration) {
        waiting?.release()
        waiting = null
        pipeline.seek(position = position, isExact = true)
    }

    private fun codecOf(name: String): VideoCodec =
        codecs.entries.firstOrNull { [part, _] -> name.contains(other = part, ignoreCase = true) }?.value
            ?: VideoCodec.Other

    override suspend fun next(): VideoFrame? = source.watched(release = { frame -> frame?.release() }) {
        var frame = waiting
        waiting = null
        while (frame == null && !pipeline.isOver) {
            currentCoroutineContext().ensureActive()
            check(!source.isOverdue) { "GStreamer does not answer" }
            frame = pipeline.take { sample -> GstPicture.frameOf(sample = sample, pool = pool) }
        }
        frame
    }

    override suspend fun seek(position: Duration) {
        source.watched { go(position) }
    }

    override suspend fun fit(size: VideoSize) {
        source.watched { resize(size) }
    }

    override fun close() {
        waiting?.release()
        pipeline.close()
    }

    companion object {
        private const val CAPS: String = "video/x-raw,format=BGRx,pixel-aspect-ratio=1/1"
        private val LAST: String = "size-${UUID.randomUUID()}"
        private const val INPUT: String = "appsrc name=in ! decodebin caps=video/x-raw(ANY) expose-all-streams=false"
        private val OUTPUT: String = "videoconvert ! videoflip video-direction=auto ! videoscale ! videoconvert ! " +
            "capsfilter name=$LAST caps=$CAPS ! appsink name=out sync=false max-buffers=2"

        private val codecs: Map<String, VideoCodec> = mapOf(
            "264" to VideoCodec.H264,
            "265" to VideoCodec.H265,
            "HEVC" to VideoCodec.H265,
            "AV1" to VideoCodec.Av1,
            "VP8" to VideoCodec.Vp8,
            "VP9" to VideoCodec.Vp9,
            "ProRes" to VideoCodec.ProRes,
            "Theora" to VideoCodec.Theora,
            "MPEG-4" to VideoCodec.Mpeg4,
        )

        suspend fun open(film: SystemFilm, source: NativeBytes): RawVideo {
            if (!GStreamer.isReady) throw VideoException(VideoFailureReason.NoCodecs)
            val script = "$INPUT sink-caps=${film.kind.caps} ! $OUTPUT"
            val pipeline = isolated { GStreamerPipeline(script = script, bytes = source) }
            val video = GstVideo(
                source = source,
                pipeline = pipeline.getOrElse { throw VideoException(VideoFailureReason.NoCodecs) },
            )
            builtOn(video::close) { video.prepare(film.container) }
            return video
        }
    }
}
