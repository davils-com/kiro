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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.window.ChromeWindowState

@Composable
internal fun FocusBridge(windows: WindowRouter, window: WindowHandle, chrome: ChromeWindowState) {
    LaunchedEffect(windows, window, chrome) {
        if (isAwaited(windows = windows, window = window)) raise(chrome)
        window.focusRequests.collect { _ -> raise(chrome) }
    }
    LaunchedEffect(windows, window, chrome) {
        snapshotFlow { chrome.isFocused }.collect { isFocused -> report(windows = windows, window = window, isFocused) }
    }
}

private fun isAwaited(windows: WindowRouter, window: WindowHandle): Boolean =
    window.part != null && windows.focused.value === window

internal fun raise(chrome: ChromeWindowState) {
    if (!chrome.isFocused) chrome.requestFocus()
}

internal fun report(windows: WindowRouter, window: WindowHandle, isFocused: Boolean) {
    val isNew = isFocused && windows.focused.value !== window
    if (isNew) {
        val _ = windows.focus(window)
    }
}
