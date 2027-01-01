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

package com.davils.kiro.ui.core.scheme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.Colors
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.color.roles
import com.davils.kiro.ui.core.color.with

/**
 * A theme of its own, described by a few colors: every role that is not named follows from the [base] colors, and a
 * base color that is not named is that of Kiro. A scheme that names nothing looks like [Theme.light] or [Theme.dark].
 *
 * Derived text and borders keep a readable contrast. A color that is named is taken as it is, and [weaknesses] tells
 * where that is hard to read.
 *
 * ```
 * val mocha = ColorScheme(
 *     name = "Mocha",
 *     isDark = true,
 *     base = mapOf(BaseColor.Background to Color(0xFF181825), BaseColor.Accent to Color(0xFFB4BEFE)),
 * )
 * ```
 *
 * @property name the name people see, not blank and at most [MAX_NAME_LENGTH] characters long.
 * @property isDark whether the scheme is for the dark appearance.
 * @property base the base colors the scheme names.
 * @property roles the roles the scheme names itself, above what follows from [base].
 * @property terminal the colors of a terminal the scheme names.
 * @throws IllegalArgumentException if [name] is blank or too long.
 * @since 1.0.0
 */
@Immutable
public class ColorScheme(
    public val name: String,
    public val isDark: Boolean,
    public val base: Map<BaseColor, Color> = emptyMap(),
    public val roles: Map<ColorRole, Color> = emptyMap(),
    public val terminal: Map<TerminalColor, Color> = emptyMap(),
) {
    init {
        require(isNameValid(name)) { "The name of a color scheme is blank or too long" }
    }

    /**
     * Every color of a theme with this scheme.
     *
     * @since 1.0.0
     */
    public val colors: Colors by lazy { colorsOf() }

    private val preset: Colors get() = Colors.dark().takeIf { isDark } ?: Colors.light()

    /**
     * Returns a base color as the scheme shows it.
     *
     * @param color the base color.
     * @return the color the scheme names, or that of Kiro.
     * @since 1.0.0
     */
    public fun colorOf(color: BaseColor): Color = base[color] ?: preset.roles().getValue(color.role)

    /**
     * Returns the same scheme with every base color named, such as for a file somebody goes on editing.
     *
     * @return the scheme, which looks the same.
     * @since 1.0.0
     */
    public fun complete(): ColorScheme = copy(base = BaseColor.entries.associateWith(::colorOf))

    /**
     * Returns the theme with these colors.
     *
     * @return the theme, which differs from [Theme.light] or [Theme.dark] in its colors alone.
     * @since 1.0.0
     */
    public fun theme(): Theme = Theme(colors = colors, isDark = isDark)

    /**
     * Returns what is hard to read with this scheme.
     *
     * @return the pairs of roles whose contrast is too weak, or an empty list.
     * @since 1.0.0
     */
    public fun weaknesses(): List<WeakContrast<ColorRole>> = weaknessesOf(colors)

    /**
     * Returns what is hard to read in a terminal with this scheme. Black and white are left out, since one of them
     * always comes close to the background.
     *
     * @return the pairs of colors whose contrast is too weak, or an empty list.
     * @since 1.0.0
     */
    public fun terminalWeaknesses(): List<WeakContrast<TerminalColor>> = terminalWeaknessesOf(colors)

    /**
     * Returns a copy of this [ColorScheme] with the given values replaced and every other value kept.
     *
     * @param name the new value of [name].
     * @param isDark the new value of [isDark].
     * @param base the new value of [base].
     * @param roles the new value of [roles].
     * @param terminal the new value of [terminal].
     * @return the copy.
     * @throws IllegalArgumentException if [name] is blank or too long.
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        isDark: Boolean = this.isDark,
        base: Map<BaseColor, Color> = this.base,
        roles: Map<ColorRole, Color> = this.roles,
        terminal: Map<TerminalColor, Color> = this.terminal,
    ): ColorScheme = ColorScheme(
        name = name,
        isDark = isDark,
        base = base,
        roles = roles,
        terminal = terminal,
    )

    override fun equals(other: Any?): Boolean = other is ColorScheme && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ColorScheme(" +
        "name=$name, " +
        "isDark=$isDark, " +
        "base=$base, " +
        "roles=$roles, " +
        "terminal=$terminal)"

    private fun values(): List<Any> = listOf(name, isDark, base, roles, terminal)

    private fun colorsOf(): Colors {
        val derived = Derivation(preset = preset, isDark = isDark).colorsOf(::colorOf)
        val shown = derived.with(roles)
        if (terminal.isEmpty()) return shown
        val matching = TerminalColors.of(shown)
        return shown.copy(terminal = matching.with(terminal))
    }

    /**
     * The limits of a color scheme.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * How many characters a name may have.
         *
         * @since 1.0.0
         */
        public const val MAX_NAME_LENGTH: Int = 60

        /**
         * Returns whether a scheme can have a name.
         *
         * @param name the name.
         * @return whether it is not blank and not too long.
         * @since 1.0.0
         */
        public fun isNameValid(name: String): Boolean = name.isNotBlank() && name.length <= MAX_NAME_LENGTH
    }
}
