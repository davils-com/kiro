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

/**
 * Cells beside each other that look the same.
 *
 * A run is either a row of cells with one [Char] each, or one cluster: a single sign that needs more than one
 * [Char] or more than one cell, such as an emoji, an ideograph or a letter with its marks. So every sign lies in its
 * own cells, whatever the font thinks of its width.
 *
 * @property column the first cell, from 0.
 * @property columns how many cells the run takes.
 * @property text what the cells show.
 * @property look how the cells look.
 * @property isCluster whether [text] is one sign over all of its cells.
 * @throws IllegalArgumentException if a run that is no cluster does not have one [Char] for each cell.
 * @since 1.0.0
 */
@Immutable
public class ScreenRun(
    public val column: Int,
    public val columns: Int,
    public val text: String,
    public val look: CellLook = CellLook.Default,
    public val isCluster: Boolean = false,
) {
    init {
        require(isCluster || text.length == columns) { "A run has one character for each of its cells" }
    }

    internal val end: Int get() = column + columns

    internal val isBlank: Boolean = text.isBlank()

    override fun equals(other: Any?): Boolean = this === other || (other is ScreenRun && values() == other.values())

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ScreenRun(column=$column, columns=$columns, look=$look, isCluster=$isCluster)"

    private fun values(): List<Any?> = listOf(column, columns, text, look, isCluster)
}
