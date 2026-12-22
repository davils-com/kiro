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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The corners of a theme: the radii, from tiny to extra large, and how smoothly a corner runs into its edges.
 *
 * @property xs2 the radius of a mark a few pixels thick, such as the bar of a chart.
 * @property xs the radius of a very small control, such as a checkbox.
 * @property sm the small radius.
 * @property md the medium radius.
 * @property lg the large radius, the base of the scale.
 * @property xl the extra large radius.
 * @property xl2 the radius twice extra large.
 * @property xl3 the radius three times extra large.
 * @property xl4 the radius four times extra large.
 * @property smoothing how smoothly a corner runs into its edges, from 0, the arc of a circle, to 1, the softest corner.
 * @since 1.0.0
 */
@Immutable
public class Radii(
    public val xs2: Dp,
    public val xs: Dp,
    public val sm: Dp,
    public val md: Dp,
    public val lg: Dp,
    public val xl: Dp,
    public val xl2: Dp,
    public val xl3: Dp,
    public val xl4: Dp,
    public val smoothing: Float = ContinuousShape.DEFAULT_SMOOTHING,
) {
    init {
        require(smoothing in 0f..1f) { "The smoothing of a corner must lie between 0 and 1" }
    }

    /**
     * Returns a copy of this [Radii] with the given values replaced and every other value kept.
     *
     * @param xs2 the new value of [xs2].
     * @param xs the new value of [xs].
     * @param sm the new value of [sm].
     * @param md the new value of [md].
     * @param lg the new value of [lg].
     * @param xl the new value of [xl].
     * @param xl2 the new value of [xl2].
     * @param xl3 the new value of [xl3].
     * @param xl4 the new value of [xl4].
     * @param smoothing the new value of [smoothing].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        xs2: Dp = this.xs2,
        xs: Dp = this.xs,
        sm: Dp = this.sm,
        md: Dp = this.md,
        lg: Dp = this.lg,
        xl: Dp = this.xl,
        xl2: Dp = this.xl2,
        xl3: Dp = this.xl3,
        xl4: Dp = this.xl4,
        smoothing: Float = this.smoothing,
    ): Radii = Radii(
        xs2 = xs2,
        xs = xs,
        sm = sm,
        md = md,
        lg = lg,
        xl = xl,
        xl2 = xl2,
        xl3 = xl3,
        xl4 = xl4,
        smoothing = smoothing,
    )

    override fun equals(other: Any?): Boolean = other is Radii && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Radii(" +
        "xs2=$xs2, " +
        "xs=$xs, " +
        "sm=$sm, " +
        "md=$md, " +
        "lg=$lg, " +
        "xl=$xl, " +
        "xl2=$xl2, " +
        "xl3=$xl3, " +
        "xl4=$xl4, " +
        "smoothing=$smoothing)"

    private fun values(): List<Any?> = listOf(
        xs2,
        xs,
        sm,
        md,
        lg,
        xl,
        xl2,
        xl3,
        xl4,
        smoothing,
    )

    /**
     * Returns the shape of a surface with the given radius at every corner, smoothed as this theme asks.
     *
     * @param radius the radius of the corners.
     * @return the shape.
     * @since 1.0.0
     */
    public fun shape(radius: Dp): ContinuousShape = ContinuousShape(radius = radius, smoothing = smoothing)

    /**
     * Returns the shape of a surface with a radius of its own at every corner, smoothed as this theme asks.
     *
     * @param topStart the radius of the corner at the top and at the start.
     * @param topEnd the radius of the corner at the top and at the end.
     * @param bottomEnd the radius of the corner at the bottom and at the end.
     * @param bottomStart the radius of the corner at the bottom and at the start.
     * @return the shape.
     * @since 1.0.0
     */
    public fun shape(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): ContinuousShape = ContinuousShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        smoothing = smoothing,
    )

    /**
     * The radii that ship with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The base radius of Kiro, the radius [lg] of the default radii.
         *
         * @since 1.0.0
         */
        public val DefaultBase: Dp = 10.dp

        /**
         * Returns radii that grow from a base radius by the factors of a radius scale.
         *
         * @param base the radius [lg]; every other radius is a multiple of it.
         * @param factors the factors of the other radii.
         * @param smoothing how smoothly a corner runs into its edges.
         * @return the radii.
         * @since 1.0.0
         */
        public fun from(
            base: Dp = DefaultBase,
            factors: RadiusFactors = RadiusFactors(),
            smoothing: Float = ContinuousShape.DEFAULT_SMOOTHING,
        ): Radii = Radii(
            xs2 = base * factors.xs2,
            xs = base * factors.xs,
            sm = base * factors.sm,
            md = base * factors.md,
            lg = base,
            xl = base * factors.xl,
            xl2 = base * factors.xl2,
            xl3 = base * factors.xl3,
            xl4 = base * factors.xl4,
            smoothing = smoothing,
        )
    }
}
