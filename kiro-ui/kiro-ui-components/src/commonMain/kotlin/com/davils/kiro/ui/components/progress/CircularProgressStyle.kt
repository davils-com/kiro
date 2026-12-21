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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look of a [CircularProgress].
 *
 * @property size the width and height of the ring, which grow with the text.
 * @property thickness the width of the line of the ring.
 * @property trackColor the color of the ring behind the indicator.
 * @property indicatorColor the color of the part of the ring that shows the progress.
 * @property cap the ends of the indicator.
 * @property startAngle the angle in degrees at which the indicator starts, `-90` at the top.
 * @property valueStyle the text style of the percentage in the ring.
 * @property valueColor the color of the percentage in the ring.
 * @property animation the animation of the indicator from one value to the next.
 * @property spinSweep the fraction of the ring that an unknown progress shows as it turns.
 * @property spinDuration how long one turn of an unknown progress takes.
 * @property isAnimated whether an unknown progress turns; `false` shows the resting arc.
 * @since 1.0.0
 */
@Immutable
public class CircularProgressStyle(
    public val size: Dp,
    public val thickness: Dp,
    public val trackColor: Color,
    public val indicatorColor: Color,
    public val cap: StrokeCap,
    public val startAngle: Float,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val animation: AnimationSpec<Float>,
    public val spinSweep: Float,
    public val spinDuration: Duration,
    public val isAnimated: Boolean,
) {
    /**
     * Returns a copy of this [CircularProgressStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        size: Dp = this.size,
        thickness: Dp = this.thickness,
        trackColor: Color = this.trackColor,
        indicatorColor: Color = this.indicatorColor,
        cap: StrokeCap = this.cap,
        startAngle: Float = this.startAngle,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        animation: AnimationSpec<Float> = this.animation,
        spinSweep: Float = this.spinSweep,
        spinDuration: Duration = this.spinDuration,
        isAnimated: Boolean = this.isAnimated,
    ): CircularProgressStyle = CircularProgressStyle(
        size = size,
        thickness = thickness,
        trackColor = trackColor,
        indicatorColor = indicatorColor,
        cap = cap,
        startAngle = startAngle,
        valueStyle = valueStyle,
        valueColor = valueColor,
        animation = animation,
        spinSweep = spinSweep,
        spinDuration = spinDuration,
        isAnimated = isAnimated,
    )

    override fun equals(other: Any?): Boolean = other is CircularProgressStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CircularProgressStyle(" +
        "size=$size, " +
        "thickness=$thickness, " +
        "trackColor=$trackColor, " +
        "indicatorColor=$indicatorColor, " +
        "cap=$cap, " +
        "startAngle=$startAngle, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "animation=$animation, " +
        "spinSweep=$spinSweep, " +
        "spinDuration=$spinDuration, " +
        "isAnimated=$isAnimated)"

    private fun values(): List<Any?> = listOf(
        size,
        thickness,
        trackColor,
        indicatorColor,
        cap,
        startAngle,
        valueStyle,
        valueColor,
        animation,
        spinSweep,
        spinDuration,
        isAnimated,
    )
}
