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

@Composable
internal fun themeOf(appearance: Appearance): Theme {
    val isDark = appearance.isDark(isSystemInDarkTheme())
    return remember(isDark) { themeOf(isDark) }
}

internal fun themeOf(isDark: Boolean): Theme {
    if (isDark) return Theme.dark()
    return Theme.light()
}

@Composable
internal fun InterfaceConfiguration.themeFor(appearance: Appearance): Theme {
    val theme = theme(appearance)
    return remember(theme, appearance.isMotionReduced) { adapted(theme, appearance.isMotionReduced) }
}

internal fun adapted(theme: Theme, isMotionReduced: Boolean): Theme {
    if (!isMotionReduced || theme.motion.isReduced) return theme
    return theme.copy(motion = theme.motion.copy(isReduced = true))
}
