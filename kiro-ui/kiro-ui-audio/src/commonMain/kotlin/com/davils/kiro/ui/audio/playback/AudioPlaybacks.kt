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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.audio.output.systemAudioOutput
import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.ui.audio.AudioPlayerState
import com.davils.kiro.ui.audio.Track

/**
 * Plays what a state shows for as long as it is composed, and closes the player afterwards.
 *
 * @param state what the players show.
 * @param output the way to the ear, by default that of the operating system.
 * @param decoders what reads the sounds, by default everything Kiro and the operating system know.
 * @param source opens the sound of a track.
 * @return the playback; pass its [AudioPlayback.onAction] to the players.
 * @since 1.0.0
 */
@Composable
public fun rememberAudioPlayback(
    state: AudioPlayerState,
    output: AudioOutput = remember { systemAudioOutput() },
    decoders: AudioDecoders = remember { AudioDecoders() },
    source: (Track) -> MediaSource,
): AudioPlayback {
    val currentSource by rememberUpdatedState(source)
    val playback = remember(state, output, decoders) {
        val player = AudioPlayer(output = output, decoders = decoders)
        AudioPlayback(state = state, player = player) { track -> currentSource(track) }
    }
    DisposableEffect(playback) {
        onDispose { playback.player.close() }
    }
    LaunchedEffect(playback) { playback.follow() }
    return playback
}
