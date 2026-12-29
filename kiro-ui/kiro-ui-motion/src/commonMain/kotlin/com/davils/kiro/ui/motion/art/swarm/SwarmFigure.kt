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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.time.Duration

/**
 * What the particles of a [SwarmArt] form: points in space, where they stand in the art and how the figure turns.
 *
 * When a swarm flies from one figure to the next, the particle at an index goes from the point at this index to the
 * point at the same index. The order of the points therefore decides who flies where: a shuffled order mixes the
 * particles, the same order moves them as one. Two figures with the same [points] do not scatter, the one turns into
 * the other.
 *
 * @property points the points, each of which one particle takes.
 * @property center the middle of the figure as shares of the width and the height; a value outside of `0` to `1` stands
 * beyond the edge.
 * @property size the width of the space of the figure as a share of the smaller side of the art.
 * @property scale how large the symbols and dots are, as a factor on the size of the style; it glides along with the
 * figure.
 * @property colors the colors the tones of the points choose from, or `null` for the ones of the style.
 * @property symbols the symbols the particles show, each of its letters one of them, or `null` for the ones of the
 * style; an empty text shows dots. Every symbol takes the color of its particle, also a picture such as an emoji.
 * @property yaw the degrees the figure is turned around its vertical axis, to the right.
 * @property pitch the degrees the figure is tilted towards the viewer.
 * @property spin the time of one turn around the vertical axis, on top of [yaw]; an infinite one stands still.
 * @property roll the time of one turn like a wheel; an infinite one stands still.
 * @property flutter how far the outer parts of the figure move up and down, like wings.
 * @since 1.0.0
 */
@Immutable
public class SwarmFigure(
    public val points: List<SwarmPoint>,
    public val center: Offset = Offset(x = 0.5f, y = 0.5f),
    public val size: Float = 0.8f,
    public val scale: Float = 1f,
    public val colors: List<Color>? = null,
    public val symbols: String? = null,
    public val yaw: Float = 0f,
    public val pitch: Float = 0f,
    public val spin: Duration = Duration.INFINITE,
    public val roll: Duration = Duration.INFINITE,
    public val flutter: Float = 0f,
) {
    /**
     * Returns a copy of this [SwarmFigure] with the given values replaced and every other value kept.
     *
     * @param points the new value of [points].
     * @param center the new value of [center].
     * @param size the new value of [size].
     * @param scale the new value of [scale].
     * @param colors the new value of [colors].
     * @param symbols the new value of [symbols].
     * @param yaw the new value of [yaw].
     * @param pitch the new value of [pitch].
     * @param spin the new value of [spin].
     * @param roll the new value of [roll].
     * @param flutter the new value of [flutter].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        points: List<SwarmPoint> = this.points,
        center: Offset = this.center,
        size: Float = this.size,
        scale: Float = this.scale,
        colors: List<Color>? = this.colors,
        symbols: String? = this.symbols,
        yaw: Float = this.yaw,
        pitch: Float = this.pitch,
        spin: Duration = this.spin,
        roll: Duration = this.roll,
        flutter: Float = this.flutter,
    ): SwarmFigure = SwarmFigure(
        points = points,
        center = center,
        size = size,
        scale = scale,
        colors = colors,
        symbols = symbols,
        yaw = yaw,
        pitch = pitch,
        spin = spin,
        roll = roll,
        flutter = flutter,
    )

    override fun equals(other: Any?): Boolean = other is SwarmFigure && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SwarmFigure(" +
        "points=${points.size}, " +
        "center=$center, " +
        "size=$size, " +
        "scale=$scale, " +
        "colors=${colors ?: "null"}, " +
        "symbols=${symbols ?: "null"}, " +
        "yaw=$yaw, " +
        "pitch=$pitch, " +
        "spin=$spin, " +
        "roll=$roll, " +
        "flutter=$flutter)"

    private fun values(): List<Any?> = listOf(
        points,
        center,
        size,
        scale,
        colors,
        symbols,
        yaw,
        pitch,
        spin,
        roll,
        flutter,
    )
}
