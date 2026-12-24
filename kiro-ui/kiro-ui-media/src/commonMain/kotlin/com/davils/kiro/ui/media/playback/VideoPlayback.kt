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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.play.VideoPlayer
import com.davils.kiro.platform.video.play.VideoState
import com.davils.kiro.ui.media.videoplayer.VideoAction
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * Lets a [VideoPlayer] play what a [VideoPlayerState] shows, and the state show what the player really does.
 *
 * Pass [onAction] to the video player of Kiro instead of [VideoPlayerState.apply], and keep [follow] running for as
 * long as it is shown. [rememberVideoPlayback] does both the opening and the following.
 *
 * @property state what the controls show.
 * @property player what is seen and heard.
 * @since 1.0.0
 */
@Stable
public class VideoPlayback(public val state: VideoPlayerState, public val player: VideoPlayer) {
    private val requests = Channel<Int>(Channel.CONFLATED)
    private var asked = 0
    private var done = 0

    /**
     * Why the player stopped, or `null` while nothing is wrong.
     *
     * @since 1.0.0
     */
    public var failure: VideoFailure? by mutableStateOf(null)
        private set

    /**
     * Whether the player waits for the video, such as while it opens it or looks for another place.
     *
     * @since 1.0.0
     */
    public var isWaiting: Boolean by mutableStateOf(false)
        private set

    /**
     * Opens a video in place of the one before. It plays when the player was playing.
     *
     * @param source where the bytes come from, or `null` to leave the player empty.
     * @since 1.0.0
     */
    public fun load(source: MediaSource?) {
        state.load(Duration.ZERO)
        shape()
        player.load(source)
        ask()
    }

    /**
     * Changes the state as an action asks and hands it to the player.
     *
     * @param action the action to handle.
     * @since 1.0.0
     */
    public fun onAction(action: VideoAction) {
        state.apply(action)
        when (action) {
            VideoAction.Play -> player.play()
            VideoAction.Pause -> player.pause()
            is VideoAction.Seek -> player.seek(state.position)
            VideoAction.Mute, is VideoAction.Volume, is VideoAction.Speed -> shape()
            VideoAction.Captions, VideoAction.Fullscreen -> return
        }
        ask()
    }

    /**
     * Keeps the state where the player is, until it is cancelled.
     *
     * @since 1.0.0
     */
    public suspend fun follow() {
        coroutineScope {
            launch { player.state.collect(::take) }
            for (request in requests) {
                player.settle()
                done = request
                take(player.state.value)
            }
        }
    }

    private fun shape() {
        val speed = state.rate.coerceIn(minimumValue = SLOWEST, maximumValue = FASTEST)
        player.adjust(player.settings.value.copy(volume = state.volume, isMuted = state.isMuted, speed = speed))
    }

    private fun ask() {
        asked++
        val _ = requests.trySend(asked)
    }

    private fun take(now: VideoState) {
        if (done != asked) return
        failure = now.failure
        isWaiting = now.status == PlayerStatus.Loading
        val length = now.info?.length ?: now.buffered
        val isEnded = now.status == PlayerStatus.Ended
        val isStarting = isWaiting && state.isPlaying
        state.follow(
            duration = length,
            position = length.takeIf { isEnded } ?: now.position,
            buffered = now.buffered,
            isPlaying = now.status == PlayerStatus.Playing || isStarting,
        )
    }

    private companion object {
        const val SLOWEST: Float = 0.25f
        const val FASTEST: Float = 4f
    }
}
