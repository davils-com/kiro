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

package com.davils.kiro.platform.terminal.cell

import com.davils.kiro.platform.terminal.cell.internal.Cells
import com.davils.kiro.platform.terminal.picture.kitty.internal.PlaceholderMarks
import com.davils.kiro.platform.terminal.unicode.internal.appendCode
import com.davils.kiro.platform.terminal.unicode.internal.codeText

/**
 * A line of a terminal at one moment. It never changes, so it can be read from every thread.
 *
 * @property columns how many cells it has.
 * @property length how many cells from the start hold something.
 * @property isWrapped whether the next line goes on with the text of this one.
 * @property size how large its characters are.
 * @since 1.0.0
 */
public class TerminalLine internal constructor(
    public val columns: Int,
    private val cells: Cells,
    public val length: Int,
    public val isWrapped: Boolean,
    public val size: LineSize,
) {
    /**
     * Returns the first code point of a cell.
     *
     * @param column the cell.
     * @return the code point, or 0 for an empty cell and the second half of a wide character.
     * @since 1.0.0
     */
    public fun codeAt(column: Int): Int = cells.text[column]

    /**
     * Returns what a cell shows.
     *
     * @param column the cell.
     * @return its text, empty for an empty cell and the second half of a wide character.
     * @since 1.0.0
     */
    public fun textAt(column: Int): String {
        val code = codeAt(column)
        if (code == 0 || code == PlaceholderMarks.CODE) return ""
        return cells.clusters?.get(column) ?: codeText(code)
    }

    /**
     * Returns the color of the text of a cell.
     *
     * @param column the cell.
     * @return the color.
     * @since 1.0.0
     */
    public fun frontAt(column: Int): CellColor = CellColor(cells.front[column])

    /**
     * Returns the color behind the text of a cell.
     *
     * @param column the cell.
     * @return the color.
     * @since 1.0.0
     */
    public fun backAt(column: Int): CellColor = CellColor(cells.back[column])

    /**
     * Returns the color of the line below the text of a cell.
     *
     * @param column the cell.
     * @return the color, the default one when it is that of the text.
     * @since 1.0.0
     */
    public fun underlineAt(column: Int): CellColor = CellColor(cells.underline?.get(column) ?: 0)

    /**
     * Returns how a cell is written.
     *
     * @param column the cell.
     * @return the style.
     * @since 1.0.0
     */
    public fun styleAt(column: Int): CellStyle = CellStyle(cells.style[column])

    /**
     * Returns the link behind a cell.
     *
     * @param column the cell.
     * @return the link, or `null` for none.
     * @since 1.0.0
     */
    public fun linkAt(column: Int): TerminalLink? = cells.links?.get(column)

    /**
     * Returns the text of some cells. An empty cell between two texts is a space.
     *
     * @param from the first cell.
     * @param to the cell after the last one, which counts up to [length] only.
     * @return the text.
     * @since 1.0.0
     */
    public fun text(from: Int = 0, to: Int = length): String {
        val builder = StringBuilder()
        for (column in from until minOf(a = to, b = length)) append(builder, column)
        return builder.toString()
    }

    /**
     * Shows the size, never the text.
     *
     * @return the line as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalLine(columns=$columns, length=$length, isWrapped=$isWrapped)"

    private fun append(builder: StringBuilder, column: Int) {
        val code = codeAt(column)
        val cluster = cells.clusters?.get(column)
        when {
            code == PlaceholderMarks.CODE -> builder.append(' ')
            cluster != null -> builder.append(cluster)
            code != 0 -> builder.appendCode(code)
            !styleAt(column).isSilent -> builder.append(' ')
        }
    }
}
