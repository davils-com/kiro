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

package com.davils.kiro.gallery.shell

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.sequence
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.overview.ShortcutOverview
import com.davils.kiro.gallery.texts.GalleryTexts

internal val NewWindow: ShortcutAction =
    shortcutAction(id = "gallery.window.new", title = GalleryTexts.menu.newWindow) {
        binding(shortcut("N", KeyModifier.Primary))
        browser(shortcut("F2"))
    }

internal val SwitchTheme: ShortcutAction =
    shortcutAction(id = "gallery.theme.switch", title = GalleryTexts.shortcuts.theme) {
        binding(sequence(shortcut("K", KeyModifier.Primary), shortcut("T")))
    }

internal val ShowShortcuts: ShortcutAction =
    shortcutAction(id = "gallery.shortcuts", title = GalleryTexts.shortcuts.overview) {
        binding(shortcut("F1"))
    }

@Composable
internal fun GalleryShortcuts(appearance: AppearanceState, onNewWindow: () -> Unit) {
    val isSystemDark = isSystemInDarkTheme()
    ShortcutHandler(NewWindow) { onNewWindow() }
    ShortcutHandler(SwitchTheme) {
        val shown = appearance.value.value
        val _ = appearance.showDark(!shown.isDark(isSystemDark))
    }
    ShortcutOverview(ShowShortcuts)
}
