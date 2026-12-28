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

package com.davils.kiro.ui.core.accessibility

import androidx.compose.runtime.Immutable

private fun isScale(value: Float): Boolean = value.isFinite() && value > 0f

/**
 * What a person asked the system for, so that they can read and use what is on the screen.
 *
 * @property contrast how strongly colors are set apart.
 * @property isMotionReduced whether nothing on the screen should move without need.
 * @property textScale the size of texts as a multiple of their normal size.
 * @property interfaceScale the size of everything, the texts among it, as a multiple of its normal size.
 * @property palette the colors the person chose, or `null` while the colors of the application are fine.
 * @throws IllegalArgumentException if [textScale] or [interfaceScale] is not a positive, finite number.
 * @since 1.0.0
 */
@Immutable
public class AccessibilityPreferences(
    public val contrast: Contrast = Contrast.Standard,
    public val isMotionReduced: Boolean = false,
    public val textScale: Float = 1f,
    public val interfaceScale: Float = 1f,
    public val palette: SystemPalette? = null,
) {
    init {
        require(isScale(textScale)) { "The scale of the texts must be a positive number" }
        require(isScale(interfaceScale)) { "The scale of the interface must be a positive number" }
    }

    /**
     * Returns a copy of this [AccessibilityPreferences] with the given values replaced and every other value kept.
     *
     * @param contrast the new value of [contrast].
     * @param isMotionReduced the new value of [isMotionReduced].
     * @param textScale the new value of [textScale].
     * @param interfaceScale the new value of [interfaceScale].
     * @param palette the new value of [palette].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        contrast: Contrast = this.contrast,
        isMotionReduced: Boolean = this.isMotionReduced,
        textScale: Float = this.textScale,
        interfaceScale: Float = this.interfaceScale,
        palette: SystemPalette? = this.palette,
    ): AccessibilityPreferences = AccessibilityPreferences(
        contrast = contrast,
        isMotionReduced = isMotionReduced,
        textScale = textScale,
        interfaceScale = interfaceScale,
        palette = palette,
    )

    override fun equals(other: Any?): Boolean = other is AccessibilityPreferences && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AccessibilityPreferences(" +
        "contrast=$contrast, " +
        "isMotionReduced=$isMotionReduced, " +
        "textScale=$textScale, " +
        "interfaceScale=$interfaceScale, " +
        "palette=${palette ?: "null"})"

    private fun values(): List<Any?> = listOf(
        contrast,
        isMotionReduced,
        textScale,
        interfaceScale,
        palette,
    )
}
