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

import androidx.compose.runtime.RememberObserver
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.play.VideoPlayer
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState

internal class PlayerHolder(
    state: VideoPlayerState,
    output: AudioOutput,
    decoders: VideoDecoders,
    sounds: AudioDecoders,
) : RememberObserver {
    private val player = VideoPlayer(output = output, decoders = decoders, sounds = sounds)
    val playback: VideoPlayback = VideoPlayback(state = state, player = player)

    override fun onRemembered(): Unit = Unit

    override fun onForgotten() {
        player.close()
    }

    override fun onAbandoned() {
        player.close()
    }
}
