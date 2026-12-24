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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kore.core.outcome.Outcome

/**
 * An open sound that gives its samples piece by piece. It is used by one coroutine at a time.
 *
 * @since 1.0.0
 */
public interface AudioDecoder : AutoCloseable {
    /**
     * What the file says about its sound.
     *
     * @since 1.0.0
     */
    public val info: AudioInfo

    /**
     * Decodes the next piece of the sound.
     *
     * @return the piece, `null` at the end, or why the rest cannot be read.
     * @since 1.0.0
     */
    public suspend fun read(): Outcome<AudioBlock?, AudioFailure>

    /**
     * Goes on from another frame. The next [read] starts exactly there, or at the end when the sound is shorter.
     *
     * @param frame the frame, counted from `0`.
     * @return nothing, or why the sound cannot be read from there.
     * @throws IllegalArgumentException if [frame] is negative.
     * @since 1.0.0
     */
    public suspend fun seek(frame: Long): Outcome<Unit, AudioFailure>
}
