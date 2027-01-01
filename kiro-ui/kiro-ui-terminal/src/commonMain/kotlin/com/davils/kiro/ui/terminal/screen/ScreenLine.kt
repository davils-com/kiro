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
 * One line of a [TerminalScreen].
 *
 * @property runs the cells of the line from the left, without overlap. Cells no run covers are empty.
 * @property scale how large the cells are drawn.
 * @since 1.0.0
 */
@Immutable
public class ScreenLine(
    public val runs: List<ScreenRun>,
    public val scale: LineScale = LineScale.Single,
) {
    /**
     * The text of the line, without the empty cells at its end.
     *
     * @since 1.0.0
     */
    public val text: String by lazy {
        val builder = StringBuilder()
        runs.forEachIndexed { index, run ->
            val before = runs.getOrNull(index - 1)
            repeat(run.column - (before?.end ?: 0)) { builder.append(' ') }
            builder.append(run.text)
        }
        builder.toString().trimEnd()
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is ScreenLine && runs == other.runs && scale == other.scale)

    override fun hashCode(): Int = listOf(runs, scale).hashCode()

    override fun toString(): String = "ScreenLine(runs=${runs.size}, scale=$scale)"

    /**
     * Holds the line without cells.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A line without cells.
         *
         * @since 1.0.0
         */
        public val Empty: ScreenLine = ScreenLine(emptyList())
    }
}
