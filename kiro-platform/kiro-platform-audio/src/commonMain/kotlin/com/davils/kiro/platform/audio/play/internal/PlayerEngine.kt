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

package com.davils.kiro.platform.audio.play.internal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerState
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.Repetition
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ChannelResult
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class PlayerEngine(
    output: AudioOutput,
    decoders: AudioDecoders,
    settings: StateFlow<SoundSettings>,
) {
    private val commands = Channel<suspend PlayerEngine.() -> Unit>(Channel.UNLIMITED)
    private val current = MutableStateFlow(PlayerState())
    private val queue = PlayerQueue()
    private val reader = QueueReader(decoders = decoders, queue = queue)
    private val voice = Voice(output = output, settings = settings)
    private var scope: CoroutineScope? = null
    private var job: Job? = null
    private var pieces: ReceiveChannel<Piece>? = null
    private var index = 0
    private var isWanted = false
    private var isDrained = false
    private var status = PlayerStatus.Idle
    private val steps = SteadyLoop(step = { attempted { step() }.onFailure { lost() } }) {
        fail(index = index, failure = noDevice, position = current.value.position)
    }

    val state: StateFlow<PlayerState> = current.asStateFlow()

    fun send(command: suspend PlayerEngine.() -> Unit) {
        val _ = commands.trySend(command)
    }

    suspend fun settle() {
        val turn = CompletableDeferred<Unit>(parent = job)
        val sent = commands.trySend { val _ = turn.complete(Unit) }
        if (sent.isFailure) turn.cancel()
        turn.join()
    }

    fun heard(frames: Int): AudioBlock? = voice.heard(frames)

    fun start(scope: CoroutineScope) {
        this.scope = scope
        val running = scope.launch {
            try {
                steps.run()
            } finally {
                voice.close()
            }
        }
        running.invokeOnCompletion { commands.close() }
        job = running
    }

    private suspend fun step() {
        val open = pieces
        val isRunning = isWanted && open != null
        if (!isRunning) return waiting()(this)
        val command = commands.tryReceive().getOrNull()
        if (command != null) return command(this)
        val next: suspend PlayerEngine.() -> Unit = select {
            commands.onReceive { found -> found }
            if (!isDrained && !voice.isHeld) open.onReceiveCatching { found -> { take(found) } }
            onTimeout(WAIT) { { rest() } }
        }
        next(this)
    }

    private suspend fun waiting(): suspend PlayerEngine.() -> Unit {
        val isLeft = status == PlayerStatus.Ended || voice.track == null
        if (!voice.isOpen || !isLeft) return commands.receive()
        return select {
            commands.onReceive { found -> found }
            onTimeout(REST) { { voice.close() } }
        }
    }

    private suspend fun take(found: ChannelResult<Piece>) {
        val failure = AudioFailure(AudioFailureReason.Damaged).takeIf { found.exceptionOrNull() != null }
        val broken = failure?.let { reason -> Piece.Broken(index = voice.next?.index ?: index, failure = reason) }
        val piece = found.getOrNull() ?: broken
        isDrained = piece == null
        when (piece) {
            null -> return rest()
            is Piece.Start -> voice.begin(piece)
            is Piece.Sound -> voice.say(piece)
            is Piece.End -> voice.end()
            is Piece.Broken -> return fail(index = piece.index, failure = piece.failure)
        }
        idle()
    }

    private suspend fun lost() {
        val isTrying = voice.isProven
        val position = current.value.position
        voice.close()
        if (!isTrying) return fail(index = index, failure = noDevice, position = position)
        delay(PATIENCE)
        go(index = index, position = position)
    }

    private suspend fun rest() {
        if (!isDrained) return idle()
        voice.finish()
        if (!voice.isOver) return idle()
        halt()
        isWanted = false
        status = PlayerStatus.Ended
        publish()
    }

    private fun idle() {
        status = voice.status
        publish()
    }

    private fun fail(index: Int, failure: AudioFailure, position: Duration = Duration.ZERO) {
        halt()
        voice.close()
        this.index = index
        isWanted = false
        status = PlayerStatus.Failed
        current.value = PlayerState(
            status = status,
            item = queue.items.getOrNull(index),
            position = position,
            failure = failure,
        )
    }

    private fun halt() {
        pieces?.cancel()
        pieces = null
        isDrained = false
    }

    private fun publish() {
        if (status == PlayerStatus.Failed) return
        val track = voice.track
        if (track != null) index = track.index
        val before = current.value
        val end = track?.run { info.length }.takeIf { status == PlayerStatus.Ended }
        current.value = PlayerState(
            status = status,
            item = queue.items.getOrNull(index),
            position = end ?: voice.position ?: before.position,
            buffered = voice.buffered,
            info = track?.info ?: before.info,
            isHeld = isWanted && voice.isHeld,
        )
    }

    private fun go(index: Int, position: Duration) {
        halt()
        voice.clear()
        this.index = index
        val item = queue.items.getOrNull(index)
        val ready = PlayerStatus.Loading.takeIf { isWanted } ?: PlayerStatus.Paused
        status = ready.takeIf { item != null } ?: PlayerStatus.Idle
        val info = current.value.run { info.takeIf { this.item == item } }
        current.value = PlayerState(status = status, item = item, position = position, info = info)
        if (item != null) read(index = index, position = position)
    }

    private fun read(index: Int, position: Duration) {
        halt()
        pieces = scope?.let { scope -> reader.read(scope = scope, index = index, position = position) }
    }

    fun load(items: List<PlayerItem>, index: Int, position: Duration) {
        queue.items = items
        go(index = index, position = position)
    }

    fun arrange(items: List<PlayerItem>) {
        val playing = queue.items.getOrNull(voice.next?.index ?: index)
        val place = items.indexOf(playing)
        val shift = place - (voice.next?.index ?: index)
        queue.items = items
        if (place < 0) return go(index = 0, position = Duration.ZERO)
        voice.move(shift)
        index += shift
        reread()
    }

    fun repeat(repetition: Repetition) {
        queue.repetition = repetition
        reread()
    }

    private fun reread() {
        val position = voice.nextPosition ?: current.value.position
        if (pieces != null) read(index = voice.next?.index ?: index, position = position)
        publish()
    }

    fun play() {
        if (queue.items.isEmpty()) return
        isWanted = true
        val isEnded = status == PlayerStatus.Ended
        val place = current.value.position.takeUnless { isEnded } ?: Duration.ZERO
        val isStarting = pieces == null
        if (isStarting) go(index = index.takeUnless { isEnded } ?: 0, position = place)
        voice.resume()
        if (isStarting) return
        idle()
    }

    fun pause() {
        isWanted = false
        val isHolding = status == PlayerStatus.Playing || status == PlayerStatus.Loading
        if (!isHolding) return
        voice.pause()
        status = PlayerStatus.Paused
        current.value = current.value.copy(status = status, isHeld = false)
    }

    fun seek(position: Duration) {
        val length = current.value.info?.length ?: Duration.INFINITE
        go(index = index, position = position.coerceIn(minimumValue = Duration.ZERO, maximumValue = length))
    }

    fun select(index: Int) {
        if (index in queue.items.indices) go(index = index, position = Duration.ZERO)
    }

    fun skip(step: Int) {
        queue.neighbor(index = index, step = step)?.let(::select)
    }

    fun use(device: AudioDevice?) {
        val position = current.value.position
        voice.use(device)
        if (pieces != null) go(index = index, position = position)
    }

    private companion object {
        val noDevice: AudioFailure = AudioFailure(AudioFailureReason.NoDevice)
        val WAIT: Duration = 20.milliseconds
        val PATIENCE: Duration = 200.milliseconds
        val REST: Duration = 2.seconds
    }
}
