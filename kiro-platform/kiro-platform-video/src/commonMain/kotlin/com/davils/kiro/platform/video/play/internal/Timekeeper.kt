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

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerState
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.audio.source.MediaSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark

internal class Timekeeper(track: SoundTrack, source: MediaSource) {
    private val time = track.time
    private val player = AudioPlayer(output = track.output, decoders = track.decoders, context = track.context)
    private var base = Duration.ZERO
    private var since: TimeMark? = null
    private var seen: PlayerState? = null
    private var isWanted = false
    private var isSilent = false
    private var isLost = false
    private var isMissing = false
    private var target: Duration? = null

    var speed: Double = 1.0
        private set

    val isRunning: Boolean get() = since != null

    init {
        player.load(listOf(PlayerItem(id = "film", source = source)))
    }

    private val estimate: Duration get() = base + (since?.elapsedNow() ?: Duration.ZERO) * speed

    fun position(): Duration {
        val now = player.state.value
        val isNews = !isSilent && now !== seen
        seen = now
        if (isNews) take(now)
        return estimate
    }

    private fun take(now: PlayerState) {
        when (now.status) {
            PlayerStatus.Playing -> arrive(now.position)
            PlayerStatus.Paused, PlayerStatus.Loading -> hold(target ?: now.position)
            PlayerStatus.Ended -> goSilent()
            PlayerStatus.Failed -> lose(now.failure)
            PlayerStatus.Idle -> Unit
        }
    }

    private fun arrive(heard: Duration) {
        val place = target ?: heard
        if (heard < place - SLACK) return
        target = null
        move(maxOf(a = heard, b = place))
    }

    private fun move(heard: Duration) {
        val difference = heard - estimate
        val isSteady = since != null && difference.absoluteValue < SLACK
        base = (estimate + difference / SMOOTHING).takeIf { isSteady } ?: heard
        since = time.markNow()
    }

    private fun hold(place: Duration) {
        base = place
        since = null
    }

    private fun lose(failure: AudioFailure?) {
        isMissing = failure?.reason == AudioFailureReason.NoDevice
        isLost = !isMissing
        goSilent()
    }

    private fun goSilent() {
        base = estimate
        target = null
        isSilent = true
        since = time.markNow().takeIf { isWanted }
    }

    suspend fun play() {
        val _ = position()
        isWanted = true
        if (isMissing) return seek(estimate)
        if (isSilent) return run { since = since ?: time.markNow() }
        player.play()
        player.settle()
    }

    suspend fun pause() {
        hold(position())
        isWanted = false
        player.pause()
        player.settle()
    }

    suspend fun seek(position: Duration) {
        val _ = position()
        hold(position)
        if (isLost) return run { since = time.markNow().takeIf { isWanted } }
        isMissing = false
        target = position
        player.seek(position)
        player.settle()
        val isHeld = player.state.value.status == PlayerStatus.Paused
        if (isWanted && isHeld) player.play()
        isSilent = false
        seen = null
    }

    fun adjust(settings: SoundSettings) {
        base = position()
        since = since?.let { time.markNow() }
        speed = settings.speed.toDouble()
        player.adjust(settings)
    }

    fun close() {
        player.close()
    }

    private companion object {
        const val SMOOTHING: Int = 8
        val SLACK: Duration = 60.milliseconds
    }
}
