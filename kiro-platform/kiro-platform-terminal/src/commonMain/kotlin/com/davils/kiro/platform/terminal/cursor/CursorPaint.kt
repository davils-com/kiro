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

package com.davils.kiro.platform.terminal.cursor

import com.davils.kiro.platform.terminal.cell.CellColor

/**
 * The color of the extra cursors of a frame, or of the text under them.
 *
 * @property isSwapped whether the color comes from the cell under the cursor: its text for the cursor, and what is
 * behind it for the text.
 * @property color the color a program chose, or `null` for that of the main cursor.
 * @since 1.0.0
 */
public class CursorPaint internal constructor(public val isSwapped: Boolean, public val color: CellColor?) {
    /**
     * Compares both values.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is CursorPaint && isSwapped == other.isSwapped && color == other.color

    /**
     * Returns the hash of both values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(isSwapped, color).hashCode()

    /**
     * Shows both values.
     *
     * @return the color as text.
     * @since 1.0.0
     */
    override fun toString(): String = "CursorPaint(isSwapped=$isSwapped, color=${color ?: "usual"})"

    /**
     * The usual color.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The color of the main cursor.
         *
         * @since 1.0.0
         */
        public val Usual: CursorPaint = CursorPaint(isSwapped = false, color = null)
    }
}
