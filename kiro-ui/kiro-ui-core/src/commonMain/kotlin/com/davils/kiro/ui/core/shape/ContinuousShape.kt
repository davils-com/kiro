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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

private const val QUARTER: Double = PI / 2
private const val MIN_SEGMENTS: Int = 8
private const val MAX_SEGMENTS: Int = 48
private const val PIXELS_PER_SEGMENT: Float = 3f
private const val TOP_END: Int = 0
private const val BOTTOM_END: Int = 1
private const val BOTTOM_START: Int = 2
private const val TOP_START: Int = 3

/**
 * A rectangle whose corners are continuous: their curvature sets in gently along the edges, as on a superellipse,
 * instead of at once as on a rounded rectangle.
 *
 * @property topStart the radius of the corner at the top and the start.
 * @property topEnd the radius of the corner at the top and the end.
 * @property bottomEnd the radius of the corner at the bottom and the end.
 * @property bottomStart the radius of the corner at the bottom and the start.
 * @property smoothing how gently the curvature sets in, from 0 for a rounded rectangle to 1.
 * @since 1.0.0
 */
@Immutable
public class ContinuousShape(
    public val topStart: Dp,
    public val topEnd: Dp,
    public val bottomEnd: Dp,
    public val bottomStart: Dp,
    public val smoothing: Float = DEFAULT_SMOOTHING,
) : Shape {
    /**
     * Creates a shape with the same radius at every corner.
     *
     * @param radius the radius of every corner.
     * @param smoothing how gently the curvature sets in, from 0 for a rounded rectangle to 1.
     * @since 1.0.0
     */
    public constructor(radius: Dp, smoothing: Float = DEFAULT_SMOOTHING) : this(
        topStart = radius,
        topEnd = radius,
        bottomEnd = radius,
        bottomStart = radius,
        smoothing = smoothing,
    )

    /**
     * Returns a copy of this [ContinuousShape] with the given values replaced and every other value kept.
     *
     * @param topStart the new value of [topStart].
     * @param topEnd the new value of [topEnd].
     * @param bottomEnd the new value of [bottomEnd].
     * @param bottomStart the new value of [bottomStart].
     * @param smoothing the new value of [smoothing].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        topStart: Dp = this.topStart,
        topEnd: Dp = this.topEnd,
        bottomEnd: Dp = this.bottomEnd,
        bottomStart: Dp = this.bottomStart,
        smoothing: Float = this.smoothing,
    ): ContinuousShape = ContinuousShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        smoothing = smoothing,
    )

    /**
     * Shapes the four corners for a size, clockwise from the top right one: top right, bottom right, bottom left
     * and top left, whatever the direction of the layout.
     *
     * @param size the size of the shape, in pixels.
     * @param layoutDirection the direction of the layout, which decides on which side the start lies.
     * @param density the density that turns the radii into pixels.
     * @return the four corners.
     * @since 1.0.0
     */
    public fun corners(size: Size, layoutDirection: LayoutDirection, density: Density): List<ContinuousCorner> {
        val limit = size.minDimension / 2
        val isMirrored = layoutDirection == LayoutDirection.Rtl
        val radii = with(density) {
            listOf(topEnd.toPx(), bottomEnd.toPx(), bottomStart.toPx(), topStart.toPx())
        }
        val physical = radii.takeUnless { isMirrored } ?: listOf(
            radii[TOP_START],
            radii[BOTTOM_START],
            radii[BOTTOM_END],
            radii[TOP_END],
        )
        return physical.map { radius -> ContinuousCorner.of(radius = radius, limit = limit, smoothing = smoothing) }
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val corners = corners(size = size, layoutDirection = layoutDirection, density = density)
        val path = Path()
        path.moveTo(x = corners[TOP_START].extent, y = 0f)
        path.lineTo(x = size.width - corners[TOP_END].extent, y = 0f)
        path.corner(quadrant = TOP_END, corner = corners[TOP_END], size = size)
        path.lineTo(x = size.width, y = size.height - corners[BOTTOM_END].extent)
        path.corner(quadrant = BOTTOM_END, corner = corners[BOTTOM_END], size = size)
        path.lineTo(x = corners[BOTTOM_START].extent, y = size.height)
        path.corner(quadrant = BOTTOM_START, corner = corners[BOTTOM_START], size = size)
        path.lineTo(x = 0f, y = corners[TOP_START].extent)
        path.corner(quadrant = TOP_START, corner = corners[TOP_START], size = size)
        path.close()
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean = other is ContinuousShape && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ContinuousShape(" +
        "topStart=$topStart, " +
        "topEnd=$topEnd, " +
        "bottomEnd=$bottomEnd, " +
        "bottomStart=$bottomStart, " +
        "smoothing=$smoothing)"

    private fun values(): List<Any?> = listOf(
        topStart,
        topEnd,
        bottomEnd,
        bottomStart,
        smoothing,
    )

    /**
     * The defaults of a [ContinuousShape].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The smoothing of a shape that names none.
         *
         * @since 1.0.0
         */
        public const val DEFAULT_SMOOTHING: Float = 0.6f
    }
}

private fun Path.corner(quadrant: Int, corner: ContinuousCorner, size: Size) {
    val extent = corner.extent
    if (extent <= 0f) return
    val isEnd = quadrant == TOP_END || quadrant == BOTTOM_END
    val isBottom = quadrant == BOTTOM_END || quadrant == BOTTOM_START
    val centerX = (size.width - extent).takeIf { isEnd } ?: extent
    val centerY = (size.height - extent).takeIf { isBottom } ?: extent
    val power = 2.0 / corner.exponent
    val needed = ceil(extent / PIXELS_PER_SEGMENT).toInt()
    val segments = needed.coerceIn(minimumValue = MIN_SEGMENTS, maximumValue = MAX_SEGMENTS)
    for (step in 1..segments) {
        val angle = (quadrant - 1) * QUARTER + QUARTER * step / segments
        val x = centerX + extent * curved(value = cos(angle), power = power)
        val y = centerY + extent * curved(value = sin(angle), power = power)
        lineTo(x = x, y = y)
    }
}

private fun curved(value: Double, power: Double): Float = (sign(value) * abs(value).pow(power)).toFloat()
