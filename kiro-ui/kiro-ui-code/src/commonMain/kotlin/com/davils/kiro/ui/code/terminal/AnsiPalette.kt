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

package com.davils.kiro.ui.code.terminal

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

private const val COLORS: Int = 16

/**
 * The sixteen colors of the ANSI escape codes, as a [Terminal] shows them: black, red, green, yellow, blue, magenta,
 * cyan and white, then their bright forms, each by its number.
 *
 * @property colors the colors of text, sixteen of them, by the numbers of the ANSI colors.
 * @property backgrounds the colors behind text, sixteen of them, by the numbers of the ANSI colors.
 * @throws IllegalArgumentException if either list does not hold sixteen colors.
 * @since 1.0.0
 */
@Immutable
public class AnsiPalette(
    public val colors: List<Color>,
    public val backgrounds: List<Color>,
) {
    init {
        require(colors.size == COLORS) { "An ANSI palette needs $COLORS colors of text, not ${colors.size}." }
        require(backgrounds.size == COLORS) {
            "An ANSI palette needs $COLORS colors behind text, not ${backgrounds.size}."
        }
    }

    /**
     * Returns a copy of this [AnsiPalette] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(colors: List<Color> = this.colors, backgrounds: List<Color> = this.backgrounds): AnsiPalette =
        AnsiPalette(colors = colors, backgrounds = backgrounds)

    override fun equals(other: Any?): Boolean = other is AnsiPalette && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnsiPalette(" +
        "colors=$colors, " +
        "backgrounds=$backgrounds)"

    private fun values(): List<Any?> = listOf(
        colors,
        backgrounds,
    )
}
