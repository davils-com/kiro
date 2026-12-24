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

import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.internal.VideoException
import com.davils.kiro.platform.video.frame.VideoFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

internal class DecodedStage(
    decoder: VideoDecoder,
    private val keeper: Timekeeper,
    scope: CoroutineScope,
) : Stage {
    private val reader = FrameReader(decoder = decoder, scope = scope)
    private var waiting: VideoFrame? = null
    private var latest = Duration.ZERO
    private var isFresh = true
    private var isDrained = false
    private var isWanted = false
    private var isStarted = false
    private var dropped = 0

    override val info: VideoInfo = decoder.info

    private val end: Duration get() = info.length ?: latest

    private val position: Duration
        get() {
            val place = maxOf(a = keeper.position(), b = Duration.ZERO)
            return minOf(a = place, b = info.length ?: place)
        }

    override val progress: StageProgress
        get() = StageProgress(position = position, buffered = end.takeIf { isDrained } ?: latest, dropped = dropped)

    override val phase: StagePhase
        get() {
            val isOver = isDrained && waiting == null && position >= end
            val isShown = !isFresh || isDrained
            return StagePhase.Over.takeIf { isOver }
                ?: StagePhase.Resting.takeIf { !isWanted && isShown }
                ?: StagePhase.Running.takeIf { isWanted && !isFresh && keeper.isRunning }
                ?: StagePhase.Waiting
        }

    override suspend fun turn(): VideoFrame? {
        if (!isStarted) go(null)
        if (waiting == null) receive()
        return waiting?.takeIf { ready -> isFresh || isDue(ready) }?.let { ready -> next(ready) }
    }

    private suspend fun next(ready: VideoFrame): VideoFrame {
        waiting = null
        isFresh = false
        val shown = latest(ready)
        catchUp(shown)
        return shown
    }

    private suspend fun catchUp(shown: VideoFrame) {
        val lag = keeper.position() - shown.time
        val isLost = isWanted && keeper.isRunning && lag > MOST * keeper.speed
        val place = shown.time + lag + AHEAD * keeper.speed
        if (!isLost || place >= end) return
        dropped += ((info.frameRate ?: USUAL_RATE) * (place - shown.time).toDouble(DurationUnit.SECONDS)).toInt()
        waiting?.release()
        waiting = null
        isDrained = false
        reader.start(place)
    }

    private suspend fun receive() {
        if (isDrained) return delay(WAIT)
        val found = reader.frames.tryReceive()
        waiting = found.getOrNull()
        waiting?.let { frame -> latest = maxOf(a = latest, b = frame.time) }
        isDrained = found.isClosed
        reader.failure?.takeIf { isDrained }?.let { failure -> throw VideoException(failure) }
        if (waiting == null) delay(BLINK)
    }

    private suspend fun isDue(frame: VideoFrame): Boolean {
        val ahead = (frame.time - keeper.position()) / keeper.speed
        val isRunning = isWanted && keeper.isRunning
        val pause = WAIT.takeIf { !isRunning || ahead > WAIT } ?: ahead
        if (pause.isPositive()) delay(pause)
        return isRunning && ahead <= WAIT
    }

    private fun latest(ready: VideoFrame): VideoFrame {
        val now = keeper.position()
        var shown = ready
        while (waiting == null) {
            val newer = reader.frames.tryReceive().getOrNull() ?: return shown
            latest = maxOf(a = latest, b = newer.time)
            val isLate = isWanted && newer.time <= now
            if (!isLate) waiting = newer
            if (isLate) shown = replaced(old = shown, by = newer)
        }
        return shown
    }

    private fun replaced(old: VideoFrame, by: VideoFrame): VideoFrame {
        dropped++
        old.release()
        return by
    }

    override suspend fun play() {
        isWanted = true
        if (!isStarted) go(null)
        keeper.play()
    }

    override suspend fun pause() {
        isWanted = false
        keeper.pause()
    }

    override suspend fun seek(position: Duration) {
        val place = position.coerceIn(minimumValue = Duration.ZERO, maximumValue = info.length ?: Duration.INFINITE)
        go(place)
        keeper.seek(place)
    }

    private suspend fun go(place: Duration?) {
        isStarted = true
        waiting?.release()
        waiting = null
        isFresh = true
        isDrained = false
        latest = place ?: latest
        reader.start(place)
    }

    override suspend fun fit(bounds: VideoSize) {
        reader.fit(bounds)
        val isShown = isStarted && !isWanted && !isFresh
        if (isShown) go(keeper.position())
    }

    override suspend fun adjust(settings: SoundSettings) {
        keeper.adjust(settings)
    }

    override suspend fun close() {
        waiting?.release()
        waiting = null
        try {
            keeper.close()
        } finally {
            withContext(NonCancellable) { reader.close() }
        }
    }

    private companion object {
        const val USUAL_RATE: Double = 25.0
        val WAIT: Duration = 20.milliseconds
        val BLINK: Duration = 4.milliseconds
        val MOST: Duration = 1.seconds
        val AHEAD: Duration = 500.milliseconds
    }
}
