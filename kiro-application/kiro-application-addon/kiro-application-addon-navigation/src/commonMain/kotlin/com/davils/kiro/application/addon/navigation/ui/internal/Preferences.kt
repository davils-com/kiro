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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.theme.internal.ThemeShelf
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

private const val LOGGER: String = "kiro.navigation"

private fun Logger.unknown() {
    val _ = isolated {
        child(LOGGER).log(LogLevel.Info) { "The system does not tell its preferences for contrast, motion and texts" }
    }
}

private fun answersOf(source: PreferenceSource, logger: Logger): Flow<Answer> {
    val answers = source.watch().map(::Answer)
    return answers.onEach { answer -> if (answer.preferences == null) logger.unknown() }
}

internal expect fun systemPreferences(): PreferenceSource

@Composable
internal fun InterfaceConfiguration.Preferred(
    appearance: Appearance,
    themes: ThemeShelf,
    logger: Logger,
    content: @Composable (theme: Theme, isAnswered: Boolean) -> Unit,
) {
    val watched = remember(preferences) { answersOf(preferences, logger) }
    val answer by watched.collectAsState(initial = null)
    val found = appearance.over(answer?.preferences ?: AccessibilityPreferences())
    CompositionLocalProvider(
        LocalAccessibilityPreferences provides found,
        LocalThemes provides themes.shown(appearance),
    ) {
        content(themeFor(appearance), answer != null)
    }
}
