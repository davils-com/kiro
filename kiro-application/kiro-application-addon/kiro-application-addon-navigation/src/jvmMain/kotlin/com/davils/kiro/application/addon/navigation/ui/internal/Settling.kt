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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences
import kotlinx.coroutines.delay

@Composable
internal fun Settling(look: StartLook, theme: Theme, isKnown: Boolean, content: @Composable () -> Unit) {
    val patience = (look as? StartLook.Settled)?.patience ?: return content()
    var isDue by remember { mutableStateOf(isKnown) }
    LaunchedEffect(isKnown) {
        if (!isKnown) delay(patience)
        isDue = true
    }
    if (isDue) Settled(theme = theme, content = content)
}

@Composable
private fun Settled(theme: Theme, content: @Composable () -> Unit) {
    val current = LocalAccessibilityPreferences.current
    val shown = remember { theme }
    val preferences = remember { current }
    CompositionLocalProvider(LocalAccessibilityPreferences provides preferences) {
        ApplicationThemeProvider(theme = shown, content = content)
    }
}
