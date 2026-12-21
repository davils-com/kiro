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

package com.davils.kiro.ui.core.shape

import androidx.compose.runtime.Immutable
import kotlin.math.log2
import kotlin.math.pow

private const val CIRCLE: Float = 2f
private const val CIRCLE_SAG: Float = 0.29289323f
private const val SMOOTHING_RANGE: Float = 2f

/**
 * One corner of a [ContinuousShape] as it is drawn: a quarter of a superellipse, whose curvature sets in gently
 * instead of at once as that of a circle does.
 *
 * @property extent how far the curve reaches along both edges, in pixels.
 * @property exponent the exponent of the superellipse; 2 is a circle, more is squarer.
 * @since 1.0.0
 */
@Immutable
public class ContinuousCorner(
    public val extent: Float,
    public val exponent: Float,
) {
    override fun equals(other: Any?): Boolean =
        other is ContinuousCorner && extent == other.extent && exponent == other.exponent

    override fun hashCode(): Int = 31 * extent.hashCode() + exponent.hashCode()

    override fun toString(): String = "ContinuousCorner(extent=$extent, exponent=$exponent)"

    /**
     * Creates the corners of a [ContinuousShape].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A corner that is not rounded.
         *
         * @since 1.0.0
         */
        public val Sharp: ContinuousCorner = ContinuousCorner(extent = 0f, exponent = CIRCLE)

        /**
         * Shapes a corner that looks as round as a circle of [radius], but reaches further along the edges the
         * higher [smoothing] is. Where the [limit] leaves no room for that, the corner turns back into the circle.
         *
         * @param radius the radius the corner appears to have, in pixels.
         * @param limit the furthest the curve may reach along an edge, in pixels: half the shorter side.
         * @param smoothing how gently the curvature sets in, from 0 for a circle to 1.
         * @return the corner.
         * @since 1.0.0
         */
        public fun of(radius: Float, limit: Float, smoothing: Float): ContinuousCorner {
            val visible = minOf(a = radius, b = limit)
            if (visible <= 0f) return Sharp
            val target = CIRCLE + SMOOTHING_RANGE * smoothing.coerceIn(minimumValue = 0f, maximumValue = 1f)
            val needed = visible * CIRCLE_SAG / sagOf(exponent = target)
            val extent = minOf(a = needed, b = limit)
            return ContinuousCorner(extent = extent, exponent = exponentOf(sag = CIRCLE_SAG * visible / extent))
        }

        private fun sagOf(exponent: Float): Float = 1f - CIRCLE.pow(-1f / exponent)

        private fun exponentOf(sag: Float): Float = -1f / log2(1f - sag)
    }
}
