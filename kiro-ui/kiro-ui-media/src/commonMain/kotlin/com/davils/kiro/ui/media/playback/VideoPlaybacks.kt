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

package com.davils.kiro.ui.media.playback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.audio.output.systemAudioOutput
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState
import com.davils.kiro.ui.media.videoplayer.rememberVideoPlayerState
import kotlin.time.Duration

/**
 * Plays a video for as long as it is composed, and closes the player afterwards.
 *
 * Show it with a [VideoPlayer][com.davils.kiro.ui.media.videoplayer.VideoPlayer] that takes [VideoPlayback.state] and
 * [VideoPlayback.onAction], and a [VideoSurface][com.davils.kiro.ui.media.videosurface.VideoSurface] in it.
 *
 * @param source where the bytes come from, or `null` for no video. Remember it, for another one is opened anew.
 * @param state what the controls show.
 * @param output the way to the ear, by default that of the operating system.
 * @param decoders what reads the pictures, by default what the operating system knows.
 * @param sounds what reads the sound, by default everything Kiro and the operating system know.
 * @return the playback.
 * @since 1.0.0
 */
@Composable
public fun rememberVideoPlayback(
    source: MediaSource?,
    state: VideoPlayerState = rememberVideoPlayerState(duration = Duration.ZERO),
    output: AudioOutput = remember { systemAudioOutput() },
    decoders: VideoDecoders = remember { VideoDecoders() },
    sounds: AudioDecoders = remember { AudioDecoders() },
): VideoPlayback {
    val holder = remember(state, output, decoders, sounds) {
        PlayerHolder(state = state, output = output, decoders = decoders, sounds = sounds)
    }
    val playback = holder.playback
    LaunchedEffect(playback) { playback.follow() }
    LaunchedEffect(playback, source) { playback.load(source) }
    return playback
}
