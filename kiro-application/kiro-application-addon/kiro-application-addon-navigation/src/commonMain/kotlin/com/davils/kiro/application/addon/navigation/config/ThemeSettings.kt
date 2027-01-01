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

package com.davils.kiro.application.addon.navigation.config

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.color.toHex
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val INVALID_COLORS: String = "must name known colors, each like #b4befe"

/**
 * The configuration `theme` of konfig, version 1: the [ThemeSettings] of one theme in a file of its own, such as
 * `themes/night-meadow.yaml`.
 *
 * @since 1.0.0
 */
public val themeConfiguration: ConfigDefinition<ThemeSettings> = configuration("theme") {
    validation { settings ->
        if (settings.name.length > ColorScheme.MAX_NAME_LENGTH) {
            fail(settings::name, "must have at most ${ColorScheme.MAX_NAME_LENGTH} characters")
        }
        if (!areValid(settings.colors, BaseColor::of)) fail(settings::colors, INVALID_COLORS)
        if (!areValid(settings.roles, ColorRole::of)) fail(settings::roles, INVALID_COLORS)
        if (!areValid(settings.terminal, TerminalColor::of)) fail(settings::terminal, INVALID_COLORS)
    }
}

private fun areValid(colors: Map<String, String>, find: (String) -> Any?): Boolean =
    colors.all { [key, text] -> find(key) != null && hexColor(text) != null }

private fun <K : Any> colorsOf(texts: Map<String, String>, find: (String) -> K?): Map<K, Color> {
    val known = texts.mapNotNull { [key, text] -> find(key)?.to(hexColor(text)) }
    val colors = known.mapNotNull { [key, color] -> color?.let { shown -> key to shown } }
    return colors.toMap()
}

private fun <K : Any> textsOf(colors: Map<K, Color>, name: (K) -> String): Map<String, String> =
    colors.entries.associate { [key, color] -> name(key) to color.toHex() }

/**
 * A theme as a text holds it.
 *
 * ```yaml
 * name: Night meadow
 * mode: dark
 * colors:
 *   background: "#181825"
 *   accent: "#b4befe"
 * roles:
 *   fill.hover: "#313244"
 * terminal:
 *   cursor: "#f5e0dc"
 * ```
 *
 * @property name the name people see; without one the name of the file.
 * @property mode whether it is for the light or the dark appearance.
 * @property colors the colors everything follows from, by the keys of [BaseColor].
 * @property roles single roles, by the paths of [ColorRole].
 * @property terminal the colors of a terminal, by the keys of [TerminalColor].
 * @since 1.0.0
 */
@Serializable
public class ThemeSettings(
    public val name: String = "",
    public val mode: Mode = Mode.Dark,
    public val colors: Map<String, String> = emptyMap(),
    public val roles: Map<String, String> = emptyMap(),
    public val terminal: Map<String, String> = emptyMap(),
) {
    override fun equals(other: Any?): Boolean = other is ThemeSettings && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ThemeSettings(" +
        "name=$name, " +
        "mode=$mode, " +
        "colors=$colors, " +
        "roles=$roles, " +
        "terminal=$terminal)"

    /**
     * Returns the colors of the theme.
     *
     * @param fallback the name of a theme without one.
     * @return the color scheme.
     * @throws IllegalArgumentException if there is no name and [fallback] is blank.
     * @since 1.0.0
     */
    public fun scheme(fallback: String): ColorScheme {
        val shown = name.ifBlank { fallback }
        return ColorScheme(
            name = shown.take(ColorScheme.MAX_NAME_LENGTH),
            isDark = mode == Mode.Dark,
            base = colorsOf(colors, BaseColor::of),
            roles = colorsOf(roles, ColorRole::of),
            terminal = colorsOf(terminal, TerminalColor::of),
        )
    }

    private fun values(): List<Any> = listOf(name, mode, colors, roles, terminal)

    /**
     * The appearance a theme is for.
     *
     * @since 1.0.0
     */
    @Serializable
    public enum class Mode {
        /**
         * The light appearance.
         *
         * @since 1.0.0
         */
        @SerialName("light")
        Light,

        /**
         * The dark appearance.
         *
         * @since 1.0.0
         */
        @SerialName("dark")
        Dark,
    }

    /**
     * Makes the settings of a theme.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns a theme as a text holds it.
         *
         * @param scheme the colors of the theme.
         * @return the settings.
         * @since 1.0.0
         */
        public fun of(scheme: ColorScheme): ThemeSettings = ThemeSettings(
            name = scheme.name,
            mode = Mode.Dark.takeIf { scheme.isDark } ?: Mode.Light,
            colors = textsOf(scheme.base, BaseColor::key),
            roles = textsOf(scheme.roles, ColorRole::path),
            terminal = textsOf(scheme.terminal, TerminalColor::key),
        )
    }
}
