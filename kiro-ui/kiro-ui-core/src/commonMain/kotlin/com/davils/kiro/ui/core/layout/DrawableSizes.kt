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

package com.davils.kiro.ui.core.layout

import androidx.compose.ui.unit.Constraints
import com.davils.kore.core.annotation.DavilsInternal

private const val LONGEST: Long = 0xFF_FFFFL

/**
 * Whether an element of this size can be measured and drawn.
 *
 * Compose holds the width and the height of a measurement in one number: one side takes at most 262,142 pixels while
 * the other takes at most 8,190, or 65,534 while the other takes at most 32,766. What follows from a content that
 * others wrote, such as a drawing or a formula, asks here first and shows something else when it is too large.
 *
 * @param width the width in pixels.
 * @param height the height in pixels.
 * @return whether both fit together; a negative side never does.
 * @since 1.0.0
 */
@DavilsInternal
public fun isDrawable(width: Int, height: Int): Boolean {
    if (minOf(a = width, b = height) < 0) return false
    val fitting = Constraints.fitPrioritizingWidth(
        minWidth = width,
        maxWidth = width,
        minHeight = height,
        maxHeight = height,
    )
    return fitting.minWidth == width && fitting.minHeight == height
}

/**
 * Constraints as close to the given ones as Compose can represent.
 *
 * It takes the place of `Constraints` where a side follows from the content, which can be any length. A width that is
 * too large becomes the largest one, then the height becomes the largest one beside that width. A negative side counts
 * as nothing, and a largest side below its smallest one as the smallest one.
 *
 * @param minWidth the smallest width in pixels.
 * @param maxWidth the largest width in pixels, or [Constraints.Infinity].
 * @param minHeight the smallest height in pixels.
 * @param maxHeight the largest height in pixels, or [Constraints.Infinity].
 * @return the constraints.
 * @since 1.0.0
 */
@DavilsInternal
public fun fittingConstraints(
    minWidth: Int = 0,
    maxWidth: Int = Constraints.Infinity,
    minHeight: Int = 0,
    maxHeight: Int = Constraints.Infinity,
): Constraints {
    val narrow = minWidth.coerceAtLeast(minimumValue = 0)
    val low = minHeight.coerceAtLeast(minimumValue = 0)
    return Constraints.fitPrioritizingWidth(
        minWidth = narrow,
        maxWidth = maxWidth.coerceAtLeast(minimumValue = narrow),
        minHeight = low,
        maxHeight = maxHeight.coerceAtLeast(minimumValue = low),
    )
}

/**
 * The part of a [length] that a layout can take, which is 16,777,215 pixels at most.
 *
 * @param length the length in pixels, summed up as a [Long] so that it does not overflow.
 * @return the length a layout can report, never negative.
 * @since 1.0.0
 */
@DavilsInternal
public fun drawableLength(length: Long): Int = length.coerceIn(minimumValue = 0L, maximumValue = LONGEST).toInt()
