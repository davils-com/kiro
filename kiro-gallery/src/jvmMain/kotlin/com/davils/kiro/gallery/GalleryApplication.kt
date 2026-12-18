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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.host.ApplicationMenu
import com.davils.kiro.application.addon.navigation.host.Windows
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.gallery.navigation.MainWindow
import com.davils.kiro.gallery.shell.Appearance
import com.davils.kiro.gallery.shell.GalleryShell
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.menubar.WindowMenubar
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.titlebar.WindowTitle
import com.davils.kiro.ui.window.tray.Tray
import com.davils.kiro.ui.window.tray.TrayIcon
import com.davils.kiro.ui.window.tray.TrayNotification
import com.davils.kiro.ui.window.tray.rememberTrayState
import kotlinx.coroutines.launch

private const val TITLE: String = "Kiro UI"

private val WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 860.dp)

@Composable
internal fun ApplicationScope.GalleryApplication(
    router: Router,
    platform: DesktopPlatform = DesktopPlatform.current(),
) {
    val appearance = remember { Appearance() }
    val scope = rememberCoroutineScope()
    val windows = router.windows
    val quit = { val _ = scope.launch { val _ = windows.closeAll() } }
    val show = { val _ = scope.launch { reveal(windows) } }
    val menus = remember(windows) {
        GalleryMenus(onNewWindow = { val _ = scope.launch { val _ = windows.open(MainWindow) } }, onQuit = quit)
    }
    val shell = remember(windows) { GalleryShell(appearance = appearance, windows = windows) }
    val tray = rememberTrayState()
    val icon = remember { TrayIcon(light = GalleryMark(isDark = false), dark = GalleryMark(isDark = true)) }
    ApplicationThemeProvider(theme = appearance.theme) {
        ApplicationMenu(
            router = router,
            onAbout = { tray.sendNotification(TrayNotification(title = TITLE, message = "The gallery of Kiro.")) },
        )
        Tray(
            icon = icon,
            tooltip = TITLE,
            state = tray,
            onAction = show,
            menu = {
                item(label = "Show $TITLE", onClick = show)
                checkbox(
                    label = "Dark Theme",
                    checked = appearance.isDark,
                    onCheckedChange = { dark -> appearance.isDark = dark },
                )
                separator()
                item(label = "Quit", onClick = quit)
            },
        )
        Windows(
            router = router,
            shell = shell,
            platform = platform,
            title = { _, text -> "$text · $TITLE" },
            state = { _ -> rememberChromeWindowState(window = rememberWindowState(size = WINDOW_SIZE)) },
            titleBar = { window, _ ->
                start {
                    WindowMenubar(platform = platform) {
                        menus.describe(
                            scope = this,
                            onBack = { val _ = scope.launch { val _ = window.pages.back() } },
                            onForward = { val _ = scope.launch { val _ = window.pages.forward() } },
                        )
                    }
                }
                center { WindowTitle(TITLE) }
            },
        )
    }
}

private suspend fun reveal(windows: WindowRouter) {
    val window = windows.focused.value ?: windows.windows.value.firstOrNull()
    if (window == null) {
        val _ = windows.open(MainWindow)
        return
    }
    val _ = windows.focus(window)
}
