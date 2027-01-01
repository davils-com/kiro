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
 * A cell of a terminal, on the screen or in the history.
 *
 * @property line the number of the line. Numbers go up and are never given twice, until the width changes.
 * @property column the cell.
 * @constructor Names a cell.
 * @since 1.0.0
 */
public class TerminalPlace(public val line: Long, public val column: Int) : Comparable<TerminalPlace> {
    /**
     * Compares which cell comes first.
     *
     * @param other the other cell.
     * @return a negative number when this one comes first, 0 for the same cell.
     * @since 1.0.0
     */
    override fun compareTo(other: TerminalPlace): Int =
        compareValuesBy(a = this, b = other, TerminalPlace::line, TerminalPlace::column)

    /**
     * Compares the line and the column.
     *
     * @param other what to compare with.
     * @return whether both are the same cell.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is TerminalPlace && line == other.line && column == other.column

    /**
     * Returns the hash of the line and the column.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(line, column).hashCode()

    /**
     * Shows the numbers.
     *
     * @return the cell as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalPlace(line=$line, column=$column)"
}
