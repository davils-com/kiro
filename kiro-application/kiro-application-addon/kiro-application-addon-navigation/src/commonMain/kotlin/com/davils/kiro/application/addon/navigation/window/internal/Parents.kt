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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.window.WindowClosing

internal fun parentOf(
    windows: List<WindowHandleImpl>,
    focused: WindowHandleImpl?,
    navigation: NavigationKind,
): WindowHandleImpl? {
    val main = windows.firstOrNull { window -> window.isMain }
    return main.takeIf { navigation == NavigationKind.Restore } ?: focused
}

internal fun companionsOf(window: WindowHandleImpl, windows: List<WindowHandleImpl>): List<WindowHandleImpl> =
    when (window.kind.closing) {
        WindowClosing.Alone -> emptyList()
        WindowClosing.Children -> descendantsOf(window = window, windows = windows)
        WindowClosing.All -> windows
    }

private fun descendantsOf(window: WindowHandleImpl, windows: List<WindowHandleImpl>): List<WindowHandleImpl> {
    val found = mutableSetOf(window)
    windows.forEach { candidate -> if (found.any { parent -> parent.id == candidate.parent }) found += candidate }
    return found.toList()
}
