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

package com.davils.kiro.ui.effects.pixelimage

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.time.Duration

/**
 * The grid, the order and the motion of a [PixelImage].
 *
 * @property columns the number of columns of blocks.
 * @property rows the number of rows of blocks.
 * @property order the order in which the blocks appear.
 * @property seed the seed of the random order, so that the same picture appears the same way.
 * @property coverColor the color of a block that has not appeared yet.
 * @property duration the time until every block has appeared.
 * @property easing the easing of the appearance over the whole picture.
 * @since 1.0.0
 */
@Immutable
public class PixelImageStyle(
    public val columns: Int,
    public val rows: Int,
    public val order: PixelOrder,
    public val seed: Int,
    public val coverColor: Color,
    public val duration: Duration,
    public val easing: Easing,
) {
    /**
     * Returns a copy of this [PixelImageStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        columns: Int = this.columns,
        rows: Int = this.rows,
        order: PixelOrder = this.order,
        seed: Int = this.seed,
        coverColor: Color = this.coverColor,
        duration: Duration = this.duration,
        easing: Easing = this.easing,
    ): PixelImageStyle = PixelImageStyle(
        columns = columns,
        rows = rows,
        order = order,
        seed = seed,
        coverColor = coverColor,
        duration = duration,
        easing = easing,
    )

    override fun equals(other: Any?): Boolean = other is PixelImageStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PixelImageStyle(" +
        "columns=$columns, " +
        "rows=$rows, " +
        "order=$order, " +
        "seed=$seed, " +
        "coverColor=$coverColor, " +
        "duration=$duration, " +
        "easing=$easing)"

    private fun values(): List<Any?> = listOf(
        columns,
        rows,
        order,
        seed,
        coverColor,
        duration,
        easing,
    )
}
