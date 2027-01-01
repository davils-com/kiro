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

/**
 * One of the colors of [TerminalColors], so that a theme can name and replace a single one.
 *
 * @property key the name of the color in a file, such as `brightRed`.
 * @since 1.0.0
 */
public enum class TerminalColor(public val key: String) {
    /**
     * The color of the floor of a terminal.
     *
     * @since 1.0.0
     */
    Background("background"),

    /**
     * The color of its text.
     *
     * @since 1.0.0
     */
    Foreground("foreground"),

    /**
     * The color of its cursor.
     *
     * @since 1.0.0
     */
    Cursor("cursor"),

    /**
     * The color of the text under its cursor.
     *
     * @since 1.0.0
     */
    CursorText("cursorText"),

    /**
     * The color of what is selected in it.
     *
     * @since 1.0.0
     */
    Selection("selection"),

    /**
     * The color of the selected text.
     *
     * @since 1.0.0
     */
    SelectionText("selectionText"),

    /**
     * The ANSI color black.
     *
     * @since 1.0.0
     */
    Black("black"),

    /**
     * The ANSI color red.
     *
     * @since 1.0.0
     */
    Red("red"),

    /**
     * The ANSI color green.
     *
     * @since 1.0.0
     */
    Green("green"),

    /**
     * The ANSI color yellow.
     *
     * @since 1.0.0
     */
    Yellow("yellow"),

    /**
     * The ANSI color blue.
     *
     * @since 1.0.0
     */
    Blue("blue"),

    /**
     * The ANSI color magenta.
     *
     * @since 1.0.0
     */
    Magenta("magenta"),

    /**
     * The ANSI color cyan.
     *
     * @since 1.0.0
     */
    Cyan("cyan"),

    /**
     * The ANSI color white.
     *
     * @since 1.0.0
     */
    White("white"),

    /**
     * The bright ANSI color black.
     *
     * @since 1.0.0
     */
    BrightBlack("brightBlack"),

    /**
     * The bright ANSI color red.
     *
     * @since 1.0.0
     */
    BrightRed("brightRed"),

    /**
     * The bright ANSI color green.
     *
     * @since 1.0.0
     */
    BrightGreen("brightGreen"),

    /**
     * The bright ANSI color yellow.
     *
     * @since 1.0.0
     */
    BrightYellow("brightYellow"),

    /**
     * The bright ANSI color blue.
     *
     * @since 1.0.0
     */
    BrightBlue("brightBlue"),

    /**
     * The bright ANSI color magenta.
     *
     * @since 1.0.0
     */
    BrightMagenta("brightMagenta"),

    /**
     * The bright ANSI color cyan.
     *
     * @since 1.0.0
     */
    BrightCyan("brightCyan"),

    /**
     * The bright ANSI color white.
     *
     * @since 1.0.0
     */
    BrightWhite("brightWhite"),
    ;

    /**
     * Finds a color of a terminal by its name in a file.
     *
     * @since 1.0.0
     */
    public companion object {
        private val keys: Map<String, TerminalColor> = entries.associateBy(TerminalColor::key)

        /**
         * The sixteen ANSI colors by their numbers, the eight normal ones first.
         *
         * @since 1.0.0
         */
        public val ansi: List<TerminalColor> = entries.drop(Black.ordinal)

        /**
         * Returns the color of a name.
         *
         * @param key the name of the color, such as `brightRed`.
         * @return the color, or `null` when none has this name.
         * @since 1.0.0
         */
        public fun of(key: String): TerminalColor? = keys[key]
    }
}
