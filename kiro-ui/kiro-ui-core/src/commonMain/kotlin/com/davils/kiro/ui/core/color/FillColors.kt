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
 * The neutral fills of a theme: what a control lays below its content to set itself apart from the surface.
 *
 * @property faint the color of the quietest fill, such as the footer of a dialog or a row under the pointer.
 * @property soft the color of a quiet fill, such as a secondary button, a track or a placeholder.
 * @property hover the color of an item while the pointer is over it or while it is highlighted.
 * @property pressed the color of an item while it is held down.
 * @since 1.0.0
 */
@Immutable
public class FillColors(
    public val faint: Color,
    public val soft: Color,
    public val hover: Color,
    public val pressed: Color,
) {
    /**
     * Returns a copy of this [FillColors] with the given values replaced and every other value kept.
     *
     * @param faint the new value of [faint].
     * @param soft the new value of [soft].
     * @param hover the new value of [hover].
     * @param pressed the new value of [pressed].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        faint: Color = this.faint,
        soft: Color = this.soft,
        hover: Color = this.hover,
        pressed: Color = this.pressed,
    ): FillColors = FillColors(
        faint = faint,
        soft = soft,
        hover = hover,
        pressed = pressed,
    )

    override fun equals(other: Any?): Boolean = other is FillColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FillColors(" +
        "faint=$faint, " +
        "soft=$soft, " +
        "hover=$hover, " +
        "pressed=$pressed)"

    private fun values(): List<Any?> = listOf(
        faint,
        soft,
        hover,
        pressed,
    )
}
