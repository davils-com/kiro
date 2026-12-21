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

package com.davils.kiro.ui.effects.hello

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look, the motion and the text of a [HelloEffect].
 *
 * @property height the height of the drawing, whose width follows from its proportions.
 * @property color the color of the strokes.
 * @property strokeWidth the width of the strokes.
 * @property duration the time the whole drawing takes.
 * @property easing the easing of the pen over the whole drawing.
 * @property label what a screen reader hears for the default greeting.
 * @since 1.0.0
 */
@Immutable
public class HelloEffectStyle(
    public val height: Dp,
    public val color: Color,
    public val strokeWidth: Dp,
    public val duration: Duration,
    public val easing: Easing,
    public val label: String,
) {
    /**
     * Returns a copy of this [HelloEffectStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        color: Color = this.color,
        strokeWidth: Dp = this.strokeWidth,
        duration: Duration = this.duration,
        easing: Easing = this.easing,
        label: String = this.label,
    ): HelloEffectStyle = HelloEffectStyle(
        height = height,
        color = color,
        strokeWidth = strokeWidth,
        duration = duration,
        easing = easing,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is HelloEffectStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HelloEffectStyle(" +
        "height=$height, " +
        "color=$color, " +
        "strokeWidth=$strokeWidth, " +
        "duration=$duration, " +
        "easing=$easing, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        height,
        color,
        strokeWidth,
        duration,
        easing,
        label,
    )
}
