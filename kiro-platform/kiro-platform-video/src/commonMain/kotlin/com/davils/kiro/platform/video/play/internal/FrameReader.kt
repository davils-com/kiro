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

import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.internal.guarded
import com.davils.kiro.platform.video.decode.internal.orThrow
import com.davils.kiro.platform.video.decode.internal.pictureAt
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlin.concurrent.Volatile
import kotlin.time.Duration

internal class FrameReader(private val decoder: VideoDecoder, private val scope: CoroutineScope) {
    private var job: Job? = null

    @Volatile
    private var bounds: VideoSize? = null
    private var fitted: VideoSize? = null

    var frames: Channel<VideoFrame> = channel()
        private set

    @Volatile
    var failure: VideoFailure? = null
        private set

    fun fit(bounds: VideoSize) {
        this.bounds = bounds
    }

    suspend fun start(position: Duration?) {
        stop()
        val open = channel()
        frames = open
        failure = null
        job = scope.async { read(open = open, position = position) }
    }

    private suspend fun read(open: Channel<VideoFrame>, position: Duration?) {
        var ended: VideoFailure? = VideoFailure(VideoFailureReason.Damaged)
        try {
            val read: Outcome<Unit, VideoFailure> = guarded {
                fit()
                position?.let { place -> decoder.pictureAt(place) }?.let { frame -> open.send(frame) }
                pump(open)
            }
            ended = read.failureOrNull()
        } finally {
            failure = ended
            open.close()
        }
    }

    private suspend fun fit() {
        val wanted = bounds?.takeUnless { space -> space == fitted } ?: return
        fitted = null
        decoder.fit(wanted).orThrow()
        fitted = wanted
    }

    private suspend fun pump(open: Channel<VideoFrame>) {
        while (true) {
            fit()
            open.send(decoder.read().orThrow() ?: return)
        }
    }

    suspend fun stop() {
        job?.cancelAndJoin()
        job = null
        frames.cancel()
    }

    suspend fun close() {
        stop()
        val _ = isolated { decoder.close() }
    }

    private companion object {
        const val READY: Int = 2

        fun channel(): Channel<VideoFrame> =
            Channel(capacity = READY, onUndeliveredElement = { frame -> frame.release() })
    }
}
