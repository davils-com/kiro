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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.Limits

/**
 * Where a window is on the desktop: its bounds while it floats, in dp, and its [mode].
 *
 * A desktop renderer reports it through [WindowRouter.reportGeometry], a snapshot keeps it, and a window restored
 * from a snapshot opens with it in [WindowHandle.geometry]. It holds only numbers of the platform, never anything of
 * a route. A browser has no geometry.
 *
 * Immutable.
 *
 * @property x the left edge of the floating bounds, in dp from the origin of the screens.
 * @property y the top edge of the floating bounds, in dp from the origin of the screens.
 * @property width the width of the floating bounds, in dp.
 * @property height the height of the floating bounds, in dp.
 * @property mode whether the window floats, is maximized or covers its screen.
 * @throws IllegalArgumentException if [x] or [y] lies beyond [Limits.MAX_WINDOW_EXTENT] from the origin, or [width]
 *   or [height] is not between `1` and [Limits.MAX_WINDOW_EXTENT].
 * @since 1.0.0
 */
public class WindowGeometry(
    public val x: Int,
    public val y: Int,
    public val width: Int,
    public val height: Int,
    public val mode: WindowMode = WindowMode.Floating,
) {
    init {
        require(x in POSITIONS && y in POSITIONS) { "The position of a window geometry is out of range" }
        require(width in SIZES && height in SIZES) { "The size of a window geometry is out of range" }
    }

    /**
     * Returns a copy with the given values replaced and every other value kept.
     *
     * @param x the new value of [x].
     * @param y the new value of [y].
     * @param width the new value of [width].
     * @param height the new value of [height].
     * @param mode the new value of [mode].
     * @return the copy.
     * @throws IllegalArgumentException if a value is out of range, as for the constructor.
     * @since 1.0.0
     */
    public fun copy(
        x: Int = this.x,
        y: Int = this.y,
        width: Int = this.width,
        height: Int = this.height,
        mode: WindowMode = this.mode,
    ): WindowGeometry = WindowGeometry(x = x, y = y, width = width, height = height, mode = mode)

    /**
     * Compares the bounds and the mode.
     *
     * @param other the object to compare with.
     * @return whether [other] is the same geometry.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is WindowGeometry && values() == other.values()

    /**
     * Hashes the bounds and the mode.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the bounds and the mode.
     *
     * @return the geometry as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowGeometry(x=$x, y=$y, width=$width, height=$height, mode=$mode)"

    private fun values(): List<Any> = listOf(x, y, width, height, mode)

    private companion object {
        val POSITIONS: IntRange = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT
        val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT
    }
}
