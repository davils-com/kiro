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

package com.davils.kiro.platform.audio.output

import com.davils.kiro.platform.audio.AudioFormat

/**
 * An open way to a device. It is used by one coroutine at a time.
 *
 * What it throws ends the line. A player then opens another.
 *
 * @since 1.0.0
 */
public interface AudioLine : AutoCloseable {
    /**
     * The shape of the sound the line takes.
     *
     * @since 1.0.0
     */
    public val format: AudioFormat

    /**
     * The number of frames that were heard since the line was opened or [flush] was called.
     *
     * @since 1.0.0
     */
    public val played: Long

    /**
     * Whether the system holds the sound back until a person allows it, as a browser does until the page is touched.
     * What the line holds is heard as soon as it is allowed.
     *
     * @since 1.0.0
     */
    public val isHeld: Boolean get() = false

    /**
     * Passes on a piece of sound and suspends while the line holds enough of it, about a fifth of a second.
     *
     * @param samples whole frames in the [format] of the line.
     * @since 1.0.0
     */
    public suspend fun write(samples: FloatArray)

    /**
     * Holds the sound at once and keeps what the line holds.
     *
     * @since 1.0.0
     */
    public fun pause()

    /**
     * Goes on after [pause].
     *
     * @since 1.0.0
     */
    public fun resume()

    /**
     * Throws away what the line holds and counts [played] from `0`.
     *
     * @since 1.0.0
     */
    public fun flush()
}
