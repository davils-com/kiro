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

package com.davils.kiro.application.addon.navigation.appearance

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast

/**
 * How the user wants an application to look, whatever its theme is.
 *
 * @property mode light, dark or as the system.
 * @property textScale the size of every text in the windows as a multiple of the size the system asks for, within
 *   [TEXT_SCALES].
 * @property interfaceScale the size of everything in the windows, the texts among it, as a multiple of its normal size,
 *   within [INTERFACE_SCALES].
 * @property contrast how strongly the colors are set apart.
 * @property motion how much moves.
 * @property lightTheme the id of the theme for the light appearance, as the catalog of the themes
 * knows it, or `null` for the light one of Kiro.
 * @property darkTheme the id of the theme for the dark appearance, or `null` for the dark one of Kiro.
 * @property areOwnThemesAllowed whether themes of the user count; an administrator can forbid them.
 * @throws IllegalArgumentException if [textScale] lies outside of [TEXT_SCALES] or [interfaceScale] outside of
 *   [INTERFACE_SCALES].
 * @since 1.0.0
 */
@Immutable
public class Appearance(
    public val mode: ColorMode = ColorMode.System,
    public val textScale: Float = 1f,
    public val interfaceScale: Float = 1f,
    public val contrast: ContrastMode = ContrastMode.System,
    public val motion: MotionMode = MotionMode.System,
    public val lightTheme: String? = null,
    public val darkTheme: String? = null,
    public val areOwnThemesAllowed: Boolean = true,
) {
    init {
        require(textScale in TEXT_SCALES) { "The scale of the texts must lie within $TEXT_SCALES" }
        require(interfaceScale in INTERFACE_SCALES) {
            "The scale of the interface must lie within $INTERFACE_SCALES"
        }
    }

    /**
     * Returns a copy of this [Appearance] with the given values replaced and every other value kept.
     *
     * @param mode the new value of [mode].
     * @param textScale the new value of [textScale].
     * @param interfaceScale the new value of [interfaceScale].
     * @param contrast the new value of [contrast].
     * @param motion the new value of [motion].
     * @param lightTheme the new value of [lightTheme].
     * @param darkTheme the new value of [darkTheme].
     * @param areOwnThemesAllowed the new value of [areOwnThemesAllowed].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        mode: ColorMode = this.mode,
        textScale: Float = this.textScale,
        interfaceScale: Float = this.interfaceScale,
        contrast: ContrastMode = this.contrast,
        motion: MotionMode = this.motion,
        lightTheme: String? = this.lightTheme,
        darkTheme: String? = this.darkTheme,
        areOwnThemesAllowed: Boolean = this.areOwnThemesAllowed,
    ): Appearance = Appearance(
        mode = mode,
        textScale = textScale,
        interfaceScale = interfaceScale,
        contrast = contrast,
        motion = motion,
        lightTheme = lightTheme,
        darkTheme = darkTheme,
        areOwnThemesAllowed = areOwnThemesAllowed,
    )

    /**
     * Returns whether the application shows itself dark.
     *
     * @param isSystemDark whether the system does.
     * @return `true` if it is dark.
     * @since 1.0.0
     */
    public fun isDark(isSystemDark: Boolean): Boolean = when (mode) {
        ColorMode.System -> isSystemDark
        ColorMode.Light -> false
        ColorMode.Dark -> true
    }

    /**
     * Returns the id of the theme for one of the two appearances.
     *
     * @param isDark whether the dark appearance shows.
     * @return the id, or `null` for the theme of Kiro.
     * @since 1.0.0
     */
    public fun theme(isDark: Boolean): String? = when (isDark) {
        true -> darkTheme
        false -> lightTheme
    }

    /**
     * Returns what the person gets: what the system asks for, with what this appearance says put over it. The scales
     * are multiplied and kept within [TEXT_SCALES] and [INTERFACE_SCALES].
     *
     * @param system what the person asked the system for.
     * @return the preferences the application follows.
     * @since 1.0.0
     */
    public fun over(system: AccessibilityPreferences): AccessibilityPreferences = AccessibilityPreferences(
        contrast = when (contrast) {
            ContrastMode.System -> system.contrast
            ContrastMode.Standard -> Contrast.Standard
            ContrastMode.High -> Contrast.High
        },
        isMotionReduced = when (motion) {
            MotionMode.System -> system.isMotionReduced
            MotionMode.Reduced -> true
            MotionMode.Full -> false
        },
        textScale = (system.textScale * textScale).coerceIn(TEXT_SCALES),
        interfaceScale = (system.interfaceScale * interfaceScale).coerceIn(INTERFACE_SCALES),
        palette = system.palette.takeIf { contrast != ContrastMode.Standard },
    )

    override fun equals(other: Any?): Boolean = other is Appearance && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Appearance(" +
        "mode=$mode, " +
        "textScale=$textScale, " +
        "interfaceScale=$interfaceScale, " +
        "contrast=$contrast, " +
        "motion=$motion, " +
        "lightTheme=${lightTheme ?: "none"}, " +
        "darkTheme=${darkTheme ?: "none"}, " +
        "areOwnThemesAllowed=$areOwnThemesAllowed)"

    private fun values(): List<Any?> = listOf(
        mode,
        textScale,
        interfaceScale,
        contrast,
        motion,
        lightTheme,
        darkTheme,
        areOwnThemesAllowed,
    )

    /**
     * Holds the bounds.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The scales of the texts an application can be read and used with.
         *
         * @since 1.0.0
         */
        public val TEXT_SCALES: ClosedFloatingPointRange<Float> = 0.5f..3f

        /**
         * The scales of the interface an application can be used with.
         *
         * @since 1.0.0
         */
        public val INTERFACE_SCALES: ClosedFloatingPointRange<Float> = 0.5f..3f
    }
}
