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

package com.davils.kiro.platform.terminal.color

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.color.internal.ColorTable

/**
 * The colors a terminal has at one moment: those of its palette and the ones a program changed.
 *
 * @property palette the colors without the changes of the program.
 * @since 1.0.0
 */
public class TerminalColors internal constructor(
    public val palette: TerminalPalette,
    private val changes: Map<Int, Int>,
) {
    /**
     * The color behind the text.
     *
     * @since 1.0.0
     */
    public val background: Int get() = changes[ColorTable.BACK] ?: palette.background

    /**
     * The color of plain text.
     *
     * @since 1.0.0
     */
    public val foreground: Int get() = changes[ColorTable.FRONT] ?: palette.foreground

    /**
     * The color of the cursor.
     *
     * @since 1.0.0
     */
    public val cursor: Int get() = changes[ColorTable.CURSOR] ?: palette.cursor

    /**
     * Returns the exact color of a cell.
     *
     * @param color the color the program asked for.
     * @return the color as `0xRRGGBB`, or `null` for the default one.
     * @since 1.0.0
     */
    public fun rgbOf(color: CellColor): Int? {
        val index = color.index ?: return color.rgb
        return changes[index] ?: palette.indexed(index)
    }

    /**
     * Shows how many colors were changed.
     *
     * @return the colors as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalColors($palette, changes=${changes.size})"
}
