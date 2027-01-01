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

package com.davils.kiro.platform.terminal.frame

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cell.CellStyle

/**
 * A text in a [TerminalFrame] that has another size than the rest and fills several cells. Its cells are in the lines
 * too, where their style is [CellStyle.isScaled], so their background, and copying, work as usual.
 *
 * The text belongs into the whole [area]. Only what lies in the [rows] and [columns] is to be drawn.
 *
 * @property text the text, which takes one line.
 * @property scale how large the text is, where 1 is the usual size.
 * @property area the cells the text fills.
 * @property across where the text lies between left and right when it is smaller than its area.
 * @property down where the text lies between top and bottom when it is smaller than its area.
 * @property rows the lines that show it.
 * @property columns the columns that show it.
 * @property front the color of the text.
 * @property back the color behind the text.
 * @property style how the text is written.
 * @since 1.0.0
 */
public class ShownText internal constructor(
    public val text: String,
    public val scale: Float,
    public val area: CellArea,
    public val across: TextSide,
    public val down: TextSide,
    public val rows: IntRange,
    public val columns: IntRange,
    public val front: CellColor,
    public val back: CellColor,
    public val style: CellStyle,
) {
    /**
     * Compares the text, how it looks and where it is.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ShownText && values() == other.values()

    /**
     * Returns the hash of the text, how it looks and where it is.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the size and the place, never the text.
     *
     * @return the shown text as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShownText(scale=$scale, rows=$rows, columns=$columns)"

    private fun values(): List<Any> = listOf(text, scale, area, across, down, rows, columns, front, back, style)
}
