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

import com.davils.kiro.platform.terminal.cursor.CursorShape

private const val MOST_LINES: Int = 1_000_000

private const val USUAL_LINES: Int = 10_000

private const val MEGABYTE: Int = 1024 * 1024

private const val PICTURES: Int = 128 * MEGABYTE

private const val SEQUENCE: Int = 8 * MEGABYTE

/**
 * How a terminal behaves. Everything a program could use up has a bound here.
 *
 * @property historyLines how many lines that left the screen are kept, at most a million.
 * @property isAmbiguousWide whether characters that Unicode calls ambiguous take two cells, as in Chinese and Japanese.
 * @property cursorShape the shape of the cursor until a program chooses another one.
 * @property isCursorBlinking whether the cursor blinks until a program says otherwise.
 * @property isClipboardWritable whether a program may offer a text for the clipboard. The terminal only tells
 * [TerminalEvent.Clipboard]; whoever shows it decides and asks.
 * @property isPictureShown whether pictures of programs are kept and shown.
 * @property pictureBytes how many bytes all pictures of a terminal take at most.
 * @property sequenceBytes how long a single text of a program to the terminal may be; a longer one is left out.
 * @property isHistoryKeptOnClear whether clearing the screen moves its lines into the history.
 * @constructor Describes the behavior.
 * @throws IllegalArgumentException if a bound is out of range.
 * @since 1.0.0
 */
public class TerminalSettings(
    public val historyLines: Int = USUAL_LINES,
    public val isAmbiguousWide: Boolean = false,
    public val cursorShape: CursorShape = CursorShape.Block,
    public val isCursorBlinking: Boolean = true,
    public val isClipboardWritable: Boolean = true,
    public val isPictureShown: Boolean = true,
    public val pictureBytes: Int = PICTURES,
    public val sequenceBytes: Int = SEQUENCE,
    public val isHistoryKeptOnClear: Boolean = true,
) {
    init {
        require(historyLines in 0..MOST_LINES) { "A terminal keeps at most a million lines" }
        require(pictureBytes >= 0 && sequenceBytes > 0) { "A bound of a terminal is a positive number" }
    }

    /**
     * Compares all settings.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is TerminalSettings && values() == other.values()

    /**
     * Returns the hash of all settings.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the settings.
     *
     * @return the settings as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalSettings(historyLines=$historyLines, cursorShape=$cursorShape)"

    private fun values(): List<Any> = listOf(
        historyLines,
        isAmbiguousWide,
        cursorShape,
        isCursorBlinking,
        isClipboardWritable,
        isPictureShown,
        pictureBytes,
        sequenceBytes,
        isHistoryKeptOnClear,
    )
}
