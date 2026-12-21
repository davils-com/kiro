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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.animation.core.Easing
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look and the motion of an [AnimatedCursor].
 *
 * @property pointerSize the size of the pointer.
 * @property pointerColor the color of the pointer.
 * @property outlineColor the color of the outline of the pointer.
 * @property outlineWidth the width of the outline of the pointer.
 * @property labelColor the color of the label beside the pointer.
 * @property labelContentColor the color of the text of the label.
 * @property labelTextStyle the text style of the label.
 * @property labelPadding the padding inside the label.
 * @property labelShape the shape of the label.
 * @property clickColor the color of the ring that shows a click.
 * @property clickWidth the width of that ring.
 * @property clickRadius the radius the ring grows to.
 * @property travel the time the pointer takes from one stop to the next.
 * @property dwell the time the pointer rests at a stop.
 * @property click the time the ring of a click takes to grow, within the rest at its stop.
 * @property easing the easing of the journey from one stop to the next.
 * @since 1.0.0
 */
@Immutable
public class AnimatedCursorStyle(
    public val pointerSize: Dp,
    public val pointerColor: Color,
    public val outlineColor: Color,
    public val outlineWidth: Dp,
    public val labelColor: Color,
    public val labelContentColor: Color,
    public val labelTextStyle: TextStyle,
    public val labelPadding: PaddingValues,
    public val labelShape: Shape,
    public val clickColor: Color,
    public val clickWidth: Dp,
    public val clickRadius: Dp,
    public val travel: Duration,
    public val dwell: Duration,
    public val click: Duration,
    public val easing: Easing,
) {
    /**
     * Returns a copy of this [AnimatedCursorStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        pointerSize: Dp = this.pointerSize,
        pointerColor: Color = this.pointerColor,
        outlineColor: Color = this.outlineColor,
        outlineWidth: Dp = this.outlineWidth,
        labelColor: Color = this.labelColor,
        labelContentColor: Color = this.labelContentColor,
        labelTextStyle: TextStyle = this.labelTextStyle,
        labelPadding: PaddingValues = this.labelPadding,
        labelShape: Shape = this.labelShape,
        clickColor: Color = this.clickColor,
        clickWidth: Dp = this.clickWidth,
        clickRadius: Dp = this.clickRadius,
        travel: Duration = this.travel,
        dwell: Duration = this.dwell,
        click: Duration = this.click,
        easing: Easing = this.easing,
    ): AnimatedCursorStyle = AnimatedCursorStyle(
        pointerSize = pointerSize,
        pointerColor = pointerColor,
        outlineColor = outlineColor,
        outlineWidth = outlineWidth,
        labelColor = labelColor,
        labelContentColor = labelContentColor,
        labelTextStyle = labelTextStyle,
        labelPadding = labelPadding,
        labelShape = labelShape,
        clickColor = clickColor,
        clickWidth = clickWidth,
        clickRadius = clickRadius,
        travel = travel,
        dwell = dwell,
        click = click,
        easing = easing,
    )

    override fun equals(other: Any?): Boolean = other is AnimatedCursorStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnimatedCursorStyle(" +
        "pointerSize=$pointerSize, " +
        "pointerColor=$pointerColor, " +
        "outlineColor=$outlineColor, " +
        "outlineWidth=$outlineWidth, " +
        "labelColor=$labelColor, " +
        "labelContentColor=$labelContentColor, " +
        "labelTextStyle=$labelTextStyle, " +
        "labelPadding=$labelPadding, " +
        "labelShape=$labelShape, " +
        "clickColor=$clickColor, " +
        "clickWidth=$clickWidth, " +
        "clickRadius=$clickRadius, " +
        "travel=$travel, " +
        "dwell=$dwell, " +
        "click=$click, " +
        "easing=$easing)"

    private fun values(): List<Any?> = listOf(
        pointerSize,
        pointerColor,
        outlineColor,
        outlineWidth,
        labelColor,
        labelContentColor,
        labelTextStyle,
        labelPadding,
        labelShape,
        clickColor,
        clickWidth,
        clickRadius,
        travel,
        dwell,
        click,
        easing,
    )
}
