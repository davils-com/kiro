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

package com.davils.kiro.platform.video.decode

import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.Outcome
import kotlin.time.Duration

/**
 * Reads the pictures of one video, one after the other. It is used by one coroutine at a time and closed by whoever
 * opened it.
 *
 * @since 1.0.0
 */
public interface VideoDecoder : AutoCloseable {
    /**
     * What the file says about the video.
     *
     * @since 1.0.0
     */
    public val info: VideoInfo

    /**
     * Reads the next picture.
     *
     * @return the picture, `null` after the last one, or why it cannot be read.
     * @since 1.0.0
     */
    public suspend fun read(): Outcome<VideoFrame?, VideoFailure>

    /**
     * Goes to a place in the video.
     *
     * @param position the place, from the start of the video. The next picture is the one shown there.
     * @return nothing, or why it cannot go there.
     * @throws IllegalArgumentException if [position] lies before the start.
     * @since 1.0.0
     */
    public suspend fun seek(position: Duration): Outcome<Unit, VideoFailure>

    /**
     * Makes the pictures no larger than they are shown, which saves time and memory. It takes effect with one of the
     * next pictures.
     *
     * @param bounds the space there is. The pictures keep their shape and are never enlarged.
     * @return nothing, or why the pictures cannot be made in this size.
     * @since 1.0.0
     */
    public suspend fun fit(bounds: VideoSize): Outcome<Unit, VideoFailure>
}
