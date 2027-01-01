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

package com.davils.kiro.application.addon.navigation.host.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.screen.ScreenApi

internal class ChildPlaces(private val screens: ScreenApi) {
    private val chromes: MutableMap<WindowId, ChromeWindowState> = mutableMapOf()

    @Composable
    fun placed(window: WindowHandle, chrome: ChromeWindowState, isRestored: Boolean): ChromeWindowState {
        DisposableEffect(window) {
            onDispose { val _ = chromes.remove(window.id) }
        }
        return remember(window, chrome) {
            chromes[window.id] = chrome
            if (!isRestored) resize(window = window, chrome = chrome)
            if (!isRestored) place(window = window, chrome = chrome)
            chrome
        }
    }

    private fun resize(window: WindowHandle, chrome: ChromeWindowState) {
        val geometry = window.geometry.value?.takeIf { window.isSizeOnly } ?: return
        chrome.resizeTo(
            layout = layoutOf(geometry),
            screens = screens.screens(),
            isFitted = window.kind.isFitted,
            parent = window.parent?.let(chromes::get),
        )
    }

    private fun place(window: WindowHandle, chrome: ChromeWindowState) {
        val parent = window.parent?.let(chromes::get) ?: return
        chrome.centerOver(parent = parent, screens = screens.screens())
    }
}
