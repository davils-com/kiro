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

package com.davils.kiro.ui.components.floating

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

/**
 * The placement values of a [Floating].
 *
 * @property outside the fraction of the pinned element that lies outside of the content, from `0` for none to `1` for
 * all of it.
 * @property offsetX how far the pinned element moves from the start or the end edge towards the middle of the content.
 * @property offsetY how far the pinned element moves from the top or the bottom edge towards the middle of the content.
 * @since 1.0.0
 */
@Immutable
public class FloatingStyle(
    public val outside: Float,
    public val offsetX: Dp,
    public val offsetY: Dp,
) {
    /**
     * Returns a copy of this [FloatingStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        outside: Float = this.outside,
        offsetX: Dp = this.offsetX,
        offsetY: Dp = this.offsetY,
    ): FloatingStyle = FloatingStyle(
        outside = outside,
        offsetX = offsetX,
        offsetY = offsetY,
    )

    override fun equals(other: Any?): Boolean = other is FloatingStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FloatingStyle(" +
        "outside=$outside, " +
        "offsetX=$offsetX, " +
        "offsetY=$offsetY)"

    private fun values(): List<Any?> = listOf(
        outside,
        offsetX,
        offsetY,
    )
}
