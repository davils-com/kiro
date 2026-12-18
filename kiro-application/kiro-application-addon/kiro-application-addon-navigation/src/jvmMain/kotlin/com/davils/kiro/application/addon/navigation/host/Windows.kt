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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.window.ApplicationScope
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.host.internal.WindowsHost
import com.davils.kiro.application.addon.navigation.host.internal.isLastClosed
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.ChromeWindow
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.ChromeWindowStyle
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.chromeWindowStyle
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.titlebar.WindowTitle
import com.davils.kiro.ui.window.titlebar.WindowTitleBarScope

/**
 * Shows every window of [router] on the desktop: one [ChromeWindow] per handle of its window router, as long as the
 * handle is open, with the content of the window drawn through [shell].
 *
 * - **Title.** The title of a window follows the title of its top page through [title].
 * - **Close.** Closing a window asks the router, which asks the leave guards of its entries, shows the leave dialog
 *   in the window when a guard wants a confirmation, and keeps the window open when one refuses.
 * - **Focus.** A focus request of the router brings its window to the front; when the user brings a window to the
 *   front, the router learns that it has the focus. A window that has the focus already ignores the request that
 *   the router makes when it learns of the focus, so the two never call each other in a loop.
 * - **Menus.** A `MenuBar` in the shell goes into the menu bar of the window, and on macOS into the menu bar of the
 *   system, without anything to wire.
 * - **Last window.** When the last window closes and its kind exits on the last window, [onLastClosed] runs, which
 *   ends the application by default. The navigation stops its host in the same moment; an application that stops the
 *   host itself calls `application(exitProcessOnExit = false)` and stops the host after it returns.
 *
 * Quitting through the system and the links the system opens are wired by [ApplicationMenu]. The layout of a window,
 * its position and size, is not part of a navigation snapshot: an application that keeps it gives each window its
 * state through [state] and reads [ChromeWindowState.layout] where it saves it.
 *
 * @param router the navigation.
 * @param shell the frame of every window around its pages.
 * @param platform the operating system whose windows the windows resemble.
 * @param style the style of the frame of every window.
 * @param title returns the title of a window from the title of its top page.
 * @param options returns the icon, the visibility and the keyboard handlers of a window.
 * @param state returns the state of a window, its position, size, placement and focus, when it first shows.
 * @param shortcuts the keys of the menus whose shortcuts are bound in every window, next to those of its kind.
 * @param onLastClosed called when the last window closed and its kind follows [LastWindowPolicy.Exit].
 * @param leaveDialog shows the pending question of the leave confirmation of a window, or `null` while none is.
 * @param titleBar fills the slots of the title bar of a window with its title, the [WindowTitle] in the center by
 *   default.
 * @since 1.0.0
 */
@Composable
public fun ApplicationScope.Windows(
    router: Router,
    shell: Shell,
    platform: DesktopPlatform = DesktopPlatform.current(),
    style: ChromeWindowStyle = chromeWindowStyle(platform),
    title: (window: WindowHandle, title: String) -> String = { _, text -> text },
    options: (window: WindowHandle) -> WindowOptions = { _ -> WindowOptions() },
    state: @Composable (window: WindowHandle) -> ChromeWindowState = { _ -> rememberChromeWindowState() },
    shortcuts: Set<MenuKey> = emptySet(),
    onLastClosed: () -> Unit = ::exitApplication,
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    },
    titleBar: WindowTitleBarScope.(window: WindowHandle, title: String) -> Unit = { _, text ->
        center { WindowTitle(text) }
    },
) {
    val scope = rememberCoroutineScope()
    val windows by router.windows.windows.collectAsState()
    val lastClosed by rememberUpdatedState(onLastClosed)
    LaunchedEffect(router) {
        var previous = router.windows.windows.value
        router.windows.windows.collect { current ->
            if (isLastClosed(previous = previous, current = current)) lastClosed()
            previous = current
        }
    }
    val host = WindowsHost(
        router = router,
        shell = shell,
        platform = platform,
        style = style,
        title = title,
        options = options,
        shortcuts = shortcuts,
        leaveDialog = leaveDialog,
        titleBar = titleBar,
        scope = scope,
    )
    windows.forEach { window -> key(window.id) { host.Window(window = window, chrome = state(window)) } }
}
