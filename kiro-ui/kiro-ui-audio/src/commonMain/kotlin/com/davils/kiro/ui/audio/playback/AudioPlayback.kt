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

package com.davils.kiro.ui.audio.playback

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerState
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.Repetition
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.AudioPlayerState
import com.davils.kiro.ui.audio.RepeatMode
import com.davils.kiro.ui.audio.Track
import com.davils.kiro.ui.audio.TrackId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * Lets an [AudioPlayer] play what an [AudioPlayerState] shows, and the state show what the player really does.
 *
 * Pass [onAction] to the players of Kiro instead of [AudioPlayerState.apply], and keep [follow] running for as long as
 * they are shown. [rememberAudioPlayback] does both the opening and the following.
 *
 * @property state what the players show.
 * @property player what is heard.
 * @param source opens the sound of a track.
 * @since 1.0.0
 */
@Stable
public class AudioPlayback(
    public val state: AudioPlayerState,
    public val player: AudioPlayer,
    private val source: (Track) -> MediaSource,
) {
    private val requests = Channel<Int>(Channel.CONFLATED)
    private var asked = 0
    private var done = 0
    private var tracks: List<Track>? = null
    private var loads = 0
    private var repetition = Repetition.Off
    private val isOutdated: Boolean get() = tracks == null || loads != state.loads

    /**
     * Why the current track cannot be played, or `null` when it can.
     *
     * @since 1.0.0
     */
    public var failure: AudioFailure? by mutableStateOf(null)
        private set

    /**
     * Does what a player asks for, in the state at once and in the sound as soon as possible.
     *
     * @param action the action to handle.
     * @since 1.0.0
     */
    public fun onAction(action: AudioAction) {
        val track = state.current
        val position = state.position
        val hasPlayed = state.isPlaying
        state.apply(action)
        if (tracks != null && isOutdated) return load()
        arrange()
        shape()
        when {
            state.current != track -> player.select(state.place)
            state.position != position -> player.seek(state.position)
        }
        when {
            !state.isPlaying && hasPlayed -> player.pause()
            state.isPlaying -> player.play()
        }
        ask()
    }

    /**
     * Follows the player and the queue of the state until it is cancelled.
     *
     * @since 1.0.0
     */
    public suspend fun follow() {
        coroutineScope {
            launch { snapshotFlow { state.loads to state.ordered }.collect { load() } }
            launch { player.state.collect(::take) }
            for (request in requests) {
                player.settle()
                done = request
                take(player.state.value)
            }
        }
    }

    private fun arrange() {
        val ordered = state.ordered
        val isKnown = tracks == null || tracks == ordered
        if (isKnown) return
        tracks = ordered
        player.arrange(itemsOf(ordered))
    }

    private fun load() {
        val ordered = state.ordered
        if (!isOutdated && tracks == ordered) return
        tracks = ordered
        loads = state.loads
        if (!state.isPlaying) player.pause()
        shape()
        val index = state.place.coerceAtLeast(0)
        player.load(items = itemsOf(ordered), index = index, position = state.position)
        if (state.isPlaying) player.play()
        ask()
    }

    private fun itemsOf(tracks: List<Track>): List<PlayerItem> =
        tracks.map { track -> PlayerItem(id = track.id.value, source = source(track)) }

    private fun shape() {
        player.adjust(player.settings.value.copy(volume = state.volume, isMuted = state.isMuted))
        val repetition = when (state.repeat) {
            RepeatMode.Off -> Repetition.Off
            RepeatMode.All -> Repetition.All
            RepeatMode.One -> Repetition.One
        }
        if (repetition != this.repetition) player.repeat(repetition)
        this.repetition = repetition
    }

    private fun ask() {
        asked++
        val _ = requests.trySend(asked)
    }

    private fun take(now: PlayerState) {
        if (done != asked || isOutdated) return
        failure = now.failure
        val item = now.item ?: return
        val length = state.track?.duration ?: Duration.ZERO
        val isEnded = now.status == PlayerStatus.Ended
        state.follow(
            current = TrackId(item.id),
            position = length.takeIf { isEnded } ?: now.position,
            buffered = now.buffered,
            isPlaying = now.status == PlayerStatus.Playing || now.status == PlayerStatus.Loading,
        )
    }
}
