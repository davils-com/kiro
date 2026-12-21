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

package com.davils.kiro.ui.components.status

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look of a [Status].
 *
 * @property size the width and height of the dot, which grow with the text.
 * @property shape the shape of the dot.
 * @property color the color of the dot and of its pulse.
 * @property pulseScale how many times the size of the dot the pulse has grown when it fades out.
 * @property pulseAlpha the opacity of the pulse when it leaves the dot.
 * @property pulseDuration how long one pulse takes.
 * @property pulseEasing the easing of one pulse.
 * @property isAnimated whether a pulsing status moves; `false` shows the dot alone.
 * @since 1.0.0
 */
@Immutable
public class StatusStyle(
    public val size: Dp,
    public val shape: Shape,
    public val color: Color,
    public val pulseScale: Float,
    public val pulseAlpha: Float,
    public val pulseDuration: Duration,
    public val pulseEasing: Easing,
    public val isAnimated: Boolean,
) {
    /**
     * Returns a copy of this [StatusStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        size: Dp = this.size,
        shape: Shape = this.shape,
        color: Color = this.color,
        pulseScale: Float = this.pulseScale,
        pulseAlpha: Float = this.pulseAlpha,
        pulseDuration: Duration = this.pulseDuration,
        pulseEasing: Easing = this.pulseEasing,
        isAnimated: Boolean = this.isAnimated,
    ): StatusStyle = StatusStyle(
        size = size,
        shape = shape,
        color = color,
        pulseScale = pulseScale,
        pulseAlpha = pulseAlpha,
        pulseDuration = pulseDuration,
        pulseEasing = pulseEasing,
        isAnimated = isAnimated,
    )

    override fun equals(other: Any?): Boolean = other is StatusStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StatusStyle(" +
        "size=$size, " +
        "shape=$shape, " +
        "color=$color, " +
        "pulseScale=$pulseScale, " +
        "pulseAlpha=$pulseAlpha, " +
        "pulseDuration=$pulseDuration, " +
        "pulseEasing=$pulseEasing, " +
        "isAnimated=$isAnimated)"

    private fun values(): List<Any?> = listOf(
        size,
        shape,
        color,
        pulseScale,
        pulseAlpha,
        pulseDuration,
        pulseEasing,
        isAnimated,
    )
}
