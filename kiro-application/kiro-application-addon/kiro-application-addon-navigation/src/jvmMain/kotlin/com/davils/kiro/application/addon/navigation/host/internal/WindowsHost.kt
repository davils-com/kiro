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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.widget.internal.FrameWindow
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutHostState
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.menubar.menubarKeys
import com.davils.kiro.ui.components.menubar.rememberMenubarState
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.window.ChromeWindow
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.ChromeWindowStyle
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.titlebar.WindowTitleBarScope
import com.davils.kiro.ui.window.titlebar.titleBarStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class WindowsHost(
    private val router: Router,
    private val platform: DesktopPlatform,
    private val style: ChromeWindowStyle,
    private val title: (WindowHandle, String) -> String,
    private val options: @Composable (WindowHandle) -> WindowOptions,
    private val shortcuts: Set<MenuKey>,
    private val menuBar: MenuBarHost,
    private val leaveDialog: @Composable (LeaveRequest?, LeaveConfirmation) -> Unit,
    private val titleBar: WindowTitleBarScope.(WindowHandle, String) -> Unit,
    private val scope: CoroutineScope,
) {
    @Composable
    fun Window(window: WindowHandle, chrome: ChromeWindowState, most: Int, onFailure: (Throwable) -> WindowRecovery) {
        val state by window.state.collectAsState()
        if (state == WindowState.Closed) return
        val message by window.title.collectAsState()
        val shown = title(window, message.text())
        FocusBridge(windows = router.windows, window = window, chrome = chrome)
        GeometryReport(windows = router.windows, window = window, chrome = chrome)
        val rebuilds = remember(window, most) { WindowRebuilds(most) }
        rebuilds.Rebuilt(onFailure = onFailure) {
            Frame(window = window, chrome = chrome, title = shown)
        }
    }

    @Composable
    private fun focusOptionsOf(window: WindowHandle): WindowOptions {
        val shown = options(window)
        val isWanted = remember(window) { window.part == null || router.windows.focused.value === window }
        return shown.copy(isFocusedOnOpen = shown.isFocusedOnOpen && isWanted)
    }

    @Composable
    private fun Frame(window: WindowHandle, chrome: ChromeWindowState, title: String) {
        val keys = rememberShortcutHostState()
        val menus = rememberMenubarState()
        val bar = titleBarStyle(platform)
        ChromeWindow(
            onCloseRequest = { val _ = scope.launch { val _ = router.windows.close(window) } },
            title = title,
            state = chrome,
            options = focusOptionsOf(window),
            platform = platform,
            style = style,
            titleBar = {
                val keyed = KeyedTitleBar(bar = this, keys = keys, menus = menus, gap = bar.gap)
                if (menuBar.isDrawnIn(window)) keyed.menu { menuBar.Drawn(window, keys = keys, state = menus) }
                keyed.titleBar(window, title)
            },
        ) {
            FrameWindow(platform = platform) {
                WindowContent(
                    router = router,
                    window = window,
                    shell = menuBar.shell,
                    modifier = Modifier.menubarKeys(menus),
                    shortcuts = shortcuts,
                    leaveDialog = leaveDialog,
                    keys = keys,
                )
            }
        }
    }
}
