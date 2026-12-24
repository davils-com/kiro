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

package com.davils.kiro.ui.media.videoplayer

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.Duration

/**
 * The state of a [VideoPlayer]: the length of the video, the position, how far it is loaded and the choices of the
 * controls. It plays nothing: a [VideoPlayback][com.davils.kiro.ui.media.playback.VideoPlayback] connects it with a
 * player of Kiro. With another one the caller moves it on with [follow], or with [advance] and [buffer], as its
 * playback reports, and hands the actions of the controls to [apply] and to its playback.
 *
 * @param duration the length of the video.
 * @property rates the speeds the menu of speeds offers, as factors of the normal speed.
 * @since 1.0.0
 */
@Stable
public class VideoPlayerState(duration: Duration, public val rates: List<Float> = DEFAULT_RATES) {
    /**
     * The length of the video.
     *
     * @since 1.0.0
     */
    public var duration: Duration by mutableStateOf(duration.coerceAtLeast(Duration.ZERO))
        private set

    /**
     * The position in the video.
     *
     * @since 1.0.0
     */
    public var position: Duration by mutableStateOf(Duration.ZERO)
        private set

    /**
     * How far the video is loaded.
     *
     * @since 1.0.0
     */
    public var buffered: Duration by mutableStateOf(Duration.ZERO)
        private set

    /**
     * Whether the video is playing.
     *
     * @since 1.0.0
     */
    public var isPlaying: Boolean by mutableStateOf(false)
        private set

    /**
     * The volume between `0` and `1`.
     *
     * @since 1.0.0
     */
    public var volume: Float by mutableFloatStateOf(1f)
        private set

    /**
     * Whether the sound is muted.
     *
     * @since 1.0.0
     */
    public var isMuted: Boolean by mutableStateOf(false)
        private set

    /**
     * The speed of the playback as a factor of the normal speed.
     *
     * @since 1.0.0
     */
    public var rate: Float by mutableFloatStateOf(1f)
        private set

    /**
     * Whether the captions are shown.
     *
     * @since 1.0.0
     */
    public var areCaptionsShown: Boolean by mutableStateOf(false)
        private set

    /**
     * Whether the player asked for the full screen.
     *
     * @since 1.0.0
     */
    public var isFullscreen: Boolean by mutableStateOf(false)
        private set

    /**
     * The position as a fraction of the length between `0` and `1`.
     *
     * @since 1.0.0
     */
    public val progress: Float
        get() = fractionOf(time = position, duration = duration)

    /**
     * Changes the state as an action asks.
     *
     * @param action the action to handle.
     * @since 1.0.0
     */
    public fun apply(action: VideoAction) {
        when (action) {
            VideoAction.Play -> play()
            VideoAction.Pause -> isPlaying = false
            VideoAction.Mute -> isMuted = !isMuted
            VideoAction.Captions -> areCaptionsShown = !areCaptionsShown
            VideoAction.Fullscreen -> isFullscreen = !isFullscreen
            is VideoAction.Seek -> position = clamped(action.position)
            is VideoAction.Volume -> changeVolume(action.level)
            is VideoAction.Speed -> rate = action.rate.takeIf { speed -> speed > 0f } ?: rate
        }
    }

    /**
     * Moves the position on while the video is playing and stops the playback at its end.
     *
     * @param by how far the playback moved on.
     * @since 1.0.0
     */
    public fun advance(by: Duration) {
        if (!isPlaying) return
        position = clamped(position + by)
        isPlaying = position < duration
    }

    /**
     * Records how far the video is loaded.
     *
     * @param until the loaded position, kept within the video.
     * @since 1.0.0
     */
    public fun buffer(until: Duration) {
        buffered = clamped(until)
    }

    /**
     * Takes over where a playback engine really is.
     *
     * @param duration the length of the video.
     * @param position the position in it, kept within the video.
     * @param buffered how far it is loaded, kept within the video.
     * @param isPlaying whether the engine is playing or about to.
     * @since 1.0.0
     */
    public fun follow(duration: Duration, position: Duration, buffered: Duration, isPlaying: Boolean) {
        this.duration = duration.coerceAtLeast(Duration.ZERO)
        this.position = clamped(position)
        this.buffered = clamped(buffered)
        this.isPlaying = isPlaying
    }

    /**
     * Starts over with another video: the position and the loaded part go back to the start and the playback pauses.
     *
     * @param duration the length of the other video.
     * @since 1.0.0
     */
    public fun load(duration: Duration) {
        this.duration = duration.coerceAtLeast(Duration.ZERO)
        position = Duration.ZERO
        buffered = Duration.ZERO
        isPlaying = false
    }

    private fun play() {
        if (position >= duration) position = Duration.ZERO
        isPlaying = duration > Duration.ZERO
    }

    private fun changeVolume(level: Float) {
        volume = level.coerceIn(minimumValue = 0f, maximumValue = 1f)
        isMuted = false
    }

    private fun clamped(time: Duration): Duration = time.coerceIn(minimumValue = Duration.ZERO, maximumValue = duration)
}
