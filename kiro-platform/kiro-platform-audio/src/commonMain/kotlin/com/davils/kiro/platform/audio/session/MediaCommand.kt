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

package com.davils.kiro.platform.audio.session

import kotlin.time.Duration

/**
 * What someone asks for with the media keys, a headset or the controls of the operating system.
 *
 * @since 1.0.0
 */
public sealed interface MediaCommand {
    /**
     * Play.
     *
     * @since 1.0.0
     */
    public data object Play : MediaCommand

    /**
     * Hold.
     *
     * @since 1.0.0
     */
    public data object Pause : MediaCommand

    /**
     * Hold when something is heard, play otherwise.
     *
     * @since 1.0.0
     */
    public data object Toggle : MediaCommand

    /**
     * Hold and go back to the start.
     *
     * @since 1.0.0
     */
    public data object Stop : MediaCommand

    /**
     * Go to the next sound.
     *
     * @since 1.0.0
     */
    public data object Next : MediaCommand

    /**
     * Go to the sound before.
     *
     * @since 1.0.0
     */
    public data object Previous : MediaCommand

    /**
     * Go to a place in the sound.
     *
     * @property position the place, never before the start.
     * @since 1.0.0
     */
    public class Seek(public val position: Duration) : MediaCommand {
        override fun equals(other: Any?): Boolean = other is Seek && position == other.position

        override fun hashCode(): Int = position.hashCode()

        override fun toString(): String = "Seek(position=$position)"
    }
}
