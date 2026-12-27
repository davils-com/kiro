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

package com.davils.kiro.platform.video

import kotlin.time.Duration

/**
 * What a file says about its video.
 *
 * @property container the kind of file.
 * @property codec how the pictures are written.
 * @property size the size at which the video is shown, upright and with square pixels.
 * @property frameRate the frames of a second, or `null` when nothing tells it, such as for Matroska on Windows.
 * @property length how long the video lasts, or `null` when nothing tells it, such as for a film in fragments that does
 * not name its length.
 * @since 1.0.0
 */
public class VideoInfo(
    public val container: VideoContainer,
    public val codec: VideoCodec,
    public val size: VideoSize,
    public val frameRate: Double? = null,
    public val length: Duration? = null,
) {
    /**
     * Returns a copy of this [VideoInfo] with the given values replaced and every other value kept.
     *
     * @param container the new value of [container].
     * @param codec the new value of [codec].
     * @param size the new value of [size].
     * @param frameRate the new value of [frameRate].
     * @param length the new value of [length].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: VideoContainer = this.container,
        codec: VideoCodec = this.codec,
        size: VideoSize = this.size,
        frameRate: Double? = this.frameRate,
        length: Duration? = this.length,
    ): VideoInfo = VideoInfo(
        container = container,
        codec = codec,
        size = size,
        frameRate = frameRate,
        length = length,
    )

    override fun equals(other: Any?): Boolean = other is VideoInfo && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "VideoInfo(" +
        "container=$container, " +
        "codec=$codec, " +
        "size=$size, " +
        "frameRate=${frameRate ?: UNKNOWN}, " +
        "length=${length ?: UNKNOWN})"

    private fun values(): List<Any?> = listOf(container, codec, size, frameRate, length)

    private companion object {
        const val UNKNOWN: String = "unknown"
    }
}
