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

import androidx.compose.runtime.Immutable
import kotlin.time.Duration

/**
 * What the controls of a [VideoPlayer] ask for. The player changes nothing itself: the caller hands the action to its
 * playback and to [VideoPlayerState.apply].
 *
 * @since 1.0.0
 */
@Immutable
public sealed interface VideoAction {
    /**
     * Starts the playback, from the start again when it reached the end.
     *
     * @since 1.0.0
     */
    public data object Play : VideoAction

    /**
     * Pauses the playback.
     *
     * @since 1.0.0
     */
    public data object Pause : VideoAction

    /**
     * Mutes the sound or turns it on again.
     *
     * @since 1.0.0
     */
    public data object Mute : VideoAction

    /**
     * Shows the captions or hides them.
     *
     * @since 1.0.0
     */
    public data object Captions : VideoAction

    /**
     * Asks for the full screen or leaves it; the caller decides where the player is shown.
     *
     * @since 1.0.0
     */
    public data object Fullscreen : VideoAction

    /**
     * Moves the playback to a position in the video.
     *
     * @property position the position, kept within the video by the state.
     * @since 1.0.0
     */
    public class Seek(public val position: Duration) : VideoAction {
        override fun equals(other: Any?): Boolean = other is Seek && position == other.position

        override fun hashCode(): Int = position.hashCode()

        override fun toString(): String = "Seek(position=$position)"
    }

    /**
     * Changes the volume and turns the sound on.
     *
     * @property level the volume between `0` and `1`, kept within them by the state.
     * @since 1.0.0
     */
    public class Volume(public val level: Float) : VideoAction {
        override fun equals(other: Any?): Boolean = other is Volume && level == other.level

        override fun hashCode(): Int = level.hashCode()

        override fun toString(): String = "Volume(level=$level)"
    }

    /**
     * Changes the speed of the playback.
     *
     * @property rate the speed as a factor of the normal speed; the state keeps its speed when it is not above `0`.
     * @since 1.0.0
     */
    public class Speed(public val rate: Float) : VideoAction {
        override fun equals(other: Any?): Boolean = other is Speed && rate == other.rate

        override fun hashCode(): Int = rate.hashCode()

        override fun toString(): String = "Speed(rate=$rate)"
    }
}
