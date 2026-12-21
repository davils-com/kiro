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
 * The colors of the accent of a theme: the most important action and everything that is selected.
 *
 * @property solid the color of a filled accent surface, such as the main button or a checked box.
 * @property onSolid the color of text and icons on [solid].
 * @property hover the color of [solid] while the pointer is over it.
 * @property pressed the color of [solid] while it is held down.
 * @property soft the color of a quiet accent surface, such as the background of a selected row.
 * @property content the color of accent text and icons on a neutral surface, such as a link.
 * @since 1.0.0
 */
@Immutable
public class AccentColors(
    public val solid: Color,
    public val onSolid: Color,
    public val hover: Color,
    public val pressed: Color,
    public val soft: Color,
    public val content: Color,
) {
    /**
     * Returns a copy of this [AccentColors] with the given values replaced and every other value kept.
     *
     * @param solid the new value of [solid].
     * @param onSolid the new value of [onSolid].
     * @param hover the new value of [hover].
     * @param pressed the new value of [pressed].
     * @param soft the new value of [soft].
     * @param content the new value of [content].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        solid: Color = this.solid,
        onSolid: Color = this.onSolid,
        hover: Color = this.hover,
        pressed: Color = this.pressed,
        soft: Color = this.soft,
        content: Color = this.content,
    ): AccentColors = AccentColors(
        solid = solid,
        onSolid = onSolid,
        hover = hover,
        pressed = pressed,
        soft = soft,
        content = content,
    )

    override fun equals(other: Any?): Boolean = other is AccentColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AccentColors(" +
        "solid=$solid, " +
        "onSolid=$onSolid, " +
        "hover=$hover, " +
        "pressed=$pressed, " +
        "soft=$soft, " +
        "content=$content)"

    private fun values(): List<Any?> = listOf(
        solid,
        onSolid,
        hover,
        pressed,
        soft,
        content,
    )
}
