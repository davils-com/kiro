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
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.SystemPalette

/**
 * The color roles of a theme. Every color that a component of Kiro draws comes from one of these roles, directly,
 * through a material of the theme or through the style of the component, so replacing a role recolors every component
 * that uses it.
 *
 * @property surface the colors of the surfaces, from the floor of a window up to what floats above it.
 * @property content the colors of text and icons.
 * @property accent the colors of the most important action and of everything that is selected.
 * @property fill the neutral fills of controls and of highlighted items.
 * @property stroke the colors of borders, separators, fine lines and the focus ring.
 * @property status the colors of the status of a message, an action or a value.
 * @property scrim the color laid over the page behind a modal surface, such as a dialog or a sheet.
 * @property scrimAlpha how opaque [scrim] lies over the page, from `0` to `1`, the same for every modal surface.
 * @property shadow the color of every shadow, which the elevation of the theme fades to its strength.
 * @property knob the color of the knob of a control, such as the thumb of a slider.
 * @property media the color behind a video or a picture that does not fill its frame.
 * @property brand the color of the brand, for marks and logos.
 * @property chart the colors of the series of a chart.
 * @property rating the colors of the stars of a rating.
 * @property terminal the colors of a terminal, or `null` for colors that match the other roles; [TerminalColors.of]
 * returns what is shown.
 * @since 1.0.0
 */
@Immutable
public class Colors(
    public val surface: SurfaceColors,
    public val content: ContentColors,
    public val accent: AccentColors,
    public val fill: FillColors,
    public val stroke: StrokeColors,
    public val status: StatusColors,
    public val scrim: Color,
    public val scrimAlpha: Float,
    public val shadow: Color,
    public val knob: Color,
    public val media: Color,
    public val brand: Color,
    public val chart: ChartColors,
    public val rating: RatingColors,
    public val terminal: TerminalColors? = null,
) {
    /**
     * Returns a copy of this [Colors] with the given values replaced and every other value kept.
     *
     * @param surface the new value of [surface].
     * @param content the new value of [content].
     * @param accent the new value of [accent].
     * @param fill the new value of [fill].
     * @param stroke the new value of [stroke].
     * @param status the new value of [status].
     * @param scrim the new value of [scrim].
     * @param scrimAlpha the new value of [scrimAlpha].
     * @param shadow the new value of [shadow].
     * @param knob the new value of [knob].
     * @param media the new value of [media].
     * @param brand the new value of [brand].
     * @param chart the new value of [chart].
     * @param rating the new value of [rating].
     * @param terminal the new value of [terminal].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        surface: SurfaceColors = this.surface,
        content: ContentColors = this.content,
        accent: AccentColors = this.accent,
        fill: FillColors = this.fill,
        stroke: StrokeColors = this.stroke,
        status: StatusColors = this.status,
        scrim: Color = this.scrim,
        scrimAlpha: Float = this.scrimAlpha,
        shadow: Color = this.shadow,
        knob: Color = this.knob,
        media: Color = this.media,
        brand: Color = this.brand,
        chart: ChartColors = this.chart,
        rating: RatingColors = this.rating,
        terminal: TerminalColors? = this.terminal,
    ): Colors = Colors(
        surface = surface,
        content = content,
        accent = accent,
        fill = fill,
        stroke = stroke,
        status = status,
        scrim = scrim,
        scrimAlpha = scrimAlpha,
        shadow = shadow,
        knob = knob,
        media = media,
        brand = brand,
        chart = chart,
        rating = rating,
        terminal = terminal,
    )

    override fun equals(other: Any?): Boolean = other is Colors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Colors(" +
        "surface=$surface, " +
        "content=$content, " +
        "accent=$accent, " +
        "fill=$fill, " +
        "stroke=$stroke, " +
        "status=$status, " +
        "scrim=$scrim, " +
        "scrimAlpha=$scrimAlpha, " +
        "shadow=$shadow, " +
        "knob=$knob, " +
        "media=$media, " +
        "brand=$brand, " +
        "chart=$chart, " +
        "rating=$rating, " +
        "terminal=${terminal ?: "derived"})"

    private fun values(): List<Any?> = listOf(
        surface,
        content,
        accent,
        fill,
        stroke,
        status,
        scrim,
        scrimAlpha,
        shadow,
        knob,
        media,
        brand,
        chart,
        rating,
        terminal,
    )

    /**
     * The color schemes that ship with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns the light color scheme of Kiro: dark text on bright surfaces of a cool, faintly violet grey with a
         * violet accent.
         *
         * @param contrast how strongly the colors are set apart.
         * @return the light color scheme.
         * @since 1.0.0
         */
        public fun light(contrast: Contrast = Contrast.Standard): Colors = when (contrast) {
            Contrast.Standard -> ColorPresets.light
            Contrast.High -> HighContrastPresets.light
        }

        /**
         * Returns the dark color scheme of Kiro: light text on near black surfaces of a cool, faintly violet grey with
         * a violet accent.
         *
         * @param contrast how strongly the colors are set apart.
         * @return the dark color scheme.
         * @since 1.0.0
         */
        public fun dark(contrast: Contrast = Contrast.Standard): Colors = when (contrast) {
            Contrast.Standard -> ColorPresets.dark
            Contrast.High -> HighContrastPresets.dark
        }

        /**
         * Returns the color scheme of a person who chose the colors of the system themselves. It uses no other color,
         * so a status or a destructive action shows itself by its icon and its text.
         *
         * @param palette the colors of the system.
         * @return the color scheme.
         * @since 1.0.0
         */
        public fun of(palette: SystemPalette): Colors = colorsOf(palette = palette, base = ColorPresets.light)
    }
}
