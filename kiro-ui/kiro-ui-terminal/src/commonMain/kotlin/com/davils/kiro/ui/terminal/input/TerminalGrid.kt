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

package com.davils.kiro.ui.terminal.input

import androidx.compose.runtime.Immutable

/**
 * How many cells fit into a terminal, and how large they are.
 *
 * @property columns how many cells fit beside each other, at least one.
 * @property rows how many lines fit below each other, at least one.
 * @property cellWidth the width of a cell in pixels.
 * @property cellHeight the height of a cell in pixels.
 * @since 1.0.0
 */
@Immutable
public class TerminalGrid(
    public val columns: Int,
    public val rows: Int,
    public val cellWidth: Int,
    public val cellHeight: Int,
) {
    override fun equals(other: Any?): Boolean = other is TerminalGrid && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "TerminalGrid(columns=$columns, rows=$rows, cellWidth=$cellWidth, cellHeight=$cellHeight)"

    private fun values(): List<Int> = listOf(columns, rows, cellWidth, cellHeight)
}
