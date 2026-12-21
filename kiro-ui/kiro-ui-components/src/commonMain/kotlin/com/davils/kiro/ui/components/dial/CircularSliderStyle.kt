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

package com.davils.kiro.ui.components.dial

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look, the keys and the value text of a [CircularSlider].
 *
 * @property size the diameter of the dial, which grows with the text.
 * @property trackThickness the thickness of the track.
 * @property trackColor the color of the track.
 * @property rangeColor the color of the arc from the start of the track to the value.
 * @property cap the cap at the ends of the track and of the arc.
 * @property thumbSize the diameter of the thumb.
 * @property thumbColor the color of the thumb.
 * @property thumbBorder the border of the thumb.
 * @property ring the ring around the thumb while the pointer is over the dial, while it is dragged and while the
 * keyboard is on it.
 * @property startAngle where the track starts, in degrees clockwise from three o'clock.
 * @property sweepAngle how far the track reaches clockwise from its start, in degrees up to `360`.
 * @property valueStyle the text style of the value in the centre.
 * @property valueColor the color of the value in the centre.
 * @property valueText writes a value as the text in the centre and as the spoken value.
 * @property largeSteps how many steps Page Up, Page Down and an arrow key with Shift change the value by.
 * @property disabledAlpha the opacity of a dial that cannot be changed.
 * @property colorAnimation the animation of the ring around the thumb.
 * @since 1.0.0
 */
@Immutable
public class CircularSliderStyle(
    public val size: Dp,
    public val trackThickness: Dp,
    public val trackColor: Color,
    public val rangeColor: Color,
    public val cap: StrokeCap,
    public val thumbSize: Dp,
    public val thumbColor: Color,
    public val thumbBorder: Border,
    public val ring: Border,
    public val startAngle: Float,
    public val sweepAngle: Float,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val valueText: (value: Float) -> String,
    public val largeSteps: Int,
    public val disabledAlpha: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [CircularSliderStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        size: Dp = this.size,
        trackThickness: Dp = this.trackThickness,
        trackColor: Color = this.trackColor,
        rangeColor: Color = this.rangeColor,
        cap: StrokeCap = this.cap,
        thumbSize: Dp = this.thumbSize,
        thumbColor: Color = this.thumbColor,
        thumbBorder: Border = this.thumbBorder,
        ring: Border = this.ring,
        startAngle: Float = this.startAngle,
        sweepAngle: Float = this.sweepAngle,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        valueText: (value: Float) -> String = this.valueText,
        largeSteps: Int = this.largeSteps,
        disabledAlpha: Float = this.disabledAlpha,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): CircularSliderStyle = CircularSliderStyle(
        size = size,
        trackThickness = trackThickness,
        trackColor = trackColor,
        rangeColor = rangeColor,
        cap = cap,
        thumbSize = thumbSize,
        thumbColor = thumbColor,
        thumbBorder = thumbBorder,
        ring = ring,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        valueStyle = valueStyle,
        valueColor = valueColor,
        valueText = valueText,
        largeSteps = largeSteps,
        disabledAlpha = disabledAlpha,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is CircularSliderStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CircularSliderStyle(" +
        "size=$size, " +
        "trackThickness=$trackThickness, " +
        "trackColor=$trackColor, " +
        "rangeColor=$rangeColor, " +
        "cap=$cap, " +
        "thumbSize=$thumbSize, " +
        "thumbColor=$thumbColor, " +
        "thumbBorder=$thumbBorder, " +
        "ring=$ring, " +
        "startAngle=$startAngle, " +
        "sweepAngle=$sweepAngle, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "valueText=$valueText, " +
        "largeSteps=$largeSteps, " +
        "disabledAlpha=$disabledAlpha, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        size,
        trackThickness,
        trackColor,
        rangeColor,
        cap,
        thumbSize,
        thumbColor,
        thumbBorder,
        ring,
        startAngle,
        sweepAngle,
        valueStyle,
        valueColor,
        valueText,
        largeSteps,
        disabledAlpha,
        colorAnimation,
    )
}
