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

package com.davils.kiro.ui.core.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors of the stars of a rating.
 *
 * @property fill the color of a star that is given.
 * @property outline the color of the line around a star that is given, which sets a bright [fill] apart from the
 * surface.
 * @since 1.0.0
 */
@Immutable
public class RatingColors(public val fill: Color, public val outline: Color) {
    /**
     * Returns a copy of this [RatingColors] with the given values replaced and every other value kept.
     *
     * @param fill the new value of [fill].
     * @param outline the new value of [outline].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(fill: Color = this.fill, outline: Color = this.outline): RatingColors =
        RatingColors(fill = fill, outline = outline)

    override fun equals(other: Any?): Boolean = other is RatingColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "RatingColors(fill=$fill, outline=$outline)"

    private fun values(): List<Any?> = listOf(fill, outline)
}
