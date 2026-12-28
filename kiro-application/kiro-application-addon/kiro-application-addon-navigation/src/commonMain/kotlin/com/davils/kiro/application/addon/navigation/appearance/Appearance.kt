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
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        mode: ColorMode = this.mode,
        textScale: Float = this.textScale,
        interfaceScale: Float = this.interfaceScale,
        contrast: ContrastMode = this.contrast,
        motion: MotionMode = this.motion,
    ): Appearance = Appearance(
        mode = mode,
        textScale = textScale,
        interfaceScale = interfaceScale,
        contrast = contrast,
        motion = motion,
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
        "motion=$motion)"

    private fun values(): List<Any> = listOf(mode, textScale, interfaceScale, contrast, motion)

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
