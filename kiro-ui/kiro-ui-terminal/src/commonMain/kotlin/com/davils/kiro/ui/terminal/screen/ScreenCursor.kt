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

package com.davils.kiro.ui.terminal.screen

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.terminal.view.TerminalMarkColors

/**
 * A cursor on a [TerminalScreen].
 *
 * @property column the cell, from 0.
 * @property row the line on the screen, from 0.
 * @property shape the shape.
 * @property columns how many cells it covers, which is two on a wide sign.
 * @property isBlinking whether it comes and goes while the terminal has the keyboard. It stays while the motion is
 *   reduced.
 * @property colors the color of the cursor and of the text under it, or `null` for those of the terminal.
 * @since 1.0.0
 */
@Immutable
public class ScreenCursor(
    public val column: Int,
    public val row: Int,
    public val shape: ScreenCursorShape = ScreenCursorShape.Block,
    public val columns: Int = 1,
    public val isBlinking: Boolean = false,
    public val colors: TerminalMarkColors? = null,
) {
    override fun equals(other: Any?): Boolean = other is ScreenCursor && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ScreenCursor(" +
        "column=$column, " +
        "row=$row, " +
        "shape=$shape, " +
        "columns=$columns, " +
        "isBlinking=$isBlinking, " +
        "colors=${colors ?: "null"})"

    private fun values(): List<Any?> = listOf(column, row, shape, columns, isBlinking, colors)
}
