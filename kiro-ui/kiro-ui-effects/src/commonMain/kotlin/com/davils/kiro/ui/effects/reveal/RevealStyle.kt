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

package com.davils.kiro.ui.effects.reveal

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The way a [Reveal] opens onto its new content.
 *
 * @property duration how long the circle takes to reach the farthest corner.
 * @property easing the easing of the growing circle.
 * @property edge how wide the soft edge of the circle is; none for a sharp one.
 * @since 1.0.0
 */
@Immutable
public class RevealStyle(
    public val duration: Duration,
    public val easing: Easing,
    public val edge: Dp,
) {
    /**
     * Returns a copy of this [RevealStyle] with the given values replaced and every other value kept.
     *
     * @param duration the new value of [duration].
     * @param easing the new value of [easing].
     * @param edge the new value of [edge].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        duration: Duration = this.duration,
        easing: Easing = this.easing,
        edge: Dp = this.edge,
    ): RevealStyle = RevealStyle(
        duration = duration,
        easing = easing,
        edge = edge,
    )

    override fun equals(other: Any?): Boolean = other is RevealStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "RevealStyle(" +
        "duration=$duration, " +
        "easing=$easing, " +
        "edge=$edge)"

    private fun values(): List<Any?> = listOf(
        duration,
        easing,
        edge,
    )
}
