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

import kotlin.math.roundToInt

/**
 * The size of a video or of its frames in pixels.
 *
 * @property width the width.
 * @property height the height.
 * @throws IllegalArgumentException if a side is not between 1 and 16384 pixels.
 * @since 1.0.0
 */
public class VideoSize(public val width: Int, public val height: Int) {
    init {
        require(width in 1..Limits.SIDE) { "No video is $width pixels wide" }
        require(height in 1..Limits.SIDE) { "No video is $height pixels high" }
    }

    /**
     * Returns the largest size of the same shape that fits into bounds. It is never larger than this size.
     *
     * @param bounds the space there is.
     * @return the size.
     * @since 1.0.0
     */
    public fun within(bounds: VideoSize): VideoSize {
        val scale = minOf(a = bounds.width.toDouble() / width, b = bounds.height.toDouble() / height, c = 1.0)
        return VideoSize(
            width = (width * scale).roundToInt().coerceAtLeast(1),
            height = (height * scale).roundToInt().coerceAtLeast(1),
        )
    }

    /**
     * Returns a copy of this [VideoSize] with the given values replaced and every other value kept.
     *
     * @param width the new value of [width].
     * @param height the new value of [height].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(width: Int = this.width, height: Int = this.height): VideoSize =
        VideoSize(width = width, height = height)

    override fun equals(other: Any?): Boolean = other is VideoSize && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "VideoSize(width=$width, height=$height)"

    private fun values(): List<Any?> = listOf(width, height)
}
