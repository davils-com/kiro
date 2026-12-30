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

internal fun parentOf(windows: List<OpenWindow>, focused: OpenWindow?, navigation: NavigationKind): OpenWindow? {
    val main = windows.firstOrNull { window -> window.isMain }
    return main.takeIf { navigation == NavigationKind.Restore } ?: focused
}

internal fun companionsOf(window: OpenWindow, windows: List<OpenWindow>): List<OpenWindow> {
    val companions = when (window.kind.closing) {
        WindowClosing.Alone -> listOf(window)
        WindowClosing.Children -> descendantsOf(window = window, windows = windows)
        WindowClosing.All -> windows
    }
    return withParts(windows = companions, open = windows)
}

internal fun withParts(windows: List<OpenWindow>, open: List<OpenWindow>): List<OpenWindow> {
    val hosts = windows.map { window -> window.host }.toSet()
    val parts = open.filter { window -> window is PartWindow && window.host in hosts }
    return (parts + windows).distinct()
}

private fun descendantsOf(window: OpenWindow, windows: List<OpenWindow>): List<OpenWindow> {
    val found = mutableSetOf(window)
    windows.forEach { candidate ->
        val isDescendant = found.any { parent -> parent.id == candidate.parent || parent.id == candidate.owner }
        if (isDescendant) found += candidate
    }
    return found.toList()
}
