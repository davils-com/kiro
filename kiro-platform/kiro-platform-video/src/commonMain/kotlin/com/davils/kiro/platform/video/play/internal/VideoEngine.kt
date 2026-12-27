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

import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.VideoException
import com.davils.kiro.platform.video.decode.internal.guarded
import com.davils.kiro.platform.video.decode.internal.orThrow
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.play.VideoState
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlin.time.Duration

internal class VideoEngine(private val opener: StageOpener, private val settings: StateFlow<SoundSettings>) {
    private val commands = Channel<suspend VideoEngine.() -> Unit>(Channel.UNLIMITED)
    private val current = MutableStateFlow(VideoState())
    private val picture = MutableStateFlow<VideoFrame?>(null)
    private val turns = MutableStateFlow(0)
    private val places = MutableStateFlow(0)
    private var stage: Stage? = null
    private var bounds: VideoSize? = null
    private var isWanted = false
    private var isSeeking = false
    private var job: Job? = null

    val state: StateFlow<VideoState> = current.asStateFlow()
    val frame: StateFlow<VideoFrame?> = picture.asStateFlow()

    fun send(command: suspend VideoEngine.() -> Unit) {
        val _ = commands.trySend(command)
    }

    suspend fun settle() {
        val turn = CompletableDeferred<Unit>(parent = job)
        val sent = commands.trySend { val _ = turn.complete(Unit) }
        if (sent.isFailure) turn.cancel()
        turn.join()
    }

    fun start(scope: CoroutineScope) {
        val running = scope.launch {
            try {
                while (true) {
                    val done = guarded { step() }
                    done.failureOrNull()?.let { failure -> fail(failure) }
                }
            } finally {
                withContext(NonCancellable) { clear() }
            }
        }
        running.invokeOnCompletion(::end)
        job = running
    }

    private fun end(error: Throwable?) {
        commands.close()
        val isBroken = error != null && error !is CancellationException
        if (isBroken) current.value = failed(VideoFailure(VideoFailureReason.Damaged))
    }

    private fun failed(failure: VideoFailure): VideoState =
        VideoState(status = PlayerStatus.Failed, info = current.value.info, failure = failure)

    private suspend fun step() {
        val open = stage
        val phase = open?.phase ?: StagePhase.Resting
        val isHolding = open == null || !isWanted
        val command = commands.tryReceive().getOrNull() ?: commands.takeIf { isHolding && phase in resting }?.receive()
        if (command != null) return command(this)
        open?.turn()?.let(::show)
        open?.let { running -> publish(running) }
    }

    private fun show(frame: VideoFrame?) {
        isSeeking = false
        val old = picture.value
        picture.value = frame
        old?.release()
    }

    private suspend fun publish(open: Stage) {
        if (isWanted && open.phase == StagePhase.Over) {
            isWanted = false
            open.pause()
            current.value = stateOf(open = open, status = PlayerStatus.Ended)
            return
        }
        val playing = PlayerStatus.Playing.takeIf { open.phase == StagePhase.Running } ?: PlayerStatus.Loading
        val held = PlayerStatus.Ended.takeIf { current.value.status == it } ?: PlayerStatus.Paused
        current.value = stateOf(open = open, status = playing.takeIf { isWanted } ?: held)
    }

    private fun stateOf(open: Stage, status: PlayerStatus): VideoState {
        val progress = open.progress
        return VideoState(
            status = status,
            info = open.info,
            position = progress.position,
            buffered = progress.buffered,
            dropped = progress.dropped,
        )
    }

    private suspend fun fail(failure: VideoFailure) {
        clear()
        isWanted = false
        current.value = failed(failure)
    }

    private suspend fun clear() {
        try {
            withContext(NonCancellable) { stage?.close() }
        } finally {
            stage = null
            show(null)
        }
    }

    fun load(source: MediaSource?, position: Duration) {
        val turn = turns.updateAndGet { count -> count + 1 }
        send { load(source = source, position = position, turn = turn) }
    }

    private suspend fun load(source: MediaSource?, position: Duration, turn: Int) {
        clear()
        val isLast = turns.value == turn
        current.value = VideoState(status = PlayerStatus.Loading.takeIf { source != null } ?: PlayerStatus.Idle)
        if (source == null || !isLast) return
        val open = opened(source = source, turn = turn) ?: return
        stage = open
        open.adjust(settings.value)
        bounds?.let { space -> open.fit(space) }
        if (position > Duration.ZERO) open.seek(position)
        if (isWanted) open.play()
        publish(open)
    }

    private suspend fun opened(source: MediaSource, turn: Int): Stage? {
        var made: Stage? = null
        var opened: Outcome<Unit, VideoFailure>? = null
        try {
            opened = supervisorScope {
                val opening = async { guarded { made = opener.open(source) } }
                val watching = launch {
                    turns.first { last -> last != turn }
                    opening.cancel()
                }
                opening.join()
                watching.cancel()
                opening.takeUnless { left -> left.isCancelled }?.await()
            }
        } finally {
            if (opened == null) withContext(NonCancellable) { made?.close() }
        }
        val isLost = opened == null && turns.value == turn
        if (isLost) throw VideoException(VideoFailureReason.Damaged)
        opened?.orThrow()
        return made.takeIf { opened != null }
    }

    suspend fun play() {
        val open = stage
        val isOver = current.value.status == PlayerStatus.Ended || open?.phase == StagePhase.Over
        isWanted = open != null || current.value.status == PlayerStatus.Idle
        if (open == null) return
        if (isOver) open.seek(Duration.ZERO)
        current.value = current.value.copy(status = PlayerStatus.Loading)
        open.play()
        publish(open)
    }

    suspend fun pause() {
        isWanted = false
        val open = stage ?: return
        open.pause()
        publish(open)
    }

    fun goTo(position: Duration) {
        val place = places.updateAndGet { count -> count + 1 }
        send {
            finishSeek()
            if (places.value == place) seek(position)
        }
    }

    private suspend fun finishSeek() {
        repeat(PATIENCE) {
            if (!isSeeking || stage?.phase in resting) return
            stage?.turn()?.let(::show)
        }
    }

    private suspend fun seek(position: Duration) {
        val open = stage ?: return
        isSeeking = true
        open.seek(position)
        current.value = stateOf(open = open, status = PlayerStatus.Paused)
        publish(open)
    }

    suspend fun fit(bounds: VideoSize) {
        this.bounds = bounds
        stage?.fit(bounds)
    }

    suspend fun adjust() {
        stage?.adjust(settings.value)
    }

    private companion object {
        const val PATIENCE: Int = 100
        val resting: Set<StagePhase> = setOf(StagePhase.Resting, StagePhase.Over)
    }
}
