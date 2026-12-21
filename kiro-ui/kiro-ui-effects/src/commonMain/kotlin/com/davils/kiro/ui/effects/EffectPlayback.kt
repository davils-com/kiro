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

package com.davils.kiro.ui.effects

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Whether an effect that moves by itself plays. An application pauses it from a button of its own, so that a person can
 * stop what moves beside the content they read.
 *
 * An effect rests by itself as well: while the pointer is over it or the focus is inside it, while it is outside the
 * window, while the window is not focused and while the theme asks for reduced motion.
 *
 * @param isPlaying whether the effect starts playing.
 * @since 1.0.0
 */
@Stable
public class EffectPlayback(isPlaying: Boolean = true) {
    /**
     * Whether the effect plays.
     *
     * @since 1.0.0
     */
    public var isPlaying: Boolean by mutableStateOf(isPlaying)
        private set

    /**
     * Lets the effect move.
     *
     * @since 1.0.0
     */
    public fun play() {
        isPlaying = true
    }

    /**
     * Stops the effect where it is.
     *
     * @since 1.0.0
     */
    public fun pause() {
        isPlaying = false
    }

    /**
     * Pauses a playing effect and plays a paused one.
     *
     * @since 1.0.0
     */
    public fun toggle() {
        isPlaying = !isPlaying
    }
}
