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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.MediaControls
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.session.systemMediaControls
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.RepeatMode
import com.davils.kiro.ui.audio.Track
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlin.time.Duration

private const val WAITING: Int = 16

/**
 * Shows a playback at the media controls of the operating system for as long as it is composed, and lets the media keys
 * steer it.
 *
 * Where there are no such controls nothing happens.
 *
 * @param playback what is heard.
 * @param app the application, as the operating system names it.
 * @param controls where to show it, by default at the media controls of the operating system.
 * @param cover returns the picture of a track as a file, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun AudioSessionEffect(
    playback: AudioPlayback,
    app: SessionApp,
    controls: MediaControls = remember { systemMediaControls() },
    cover: (Track) -> AudioCover? = { null },
) {
    val currentCover by rememberUpdatedState(cover)
    LaunchedEffect(playback, app, controls) {
        val commands = Channel<MediaCommand>(WAITING)
        val steering = launch {
            for (command in commands) playback.follow(command)
        }
        val states = snapshotFlow { playback.sessionState { track -> currentCover(track) } }
        val _ = controls.present(app = app, states = states) { command ->
            val _ = commands.trySend(command)
        }
        steering.cancel()
    }
}

/**
 * Does what the media controls ask for.
 *
 * @param command what they ask for.
 * @since 1.0.0
 */
public fun AudioPlayback.follow(command: MediaCommand) {
    actionsOf(command).forEach(::onAction)
}

private fun AudioPlayback.actionsOf(command: MediaCommand): List<AudioAction> = when (command) {
    MediaCommand.Play -> listOf(AudioAction.Play)
    MediaCommand.Pause -> listOf(AudioAction.Pause)
    MediaCommand.Toggle -> listOf(AudioAction.Pause.takeIf { state.isPlaying } ?: AudioAction.Play)
    MediaCommand.Stop -> listOf(AudioAction.Pause, AudioAction.Seek(Duration.ZERO))
    MediaCommand.Next -> listOf(AudioAction.Next)
    MediaCommand.Previous -> listOf(AudioAction.Previous)
    is MediaCommand.Seek -> listOf(AudioAction.Seek(command.position))
}

private fun AudioPlayback.sessionState(cover: (Track) -> AudioCover?): SessionState {
    val track = state.track
    val last = state.ordered.lastIndex
    val index = state.ordered.indexOf(track)
    val isEndless = state.repeat == RepeatMode.All
    return SessionState(
        now = track?.let { found -> nowPlayingOf(track = found, cover = cover(found)) },
        isPlaying = state.isPlaying,
        position = state.position,
        speed = player.settings.value.speed,
        hasNext = isEndless || index < last,
        hasPrevious = track != null,
    )
}

private fun nowPlayingOf(track: Track, cover: AudioCover?): NowPlaying = NowPlaying(
    title = track.title,
    artist = track.artist.ifEmpty { null },
    album = track.album,
    length = track.duration.takeIf(Duration::isPositive),
    cover = cover,
)
