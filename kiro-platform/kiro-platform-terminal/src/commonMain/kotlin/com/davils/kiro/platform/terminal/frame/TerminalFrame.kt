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

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.color.TerminalColors
import com.davils.kiro.platform.terminal.cursor.ExtraCursors
import com.davils.kiro.platform.terminal.cursor.TerminalCursor
import com.davils.kiro.platform.terminal.frame.internal.FrameExtras
import com.davils.kiro.platform.terminal.frame.internal.FramePlace
import com.davils.kiro.platform.terminal.mode.TerminalModes

/**
 * What a terminal shows at one moment. It never changes, so a window can draw it while the program goes on.
 *
 * @property size the size of the terminal.
 * @property lines the lines that are shown, from the top.
 * @property cursor where the cursor is.
 * @property modes what the program wants from the keys and the mouse.
 * @property isAlternate whether a program in full screen runs, which has no history.
 * @property colors the colors, with the changes of the program.
 * @property commands the commands whose prompt or typed line is shown.
 * @since 1.0.0
 */
public class TerminalFrame internal constructor(
    public val size: TerminalSize,
    private val place: FramePlace,
    public val lines: List<TerminalLine>,
    public val cursor: TerminalCursor,
    public val modes: TerminalModes,
    public val isAlternate: Boolean,
    public val colors: TerminalColors,
    public val commands: List<TerminalCommand>,
    private val extras: FrameExtras,
) {
    /**
     * The number of the first line that is shown.
     *
     * @since 1.0.0
     */
    public val top: Long get() = place.top

    /**
     * The number of the oldest line that is still there.
     *
     * @since 1.0.0
     */
    public val first: Long get() = place.first

    /**
     * The number the top has when the newest lines are shown.
     *
     * @since 1.0.0
     */
    public val bottom: Long get() = place.bottom

    /**
     * The pictures that are shown, the lowest first.
     *
     * @since 1.0.0
     */
    public val pictures: List<ShownPicture> get() = extras.pictures

    /**
     * The texts of another size that are shown.
     *
     * @since 1.0.0
     */
    public val texts: List<ShownText> get() = extras.texts

    /**
     * The cursors besides the main one.
     *
     * @since 1.0.0
     */
    public val extraCursors: ExtraCursors get() = extras.cursors

    /**
     * Whether the newest lines are shown.
     *
     * @since 1.0.0
     */
    public val isAtBottom: Boolean get() = top >= bottom

    /**
     * Returns the line with a number.
     *
     * @param number the number.
     * @return the line, or `null` when it is not shown.
     * @since 1.0.0
     */
    public fun lineAt(number: Long): TerminalLine? = lines.getOrNull((number - top).toInt())

    /**
     * Shows the size and the place, never the text.
     *
     * @return the frame as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalFrame(size=$size, top=$top, bottom=$bottom, isAlternate=$isAlternate)"
}
