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

package com.davils.kiro.platform.terminal

/**
 * How large a terminal is.
 *
 * @property columns how many cells a line has.
 * @property rows how many lines are shown.
 * @property cellWidth how many pixels a cell is wide, 0 when nobody knows.
 * @property cellHeight how many pixels a cell is high, 0 when nobody knows.
 * @constructor Describes a size.
 * @throws IllegalArgumentException if a number is outside [MAX_COLUMNS], [MAX_ROWS] or [MAX_CELL].
 * @since 1.0.0
 */
public class TerminalSize(
    public val columns: Int,
    public val rows: Int,
    public val cellWidth: Int = 0,
    public val cellHeight: Int = 0,
) {
    init {
        require(columns in MIN_COLUMNS..MAX_COLUMNS && rows in 1..MAX_ROWS) { "A terminal cannot have this size" }
        require(cellWidth in 0..MAX_CELL && cellHeight in 0..MAX_CELL) { "A cell cannot have this size" }
    }

    /**
     * Compares all numbers.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is TerminalSize && values() == other.values()

    /**
     * Returns the hash of all numbers.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the numbers.
     *
     * @return the size as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalSize(${columns}x$rows, cell=${cellWidth}x$cellHeight)"

    private fun values(): List<Int> = listOf(columns, rows, cellWidth, cellHeight)

    /**
     * Holds the bounds of a size.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The fewest cells a line can have.
         *
         * @since 1.0.0
         */
        public const val MIN_COLUMNS: Int = 2

        /**
         * The most cells a line can have.
         *
         * @since 1.0.0
         */
        public const val MAX_COLUMNS: Int = 1_000

        /**
         * The most lines that can be shown.
         *
         * @since 1.0.0
         */
        public const val MAX_ROWS: Int = 1_000

        /**
         * The most pixels a side of a cell can have.
         *
         * @since 1.0.0
         */
        public const val MAX_CELL: Int = 1_000

        /**
         * The size of a terminal before it is shown.
         *
         * @since 1.0.0
         */
        public val Default: TerminalSize = TerminalSize(columns = 80, rows = 24)
    }
}
