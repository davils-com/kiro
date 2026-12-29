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

package com.davils.kiro.ui.motion.art.swarm

import androidx.compose.runtime.Immutable

/**
 * A place in the space of a [SwarmFigure] that one particle of a [SwarmArt] takes. The space reaches from `-1` to `1`
 * in every direction, with its middle at `0`.
 *
 * @property x how far the point lies to the right.
 * @property y how far the point lies down.
 * @property z how far the point lies towards the viewer.
 * @property tone where the color of the point lies in the colors of its figure, from `0` for the first to `1` for the
 * last.
 * @since 1.0.0
 */
@Immutable
public class SwarmPoint(
    public val x: Float,
    public val y: Float,
    public val z: Float = 0f,
    public val tone: Float = 0.5f,
) {
    /**
     * Returns a copy of this [SwarmPoint] with the given values replaced and every other value kept.
     *
     * @param x the new value of [x].
     * @param y the new value of [y].
     * @param z the new value of [z].
     * @param tone the new value of [tone].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(x: Float = this.x, y: Float = this.y, z: Float = this.z, tone: Float = this.tone): SwarmPoint =
        SwarmPoint(x = x, y = y, z = z, tone = tone)

    override fun equals(other: Any?): Boolean = other is SwarmPoint && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SwarmPoint(" +
        "x=$x, " +
        "y=$y, " +
        "z=$z, " +
        "tone=$tone)"

    private fun values(): List<Any?> = listOf(
        x,
        y,
        z,
        tone,
    )
}
