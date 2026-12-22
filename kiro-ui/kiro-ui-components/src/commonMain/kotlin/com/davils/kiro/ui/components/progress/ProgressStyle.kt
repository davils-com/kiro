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

package com.davils.kiro.ui.components.progress

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look of a [Progress].
 *
 * @property gap the space between the label and the bar.
 * @property trackHeight the height of the bar.
 * @property trackShape the shape of the track and of the indicator.
 * @property trackColor the color of the track.
 * @property indicatorColor the color of the indicator.
 * @property labelStyle the text style of the label.
 * @property valueStyle the text style of the percentage.
 * @property valueColor the color of the percentage.
 * @property animation the animation of the indicator from one value to the next.
 * @property slideWidth the part of the track the indicator covers while the progress is unknown, from `0` to `1`.
 * @property slideDuration how long the indicator takes to slide through the track once while the progress is unknown.
 * @property isAnimated whether the indicator slides while the progress is unknown; otherwise it rests in the middle.
 * @since 1.0.0
 */
@Immutable
public class ProgressStyle(
    public val gap: Dp,
    public val trackHeight: Dp,
    public val trackShape: Shape,
    public val trackColor: Color,
    public val indicatorColor: Color,
    public val labelStyle: TextStyle,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val animation: AnimationSpec<Float>,
    public val slideWidth: Float,
    public val slideDuration: Duration,
    public val isAnimated: Boolean,
) {
    /**
     * Returns a copy of this [ProgressStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        trackHeight: Dp = this.trackHeight,
        trackShape: Shape = this.trackShape,
        trackColor: Color = this.trackColor,
        indicatorColor: Color = this.indicatorColor,
        labelStyle: TextStyle = this.labelStyle,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        animation: AnimationSpec<Float> = this.animation,
        slideWidth: Float = this.slideWidth,
        slideDuration: Duration = this.slideDuration,
        isAnimated: Boolean = this.isAnimated,
    ): ProgressStyle = ProgressStyle(
        gap = gap,
        trackHeight = trackHeight,
        trackShape = trackShape,
        trackColor = trackColor,
        indicatorColor = indicatorColor,
        labelStyle = labelStyle,
        valueStyle = valueStyle,
        valueColor = valueColor,
        animation = animation,
        slideWidth = slideWidth,
        slideDuration = slideDuration,
        isAnimated = isAnimated,
    )

    override fun equals(other: Any?): Boolean = other is ProgressStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ProgressStyle(" +
        "gap=$gap, " +
        "trackHeight=$trackHeight, " +
        "trackShape=$trackShape, " +
        "trackColor=$trackColor, " +
        "indicatorColor=$indicatorColor, " +
        "labelStyle=$labelStyle, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "animation=$animation, " +
        "slideWidth=$slideWidth, " +
        "slideDuration=$slideDuration, " +
        "isAnimated=$isAnimated)"

    private fun values(): List<Any?> = listOf(
        gap,
        trackHeight,
        trackShape,
        trackColor,
        indicatorColor,
        labelStyle,
        valueStyle,
        valueColor,
        animation,
        slideWidth,
        slideDuration,
        isAnimated,
    )
}
