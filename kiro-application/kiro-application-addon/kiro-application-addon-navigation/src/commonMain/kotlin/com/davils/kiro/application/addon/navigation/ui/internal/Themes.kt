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

package com.davils.kiro.application.addon.navigation.ui.internal

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences

@Composable
internal fun themeOf(appearance: Appearance): Theme {
    val isDark = appearance.isDark(isSystemInDarkTheme())
    val preferences = LocalAccessibilityPreferences.current
    return remember(isDark, preferences) { themeOf(isDark = isDark, preferences = preferences) }
}

internal fun themeOf(isDark: Boolean, preferences: AccessibilityPreferences): Theme {
    val isStrong = preferences.contrast == Contrast.High
    if (isStrong) return preferences.palette?.let(Theme::of) ?: Theme.highContrast(isDark)
    return Theme.dark().takeIf { isDark } ?: Theme.light()
}

@Composable
internal fun InterfaceConfiguration.themeFor(appearance: Appearance): Theme {
    val theme = theme(appearance)
    val isMotionReduced = LocalAccessibilityPreferences.current.isMotionReduced
    return remember(theme, isMotionReduced) { adapted(theme, isMotionReduced) }
}

internal fun adapted(theme: Theme, isMotionReduced: Boolean): Theme {
    if (!isMotionReduced || theme.motion.isReduced) return theme
    return theme.copy(motion = theme.motion.copy(isReduced = true))
}
