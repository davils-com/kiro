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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.theme.internal.ThemeLists
import com.davils.kiro.application.addon.navigation.ui.internal.LocalThemes
import com.davils.kiro.application.addon.navigation.ui.internal.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences

/**
 * Returns the theme an application shows without one of its own: the theme the person chose for the light or the dark
 * appearance, or that of Kiro when there is none, and always the strong one while the person asks for a high contrast.
 * An application that changes more than colors starts from it in [InterfaceBuilder.theme]:
 *
 * ```
 * theme { appearance -> appearanceTheme(appearance).copy(radii = Radii.from(base = 4.dp)) }
 * ```
 *
 * It is called inside [InterfaceBuilder.theme]; elsewhere it knows the themes of Kiro alone.
 *
 * @param appearance the appearance of the application.
 * @return the theme.
 * @since 1.0.0
 */
@Composable
public fun appearanceTheme(appearance: Appearance): Theme {
    val isDark = appearance.isDark(isSystemInDarkTheme())
    val preferences = LocalAccessibilityPreferences.current
    val themes = LocalThemes.current
    val chosen = appearance.theme(isDark)
    return remember(isDark, preferences, themes, chosen) {
        val scheme = ThemeLists.schemeOf(themes = themes, id = chosen, isDark = isDark)
        themeOf(isDark = isDark, preferences = preferences, scheme = scheme)
    }
}
