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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.card.CardStyle

/**
 * The card, the tilt and the motion of a [TiltCard].
 *
 * @property card the style of the card that tilts.
 * @property tilt the largest angle in degrees the card turns by, with the pointer at an edge.
 * @property perspective the distance of the eye from the card, in multiples of the density; the smaller, the deeper the
 * tilt looks.
 * @property settle the animation of the card back to flat when the pointer leaves.
 * @since 1.0.0
 */
@Immutable
public class TiltCardStyle(
    public val card: CardStyle,
    public val tilt: Float,
    public val perspective: Float,
    public val settle: AnimationSpec<Float>,
) {
    /**
     * Returns a copy of this [TiltCardStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        card: CardStyle = this.card,
        tilt: Float = this.tilt,
        perspective: Float = this.perspective,
        settle: AnimationSpec<Float> = this.settle,
    ): TiltCardStyle = TiltCardStyle(
        card = card,
        tilt = tilt,
        perspective = perspective,
        settle = settle,
    )

    override fun equals(other: Any?): Boolean = other is TiltCardStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TiltCardStyle(" +
        "card=$card, " +
        "tilt=$tilt, " +
        "perspective=$perspective, " +
        "settle=$settle)"

    private fun values(): List<Any?> = listOf(
        card,
        tilt,
        perspective,
        settle,
    )
}
