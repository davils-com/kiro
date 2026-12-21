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
 * The colors of the surfaces of a theme, from the floor of a window up to what floats above it. A material of the theme
 * tints its glass with these colors and falls back to them where it draws solid.
 *
 * @property canvas the color of the floor of a window, behind every surface.
 * @property sunken the color of a surface that lies below the canvas, such as a well or a track.
 * @property raised the color of a surface that lies on the canvas, such as a card or a panel.
 * @property overlay the color of a surface that floats above the others, such as a menu or a dialog.
 * @since 1.0.0
 */
@Immutable
public class SurfaceColors(
    public val canvas: Color,
    public val sunken: Color,
    public val raised: Color,
    public val overlay: Color,
) {
    /**
     * Returns a copy of this [SurfaceColors] with the given values replaced and every other value kept.
     *
     * @param canvas the new value of [canvas].
     * @param sunken the new value of [sunken].
     * @param raised the new value of [raised].
     * @param overlay the new value of [overlay].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        canvas: Color = this.canvas,
        sunken: Color = this.sunken,
        raised: Color = this.raised,
        overlay: Color = this.overlay,
    ): SurfaceColors = SurfaceColors(
        canvas = canvas,
        sunken = sunken,
        raised = raised,
        overlay = overlay,
    )

    override fun equals(other: Any?): Boolean = other is SurfaceColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SurfaceColors(" +
        "canvas=$canvas, " +
        "sunken=$sunken, " +
        "raised=$raised, " +
        "overlay=$overlay)"

    private fun values(): List<Any?> = listOf(
        canvas,
        sunken,
        raised,
        overlay,
    )
}
