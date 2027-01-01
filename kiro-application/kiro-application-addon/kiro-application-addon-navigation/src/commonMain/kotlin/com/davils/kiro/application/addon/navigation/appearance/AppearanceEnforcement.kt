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
 * Which values of an [Appearance] an administrator enforces, so that a control for one is shown disabled.
 *
 * @property isModeEnforced whether light and dark are enforced.
 * @property isTextScaleEnforced whether the scale of the texts is enforced.
 * @property isInterfaceScaleEnforced whether the scale of the interface is enforced.
 * @property isContrastEnforced whether the contrast is enforced.
 * @property isMotionEnforced whether the motion is enforced.
 * @property isLightThemeEnforced whether the administrator decides about [Appearance.lightTheme].
 * @property isDarkThemeEnforced whether the administrator decides about [Appearance.darkTheme].
 * @since 1.0.0
 */
@Immutable
public class AppearanceEnforcement(
    public val isModeEnforced: Boolean = false,
    public val isTextScaleEnforced: Boolean = false,
    public val isInterfaceScaleEnforced: Boolean = false,
    public val isContrastEnforced: Boolean = false,
    public val isMotionEnforced: Boolean = false,
    public val isLightThemeEnforced: Boolean = false,
    public val isDarkThemeEnforced: Boolean = false,
) {
    override fun equals(other: Any?): Boolean = other is AppearanceEnforcement && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AppearanceEnforcement(" +
        "isModeEnforced=$isModeEnforced, " +
        "isTextScaleEnforced=$isTextScaleEnforced, " +
        "isInterfaceScaleEnforced=$isInterfaceScaleEnforced, " +
        "isContrastEnforced=$isContrastEnforced, " +
        "isMotionEnforced=$isMotionEnforced, " +
        "isLightThemeEnforced=$isLightThemeEnforced, " +
        "isDarkThemeEnforced=$isDarkThemeEnforced)"

    private fun values(): List<Boolean> = listOf(
        isModeEnforced,
        isTextScaleEnforced,
        isInterfaceScaleEnforced,
        isContrastEnforced,
        isMotionEnforced,
        isLightThemeEnforced,
        isDarkThemeEnforced,
    )
}
