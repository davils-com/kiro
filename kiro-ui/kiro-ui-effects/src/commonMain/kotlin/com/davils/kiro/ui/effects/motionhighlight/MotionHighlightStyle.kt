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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * The look and the motion of a [MotionHighlight].
 *
 * @property color the color of the highlight.
 * @property radius the corner radius of the highlight.
 * @property ringColor the color of the ring around the highlight while the keyboard is on its item.
 * @property ringWidth the width of that ring.
 * @property movement the animation of the highlight from one item to the next.
 * @since 1.0.0
 */
@Immutable
public class MotionHighlightStyle(
    public val color: Color,
    public val radius: Dp,
    public val ringColor: Color,
    public val ringWidth: Dp,
    public val movement: AnimationSpec<Rect>,
) {
    /**
     * Returns a copy of this [MotionHighlightStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        color: Color = this.color,
        radius: Dp = this.radius,
        ringColor: Color = this.ringColor,
        ringWidth: Dp = this.ringWidth,
        movement: AnimationSpec<Rect> = this.movement,
    ): MotionHighlightStyle = MotionHighlightStyle(
        color = color,
        radius = radius,
        ringColor = ringColor,
        ringWidth = ringWidth,
        movement = movement,
    )

    override fun equals(other: Any?): Boolean = other is MotionHighlightStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MotionHighlightStyle(" +
        "color=$color, " +
        "radius=$radius, " +
        "ringColor=$ringColor, " +
        "ringWidth=$ringWidth, " +
        "movement=$movement)"

    private fun values(): List<Any?> = listOf(
        color,
        radius,
        ringColor,
        ringWidth,
        movement,
    )
}
