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

/**
 * Some cells from one place to another.
 *
 * @property start the first cell.
 * @property end the cell after the last one.
 * @property isBlock whether it is a rectangle and not running text.
 * @constructor Describes the cells. Places in the wrong order change theirs.
 * @since 1.0.0
 */
public class TerminalRange private constructor(
    public val start: TerminalPlace,
    public val end: TerminalPlace,
    public val isBlock: Boolean,
) {
    private val isNarrow: Boolean get() = isBlock && start.column == end.column

    /**
     * Whether there is no cell in it.
     *
     * @since 1.0.0
     */
    public val isEmpty: Boolean get() = isNarrow || start == end

    /**
     * Returns which cells of a line belong to it.
     *
     * @param line the number of the line.
     * @param columns how many cells the line has.
     * @return the cells, or `null` for none.
     * @since 1.0.0
     */
    public fun cellsOf(line: Long, columns: Int): IntRange? {
        if (line !in start.line..end.line) return null
        val first = start.column.takeIf { isBlock || line == start.line } ?: 0
        val last = end.column.takeIf { isBlock || line == end.line } ?: columns
        val cells = first until minOf(a = last, b = columns)
        return cells.takeUnless(IntRange::isEmpty)
    }

    /**
     * Compares the places and the shape.
     *
     * @param other what to compare with.
     * @return whether both are the same cells.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is TerminalRange && start == other.start && end == other.end && isBlock == other.isBlock

    /**
     * Returns the hash of the places and the shape.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(start, end, isBlock).hashCode()

    /**
     * Shows the places.
     *
     * @return the cells as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalRange($start, $end, isBlock=$isBlock)"

    /**
     * Makes ranges.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns the cells between two places, in whichever order they are.
         *
         * @param from one end.
         * @param to the other end.
         * @param isBlock whether it is a rectangle and not running text.
         * @return the cells, without the one at the later end.
         * @since 1.0.0
         */
        public fun of(from: TerminalPlace, to: TerminalPlace, isBlock: Boolean = false): TerminalRange {
            val first = minOf(a = from, b = to)
            val last = maxOf(a = from, b = to)
            if (!isBlock) return TerminalRange(start = first, end = last, isBlock = false)
            val left = minOf(a = from.column, b = to.column)
            val right = maxOf(a = from.column, b = to.column)
            return TerminalRange(
                start = TerminalPlace(line = first.line, column = left),
                end = TerminalPlace(line = last.line, column = right),
                isBlock = true,
            )
        }
    }
}
