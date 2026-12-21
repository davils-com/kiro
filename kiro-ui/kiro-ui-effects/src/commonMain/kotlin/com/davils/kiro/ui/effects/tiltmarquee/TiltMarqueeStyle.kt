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

package com.davils.kiro.ui.effects.tiltmarquee

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.effects.marquee.MarqueeStyle

/**
 * The plane, the columns and the motion of a [TiltMarquee].
 *
 * @property track the gap between the tiles of a column and the speed of the columns.
 * @property columns the number of columns.
 * @property gap the space between the columns.
 * @property pitch the angle in degrees the plane tilts back by.
 * @property turn the angle in degrees the plane turns by around the eye.
 * @property scale the scale of the plane, so that it covers the corners once it is turned.
 * @property perspective the distance of the eye from the plane, in multiples of the density.
 * @since 1.0.0
 */
@Immutable
public class TiltMarqueeStyle(
    public val track: MarqueeStyle,
    public val columns: Int,
    public val gap: Dp,
    public val pitch: Float,
    public val turn: Float,
    public val scale: Float,
    public val perspective: Float,
) {
    /**
     * Returns a copy of this [TiltMarqueeStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        track: MarqueeStyle = this.track,
        columns: Int = this.columns,
        gap: Dp = this.gap,
        pitch: Float = this.pitch,
        turn: Float = this.turn,
        scale: Float = this.scale,
        perspective: Float = this.perspective,
    ): TiltMarqueeStyle = TiltMarqueeStyle(
        track = track,
        columns = columns,
        gap = gap,
        pitch = pitch,
        turn = turn,
        scale = scale,
        perspective = perspective,
    )

    override fun equals(other: Any?): Boolean = other is TiltMarqueeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TiltMarqueeStyle(" +
        "track=$track, " +
        "columns=$columns, " +
        "gap=$gap, " +
        "pitch=$pitch, " +
        "turn=$turn, " +
        "scale=$scale, " +
        "perspective=$perspective)"

    private fun values(): List<Any?> = listOf(
        track,
        columns,
        gap,
        pitch,
        turn,
        scale,
        perspective,
    )
}
