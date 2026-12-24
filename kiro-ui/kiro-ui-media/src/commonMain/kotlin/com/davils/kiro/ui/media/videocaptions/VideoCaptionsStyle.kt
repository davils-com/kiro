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

package com.davils.kiro.ui.media.videocaptions

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

/**
 * The look of the [VideoCaptions].
 *
 * @property text the text style of a caption. Its size is the smallest one, on a small video.
 * @property color the color of the text.
 * @property largestTextSize the size of the text on a large video.
 * @property heightShare how high the text is as a share of the height of the video, between the two sizes.
 * @property container the color behind the text.
 * @property shape the shape behind the text.
 * @property paddingHorizontal the space on the left and on the right of the text.
 * @property paddingVertical the space above and below the text.
 * @property gap the space between two captions that are shown at once.
 * @since 1.0.0
 */
@Immutable
public class VideoCaptionsStyle(
    public val text: TextStyle,
    public val color: Color,
    public val largestTextSize: TextUnit,
    public val heightShare: Float,
    public val container: Color,
    public val shape: Shape,
    public val paddingHorizontal: Dp,
    public val paddingVertical: Dp,
    public val gap: Dp,
) {
    /**
     * Returns a copy of this [VideoCaptionsStyle] with the given values replaced and every other value kept.
     *
     * @param text the new value of [text].
     * @param color the new value of [color].
     * @param largestTextSize the new value of [largestTextSize].
     * @param heightShare the new value of [heightShare].
     * @param container the new value of [container].
     * @param shape the new value of [shape].
     * @param paddingHorizontal the new value of [paddingHorizontal].
     * @param paddingVertical the new value of [paddingVertical].
     * @param gap the new value of [gap].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        text: TextStyle = this.text,
        color: Color = this.color,
        largestTextSize: TextUnit = this.largestTextSize,
        heightShare: Float = this.heightShare,
        container: Color = this.container,
        shape: Shape = this.shape,
        paddingHorizontal: Dp = this.paddingHorizontal,
        paddingVertical: Dp = this.paddingVertical,
        gap: Dp = this.gap,
    ): VideoCaptionsStyle = VideoCaptionsStyle(
        text = text,
        color = color,
        largestTextSize = largestTextSize,
        heightShare = heightShare,
        container = container,
        shape = shape,
        paddingHorizontal = paddingHorizontal,
        paddingVertical = paddingVertical,
        gap = gap,
    )

    override fun equals(other: Any?): Boolean = other is VideoCaptionsStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "VideoCaptionsStyle(" +
        "text=$text, " +
        "color=$color, " +
        "largestTextSize=$largestTextSize, " +
        "heightShare=$heightShare, " +
        "container=$container, " +
        "shape=$shape, " +
        "paddingHorizontal=$paddingHorizontal, " +
        "paddingVertical=$paddingVertical, " +
        "gap=$gap)"

    private fun values(): List<Any?> = listOf(
        text,
        color,
        largestTextSize,
        heightShare,
        container,
        shape,
        paddingHorizontal,
        paddingVertical,
        gap,
    )
}
