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

package com.davils.kiro.ui.effects.tiltpin

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * The look and the motion of a [TiltPin].
 *
 * @property tilt the angle in degrees the content tilts back by.
 * @property backScale the scale of the content while it is tilted back.
 * @property perspective the distance of the eye from the content, in multiples of the density.
 * @property rise the animation of the pin as it rises and sinks.
 * @property lineLength the length of the line of the pin.
 * @property lineWidth the width of the line of the pin.
 * @property lineColor the color of the line and of the dot of the pin.
 * @property dotSize the size of the dot at the foot of the pin.
 * @property labelColor the color behind the label of the pin.
 * @property labelContentColor the color of the text of the label.
 * @property labelTextStyle the text style of the label.
 * @property labelPadding the padding around the text of the label.
 * @property labelShape the shape of the label.
 * @since 1.0.0
 */
@Immutable
public class TiltPinStyle(
    public val tilt: Float,
    public val backScale: Float,
    public val perspective: Float,
    public val rise: AnimationSpec<Float>,
    public val lineLength: Dp,
    public val lineWidth: Dp,
    public val lineColor: Color,
    public val dotSize: Dp,
    public val labelColor: Color,
    public val labelContentColor: Color,
    public val labelTextStyle: TextStyle,
    public val labelPadding: PaddingValues,
    public val labelShape: Shape,
) {
    /**
     * Returns a copy of this [TiltPinStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        tilt: Float = this.tilt,
        backScale: Float = this.backScale,
        perspective: Float = this.perspective,
        rise: AnimationSpec<Float> = this.rise,
        lineLength: Dp = this.lineLength,
        lineWidth: Dp = this.lineWidth,
        lineColor: Color = this.lineColor,
        dotSize: Dp = this.dotSize,
        labelColor: Color = this.labelColor,
        labelContentColor: Color = this.labelContentColor,
        labelTextStyle: TextStyle = this.labelTextStyle,
        labelPadding: PaddingValues = this.labelPadding,
        labelShape: Shape = this.labelShape,
    ): TiltPinStyle = TiltPinStyle(
        tilt = tilt,
        backScale = backScale,
        perspective = perspective,
        rise = rise,
        lineLength = lineLength,
        lineWidth = lineWidth,
        lineColor = lineColor,
        dotSize = dotSize,
        labelColor = labelColor,
        labelContentColor = labelContentColor,
        labelTextStyle = labelTextStyle,
        labelPadding = labelPadding,
        labelShape = labelShape,
    )

    override fun equals(other: Any?): Boolean = other is TiltPinStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TiltPinStyle(" +
        "tilt=$tilt, " +
        "backScale=$backScale, " +
        "perspective=$perspective, " +
        "rise=$rise, " +
        "lineLength=$lineLength, " +
        "lineWidth=$lineWidth, " +
        "lineColor=$lineColor, " +
        "dotSize=$dotSize, " +
        "labelColor=$labelColor, " +
        "labelContentColor=$labelContentColor, " +
        "labelTextStyle=$labelTextStyle, " +
        "labelPadding=$labelPadding, " +
        "labelShape=$labelShape)"

    private fun values(): List<Any?> = listOf(
        tilt,
        backScale,
        perspective,
        rise,
        lineLength,
        lineWidth,
        lineColor,
        dotSize,
        labelColor,
        labelContentColor,
        labelTextStyle,
        labelPadding,
        labelShape,
    )
}
