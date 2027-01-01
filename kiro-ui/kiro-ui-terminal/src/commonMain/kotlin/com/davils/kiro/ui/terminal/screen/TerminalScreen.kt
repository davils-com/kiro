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
 * What a terminal shows at one moment: a part of everything that was said in it.
 *
 * The lines of a terminal have numbers that stay the same while older lines are forgotten, so a position in the past
 * can be named with [top].
 *
 * @property columns how many cells a line has.
 * @property lines the visible lines from above.
 * @property cursors the cursors that can be seen, the one of the keyboard first.
 * @property badges the signs beside the lines.
 * @property pictures the pictures, the lowest first.
 * @property texts the texts that have another size than the lines.
 * @property top the number of the first visible line.
 * @property first the number of the oldest line that is still known.
 * @property bottom the number [top] has when the newest lines show.
 * @since 1.0.0
 */
@Immutable
public class TerminalScreen(
    public val columns: Int,
    public val lines: List<ScreenLine>,
    public val cursors: List<ScreenCursor> = emptyList(),
    public val badges: List<ScreenBadge> = emptyList(),
    public val pictures: List<ScreenPicture> = emptyList(),
    public val texts: List<ScreenText> = emptyList(),
    public val top: Long = 0,
    public val first: Long = 0,
    public val bottom: Long = top,
) {
    /**
     * The visible text, a line for each line of the screen, without the empty ones at the end.
     *
     * @since 1.0.0
     */
    public val text: String by lazy {
        val written = lines.mapIndexed(::written)
        val last = written.indexOfLast { line -> line.isNotEmpty() }
        written.take(last + 1).joinToString(separator = "\n")
    }

    private fun written(row: Int, line: ScreenLine): String {
        val own = texts.filter { text -> text.rows.first == row && text.area.top >= 0 }
        if (own.isEmpty()) return line.text
        val builder = StringBuilder(line.text)
        own.sortedByDescending { text -> text.columns.first }.forEach { text ->
            val end = text.columns.last + 1
            val start = text.columns.first
            while (builder.length < end) builder.append(' ')
            builder.setRange(startIndex = start, endIndex = end, value = text.text.padEnd(end - start))
        }
        return builder.toString().trimEnd()
    }

    override fun toString(): String =
        "TerminalScreen(columns=$columns, lines=${lines.size}, top=$top, first=$first, bottom=$bottom)"

    /**
     * Holds the screen that shows nothing.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A screen without lines.
         *
         * @since 1.0.0
         */
        public val Empty: TerminalScreen = TerminalScreen(columns = 0, lines = emptyList())
    }
}
