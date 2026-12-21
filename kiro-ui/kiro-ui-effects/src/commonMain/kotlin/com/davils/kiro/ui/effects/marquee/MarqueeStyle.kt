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

package com.davils.kiro.ui.effects.marquee

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

/**
 * The look and the speed of a [Marquee].
 *
 * @property gap the space between the content and its next repetition.
 * @property speed the distance the content travels in a second.
 * @property isRestedWhenEngaged whether the marquee rests while the pointer is over it or the focus is inside it.
 * @since 1.0.0
 */
@Immutable
public class MarqueeStyle(
    public val gap: Dp,
    public val speed: Dp,
    public val isRestedWhenEngaged: Boolean,
) {
    /**
     * Returns a copy of this [MarqueeStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        speed: Dp = this.speed,
        isRestedWhenEngaged: Boolean = this.isRestedWhenEngaged,
    ): MarqueeStyle = MarqueeStyle(
        gap = gap,
        speed = speed,
        isRestedWhenEngaged = isRestedWhenEngaged,
    )

    override fun equals(other: Any?): Boolean = other is MarqueeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MarqueeStyle(" +
        "gap=$gap, " +
        "speed=$speed, " +
        "isRestedWhenEngaged=$isRestedWhenEngaged)"

    private fun values(): List<Any?> = listOf(
        gap,
        speed,
        isRestedWhenEngaged,
    )
}
