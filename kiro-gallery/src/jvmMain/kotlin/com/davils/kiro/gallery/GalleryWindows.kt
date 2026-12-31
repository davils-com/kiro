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

package com.davils.kiro.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.desktop.notification.notification
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceBuilder
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.gallery.navigation.GALLERY_TITLE
import com.davils.kiro.gallery.navigation.MainWindow
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.ui.components.menubar.MenubarCollapse
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarVariant
import com.davils.kiro.ui.components.menubar.WindowMenubar
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.titlebar.WindowTitle

private val WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 860.dp)

internal fun DesktopInterfaceBuilder.galleryWindows() {
    name = GALLERY_TITLE
    state { _ -> rememberChromeWindowState(window = rememberWindowState(size = WINDOW_SIZE)) }
    about {
        val desktop = application.host.addons.find(Desktop)
        val about = notification(GALLERY_TITLE) { message(GalleryTexts.about.text) }
        val _ = desktop?.run { notifications.send(about) }
    }
    titleBar { session, window, _ ->
        menu { GalleryMenubar(session = session, window = window) }
        center { WindowTitle(GALLERY_TITLE) }
    }
}

@Composable
private fun FrameWindowScope.GalleryMenubar(session: DesktopSession, window: WindowHandle) {
    val keymap = session.router.keymap
    val revision = keymap?.run { revision.collectAsState().value }
    val menus = remember(session) {
        GalleryMenus(
            onNewWindow = { session.launch { val _ = router.windows.open(MainWindow) } },
            onQuit = session::quit,
            keys = { action -> keymap?.let { found -> shownKeys(keymap = found, action = action) } },
        )
    }
    val formats = LocalFormats.current
    key(revision) {
        WindowMenubar(
            variant = MenubarVariant.Plain,
            options = MenubarOptions(collapse = MenubarCollapse.WhenNarrow),
        ) {
            menus.describe(
                scope = this,
                formats = formats,
                onBack = { session.launch { val _ = window.pages.back() } },
                onForward = { session.launch { val _ = window.pages.forward() } },
            )
        }
    }
}

private fun shownKeys(keymap: Keymap, action: ShortcutAction): String? {
    val bindings = keymap.bindingsOf(action)
    val first = bindings.firstOrNull().takeUnless { keymap.platform.isApple }
    return first?.let { binding -> shortcutText(binding, keymap.platform) }
}
