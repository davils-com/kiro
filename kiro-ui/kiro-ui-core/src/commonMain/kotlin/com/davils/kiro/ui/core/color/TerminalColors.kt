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

package com.davils.kiro.ui.core.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors of a terminal: its floor, its text, its cursor, its selection and the sixteen ANSI colors.
 *
 * @property background the color of the floor.
 * @property foreground the color of text without a color of its own.
 * @property cursor the color of the cursor.
 * @property cursorText the color of the text under the cursor.
 * @property selection the color behind selected text.
 * @property selectionText the color of selected text.
 * @property ansi the ANSI colors by their numbers, the eight normal ones first and then the eight bright ones.
 * @throws IllegalArgumentException if [ansi] does not hold sixteen colors.
 * @since 1.0.0
 */
@Immutable
public class TerminalColors(
    public val background: Color,
    public val foreground: Color,
    public val cursor: Color,
    public val cursorText: Color,
    public val selection: Color,
    public val selectionText: Color,
    public val ansi: List<Color>,
) {
    init {
        require(ansi.size == TerminalColor.ansi.size) { "A terminal has sixteen ANSI colors" }
    }

    /**
     * Returns a copy of this [TerminalColors] with the given values replaced and every other value kept.
     *
     * @param background the new value of [background].
     * @param foreground the new value of [foreground].
     * @param cursor the new value of [cursor].
     * @param cursorText the new value of [cursorText].
     * @param selection the new value of [selection].
     * @param selectionText the new value of [selectionText].
     * @param ansi the new value of [ansi].
     * @return the copy.
     * @throws IllegalArgumentException if [ansi] does not hold sixteen colors.
     * @since 1.0.0
     */
    public fun copy(
        background: Color = this.background,
        foreground: Color = this.foreground,
        cursor: Color = this.cursor,
        cursorText: Color = this.cursorText,
        selection: Color = this.selection,
        selectionText: Color = this.selectionText,
        ansi: List<Color> = this.ansi,
    ): TerminalColors = TerminalColors(
        background = background,
        foreground = foreground,
        cursor = cursor,
        cursorText = cursorText,
        selection = selection,
        selectionText = selectionText,
        ansi = ansi,
    )

    /**
     * Returns every color by its name.
     *
     * @return the colors, complete and in the order of [TerminalColor].
     * @since 1.0.0
     */
    public fun named(): Map<TerminalColor, Color> {
        val own = mapOf(
            TerminalColor.Background to background,
            TerminalColor.Foreground to foreground,
            TerminalColor.Cursor to cursor,
            TerminalColor.CursorText to cursorText,
            TerminalColor.Selection to selection,
            TerminalColor.SelectionText to selectionText,
        )
        return own + TerminalColor.ansi.zip(ansi)
    }

    /**
     * Returns a copy with single colors replaced.
     *
     * @param colors the new colors by their names; a color that is missing stays as it is.
     * @return the copy.
     * @since 1.0.0
     */
    public fun with(colors: Map<TerminalColor, Color>): TerminalColors {
        val all = named() + colors
        return TerminalColors(
            background = all.getValue(TerminalColor.Background),
            foreground = all.getValue(TerminalColor.Foreground),
            cursor = all.getValue(TerminalColor.Cursor),
            cursorText = all.getValue(TerminalColor.CursorText),
            selection = all.getValue(TerminalColor.Selection),
            selectionText = all.getValue(TerminalColor.SelectionText),
            ansi = TerminalColor.ansi.map(all::getValue),
        )
    }

    override fun equals(other: Any?): Boolean = other is TerminalColors && named() == other.named()

    override fun hashCode(): Int = named().hashCode()

    override fun toString(): String = "TerminalColors(" +
        "background=$background, " +
        "foreground=$foreground, " +
        "cursor=$cursor, " +
        "cursorText=$cursorText, " +
        "selection=$selection, " +
        "selectionText=$selectionText, " +
        "ansi=$ansi)"

    /**
     * Makes the colors of a terminal from a theme.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns the colors of a terminal in a theme: those the theme names itself, and else colors that match its
         * other roles.
         *
         * @param colors the colors of the theme.
         * @return the colors of the terminal.
         * @since 1.0.0
         */
        public fun of(colors: Colors): TerminalColors = colors.terminal ?: matching(colors)
    }
}
