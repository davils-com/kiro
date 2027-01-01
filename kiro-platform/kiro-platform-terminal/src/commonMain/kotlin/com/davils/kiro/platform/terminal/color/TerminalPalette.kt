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

package com.davils.kiro.platform.terminal.color

import com.davils.kiro.platform.terminal.color.internal.ColorTable

private const val ANSI: Int = 16

private const val INDEXES: Int = 256

/**
 * The colors a terminal shows and tells a program that asks for them, each as `0xRRGGBB`.
 *
 * @property foreground the color of plain text.
 * @property background the color behind it.
 * @property cursor the color of the cursor.
 * @property selection the color behind selected text.
 * @property selectionText the color of selected text.
 * @property ansi the sixteen named colors.
 * @property isDark whether the background is dark, which programs ask for as well.
 * @constructor Describes the colors.
 * @throws IllegalArgumentException if there are not sixteen named colors.
 * @since 1.0.0
 */
public class TerminalPalette(
    public val foreground: Int,
    public val background: Int,
    public val cursor: Int,
    public val selection: Int,
    public val selectionText: Int,
    public val ansi: List<Int>,
    public val isDark: Boolean,
) {
    init {
        require(ansi.size == ANSI) { "A terminal has sixteen named colors" }
    }

    /**
     * Returns one of the 256 colors, of which the first sixteen are the named ones.
     *
     * @param index the place, from 0 to 255.
     * @return the color as `0xRRGGBB`.
     * @throws IllegalArgumentException if there is no such place.
     * @since 1.0.0
     */
    public fun indexed(index: Int): Int {
        require(index in 0 until INDEXES) { "A terminal has 256 colors" }
        return ColorTable.indexed(index, ansi)
    }

    /**
     * Compares all colors.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is TerminalPalette && values() == other.values()

    /**
     * Returns the hash of all colors.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows whether it is dark.
     *
     * @return the colors as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalPalette(isDark=$isDark)"

    private fun values(): List<Any> = listOf(foreground, background, cursor, selection, selectionText, ansi, isDark)

    /**
     * Holds the colors a terminal has when nobody names any.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Light text on a dark ground.
         *
         * @since 1.0.0
         */
        public val Dark: TerminalPalette = TerminalPalette(
            foreground = 0xD4D4D8,
            background = 0x18181B,
            cursor = 0xFAFAFA,
            selection = 0x3F3F46,
            selectionText = 0xFAFAFA,
            ansi = listOf(
                0x27272A, 0xF87171, 0x4ADE80, 0xFACC15, 0x60A5FA, 0xC084FC, 0x22D3EE, 0xD4D4D8,
                0x71717A, 0xFCA5A5, 0x86EFAC, 0xFDE047, 0x93C5FD, 0xD8B4FE, 0x67E8F9, 0xFAFAFA,
            ),
            isDark = true,
        )
    }
}
