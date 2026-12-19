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

/**
 * How the user wants an application to look, whatever its theme is.
 *
 * @property mode light, dark or as the system.
 * @property textScale the size of every text in the windows as a multiple of the size the system asks for, within
 *   [TEXT_SCALES].
 * @property isMotionReduced whether the components change without movement.
 * @throws IllegalArgumentException if [textScale] lies outside of [TEXT_SCALES].
 * @since 1.0.0
 */
@Immutable
public class Appearance(
    public val mode: ColorMode = ColorMode.System,
    public val textScale: Float = 1f,
    public val isMotionReduced: Boolean = false,
) {
    init {
        require(textScale in TEXT_SCALES) { "The scale of the texts must lie within $TEXT_SCALES" }
    }

    /**
     * Returns a copy of this [Appearance] with the given values replaced and every other value kept.
     *
     * @param mode the new value of [mode].
     * @param textScale the new value of [textScale].
     * @param isMotionReduced the new value of [isMotionReduced].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        mode: ColorMode = this.mode,
        textScale: Float = this.textScale,
        isMotionReduced: Boolean = this.isMotionReduced,
    ): Appearance = Appearance(mode = mode, textScale = textScale, isMotionReduced = isMotionReduced)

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

    override fun equals(other: Any?): Boolean = other is Appearance && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Appearance(mode=$mode, textScale=$textScale, isMotionReduced=$isMotionReduced)"

    private fun values(): List<Any> = listOf(mode, textScale, isMotionReduced)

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
    }
}
