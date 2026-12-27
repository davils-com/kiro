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

package com.davils.kiro.platform.video.decode.internal.macos

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.Completions
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.releaseAll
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.foreign.MemorySegment
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@DavilsPlatformBinding
internal class MovieVideo private constructor(
    private val source: NativeBytes,
    private val asset: MemorySegment,
    private val loader: MovieLoader,
) : RawVideo {
    private val pool = FramePool()
    private var movie: MovieTrack? = null
    private var reader: MovieReader? = null
    private var start = Duration.ZERO
    private var last: Duration? = null
    private var size: VideoSize? = null

    override val info: VideoInfo get() = opened().info

    private fun opened(): MovieTrack = checkNotNull(movie) { "The video is not open" }

    private suspend fun prepare(container: VideoContainer) {
        var track: MemorySegment? = null
        builtOn({ track?.let(ObjectiveC::release) }) {
            coroutineScope {
                val watching = launch { watch() }
                track = firstTrack()
                watching.cancel()
            }
            val found = track ?: throw VideoException(VideoFailureReason.Unsupported)
            val known = ObjectiveC.pooled { MovieTrack(asset = asset, track = found, container = container) }
            size = known.info.size.within(CheckedDecoder.LARGEST)
            movie = known
        }
    }

    private suspend fun watch() {
        while (!source.isOverdue) delay(GLANCE)
        error("AVFoundation does not answer")
    }

    private suspend fun firstTrack(): MemorySegment? = suspendCancellableCoroutine { waiting ->
        ObjectiveC.pooled {
            val handler = Completions.of { tracks, _ ->
                val first = tracks.takeUnless(ObjectiveC::isNil)?.let { all -> ObjectiveC.ask(all, "firstObject") }
                val track = first?.takeUnless(ObjectiveC::isNil)?.let { found -> ObjectiveC.ask(found, "retain") }
                waiting.resume(track) { _, lost, _ -> lost?.let(ObjectiveC::release) }
            }
            val video = Movies.constant("AVMediaTypeVideo")
            ObjectiveC.tell(asset, "loadTracksWithMediaType:completionHandler:", video, handler)
        }
    }

    override suspend fun next(): VideoFrame? = source.watched(release = { frame -> frame?.release() }) {
        val open = reader ?: read(start)
        var frame: VideoFrame? = null
        while (frame == null && !open.isOver) {
            currentCoroutineContext().ensureActive()
            check(!source.isOverdue) { "AVFoundation does not answer" }
            frame = open.take()?.let(::unseen)
        }
        last = frame?.time ?: last
        frame
    }

    private fun unseen(frame: VideoFrame): VideoFrame? {
        val isSeen = last?.let { time -> frame.time <= time } == true
        if (isSeen) frame.release()
        return frame.takeUnless { isSeen }
    }

    private fun read(from: Duration): MovieReader {
        val created = MovieReader(
            asset = asset,
            movie = opened(),
            pool = pool,
            start = from,
            size = checkNotNull(size) { "The video is not open" },
        )
        reader = created
        return created
    }

    private fun stop() {
        val open = reader
        reader = null
        open?.close()
    }

    override suspend fun seek(position: Duration) {
        source.watched { stop() }
        start = position
        last = null
    }

    override suspend fun fit(size: VideoSize) {
        source.watched { stop() }
        this.size = size
        start = last ?: start
    }

    override fun close() {
        source.close()
        releaseAll(::stop, { ObjectiveC.pooled(::leave) }, loader::close)
    }

    private fun leave() {
        releaseAll(
            { movie?.run { ObjectiveC.release(track) } },
            { ObjectiveC.tell(asset, "cancelLoading") },
            { ObjectiveC.release(asset) },
        )
    }

    companion object {
        private const val NO_REFERENCES: Long = 0xFFFF
        private val GLANCE: Duration = 100.milliseconds
        private val types: Map<VideoContainer, String> = mapOf(
            VideoContainer.Mp4 to "public.mpeg-4",
            VideoContainer.QuickTime to "com.apple.quicktime-movie",
            VideoContainer.Avi to "public.avi",
        )

        suspend fun open(film: SystemFilm, source: NativeBytes): RawVideo {
            if (!NativeLibrary.isPresent) throw VideoException(VideoFailureReason.NoCodecs)
            val type = types[film.container] ?: throw VideoException(VideoFailureReason.Unsupported)
            val loader = MovieLoader(bytes = source, type = type)
            val video = builtOn(loader::close) {
                MovieVideo(source = source, asset = assetOf(loader), loader = loader)
            }
            builtOn(video::close) { video.prepare(film.container) }
            return video
        }

        private fun assetOf(loader: MovieLoader): MemorySegment = ObjectiveC.pooled {
            val address = ObjectiveC.string("kiro-video://film/${UUID.randomUUID()}")
            val url = ObjectiveC.ask(Movies.type("NSURL"), "URLWithString:", address)
            val exact = Movies.constant("AVURLAssetPreferPreciseDurationAndTimingKey")
            val references = Movies.constant("AVURLAssetReferenceRestrictionsKey")
            val options = ObjectiveC.ask(Movies.type("NSMutableDictionary"), "dictionary")
            ObjectiveC.tell(options, "setObject:forKey:", Movies.number(1), exact)
            ObjectiveC.tell(options, "setObject:forKey:", Movies.number(NO_REFERENCES), references)
            val asset = ObjectiveC.ask(Movies.type("AVURLAsset"), "URLAssetWithURL:options:", url, options)
            loader.serve(asset)
            ObjectiveC.ask(asset, "retain")
        }
    }
}
