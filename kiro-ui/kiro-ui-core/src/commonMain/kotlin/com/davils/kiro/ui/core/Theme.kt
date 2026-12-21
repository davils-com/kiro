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

package com.davils.kiro.ui.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.SystemPalette
import com.davils.kiro.ui.core.color.Colors
import com.davils.kiro.ui.core.elevation.ShadowStrength
import com.davils.kiro.ui.core.elevation.Shadows
import com.davils.kiro.ui.core.focus.FocusRing
import com.davils.kiro.ui.core.motion.Motion
import com.davils.kiro.ui.core.shape.Radii
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.Spacing
import com.davils.kiro.ui.core.style.BorderWidths
import com.davils.kiro.ui.core.style.ComponentStyles
import com.davils.kiro.ui.core.typography.Typography

/**
 * The theme of Kiro: the tokens every component derives its look from, and the styles of the components on top of them.
 * Every value a component draws, from a color down to the duration of a transition, comes from the tokens or from the
 * [components] of the theme, so a theme can change every detail of every component. Provide it to a composition with
 * [ThemeProvider] and read it with [current].
 *
 * @property colors the color roles.
 * @property typography the fonts, the type scale, letter spacing and line heights.
 * @property radii the corner radii.
 * @property spacing the spacing, of which every distance and size is a number of steps.
 * @property borders the widths of borders.
 * @property shadows the elevation, drawn in the shadow color of [colors].
 * @property motion durations, curves and springs of transitions.
 * @property focusRing the focus ring of controls.
 * @property icons how icons are drawn by default.
 * @property components the overrides of the styles of the components.
 * @property isDark whether the theme is dark, which some styles use to pick their tints.
 * @property contrast how strongly the theme sets things apart, which some styles use to draw a solid border or color in
 * place of a tint.
 * @property localeList the languages text is shaped for, or null for the languages of the platform.
 * @property formats the language and the formats of the built-in texts of the components. While its language is the
 * root, a [ThemeProvider] replaces it by the one of the application.
 * @property sizes the measures of the controls, by size and by how tightly they are packed.
 * @since 1.0.0
 */
@Immutable
public class Theme(
    public val colors: Colors,
    public val typography: Typography = Typography(),
    public val radii: Radii = Radii.from(),
    public val spacing: Spacing = Spacing(),
    public val borders: BorderWidths = BorderWidths(),
    public val shadows: Shadows = Shadows.from(color = colors.shadow),
    public val motion: Motion = Motion(),
    public val focusRing: FocusRing = FocusRing(),
    public val icons: IconTokens = IconTokens(),
    public val components: ComponentStyles = ComponentStyles.Default,
    public val isDark: Boolean = false,
    public val contrast: Contrast = Contrast.Standard,
    public val localeList: LocaleList? = null,
    public val formats: Formats = Formats(Language.Root),
    public val sizes: ControlSizes = ControlSizes.from(),
) {
    /**
     * Returns a copy of this [Theme] with the given values replaced and every other value kept.
     *
     * @param colors the new value of [colors].
     * @param typography the new value of [typography].
     * @param radii the new value of [radii].
     * @param spacing the new value of [spacing].
     * @param borders the new value of [borders].
     * @param shadows the new value of [shadows].
     * @param motion the new value of [motion].
     * @param focusRing the new value of [focusRing].
     * @param icons the new value of [icons].
     * @param components the new value of [components].
     * @param isDark the new value of [isDark].
     * @param contrast the new value of [contrast].
     * @param localeList the new value of [localeList].
     * @param formats the new value of [formats].
     * @param sizes the new value of [sizes].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        colors: Colors = this.colors,
        typography: Typography = this.typography,
        radii: Radii = this.radii,
        spacing: Spacing = this.spacing,
        borders: BorderWidths = this.borders,
        shadows: Shadows = this.shadows,
        motion: Motion = this.motion,
        focusRing: FocusRing = this.focusRing,
        icons: IconTokens = this.icons,
        components: ComponentStyles = this.components,
        isDark: Boolean = this.isDark,
        contrast: Contrast = this.contrast,
        localeList: LocaleList? = this.localeList,
        formats: Formats = this.formats,
        sizes: ControlSizes = this.sizes,
    ): Theme = Theme(
        colors = colors,
        typography = typography,
        radii = radii,
        spacing = spacing,
        borders = borders,
        shadows = shadows,
        motion = motion,
        focusRing = focusRing,
        icons = icons,
        components = components,
        isDark = isDark,
        contrast = contrast,
        localeList = localeList,
        formats = formats,
        sizes = sizes,
    )

    override fun equals(other: Any?): Boolean = other is Theme && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Theme(" +
        "colors=$colors, " +
        "typography=$typography, " +
        "radii=$radii, " +
        "spacing=$spacing, " +
        "borders=$borders, " +
        "shadows=$shadows, " +
        "motion=$motion, " +
        "focusRing=$focusRing, " +
        "icons=$icons, " +
        "components=$components, " +
        "isDark=$isDark, " +
        "contrast=$contrast, " +
        "localeList=${localeList ?: "null"}, " +
        "formats=$formats, " +
        "sizes=$sizes)"

    private fun values(): List<Any?> = listOf(
        colors,
        typography,
        radii,
        spacing,
        borders,
        shadows,
        motion,
        focusRing,
        icons,
        components,
        isDark,
        contrast,
        localeList,
        formats,
        sizes,
    )

    /**
     * The themes that ship with Kiro and the theme of the current composition.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The theme of the current composition: the theme of the nearest [ThemeProvider], or the light theme
         * outside of any provider.
         *
         * @since 1.0.0
         */
        public val current: Theme
            @Composable
            @ReadOnlyComposable
            get() = LocalTheme.current

        /**
         * Returns the light theme of Kiro with the given colors.
         *
         * @param colors the colors of the theme.
         * @return the light theme.
         * @since 1.0.0
         */
        public fun light(colors: Colors = Colors.light()): Theme = Theme(colors = colors)

        /**
         * Returns the dark theme of Kiro with the given colors.
         *
         * @param colors the colors of the theme.
         * @return the dark theme.
         * @since 1.0.0
         */
        public fun dark(colors: Colors = Colors.dark()): Theme = Theme(colors = colors, isDark = true)

        /**
         * Returns the theme of Kiro for a person who needs a strong contrast: solid borders in place of shadows, a full
         * focus ring and texts with a contrast of at least 7 to 1.
         *
         * @param isDark whether the theme is dark.
         * @return the theme with the contrast [Contrast.High].
         * @since 1.0.0
         */
        public fun highContrast(isDark: Boolean): Theme {
            val colors = Colors.dark(Contrast.High).takeIf { isDark } ?: Colors.light(Contrast.High)
            return contrasting(colors = colors, isDark = isDark)
        }

        /**
         * Returns the theme of Kiro in the colors a person chose in the system.
         *
         * @param palette the colors of the system.
         * @return the theme with the contrast [Contrast.High].
         * @since 1.0.0
         */
        public fun of(palette: SystemPalette): Theme {
            val isDark = palette.background.luminance() < palette.foreground.luminance()
            return contrasting(colors = Colors.of(palette), isDark = isDark)
        }

        private fun contrasting(colors: Colors, isDark: Boolean): Theme = Theme(
            colors = colors,
            borders = BorderWidths(thin = 2.dp, thick = 3.dp),
            shadows = Shadows.from(color = colors.shadow, strength = ShadowStrength(faint = 0f, soft = 0f, deep = 0f)),
            focusRing = FocusRing(alpha = 1f),
            isDark = isDark,
            contrast = Contrast.High,
        )
    }
}
