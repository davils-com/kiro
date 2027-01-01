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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.ApplicationScope
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.host.internal.ChildPlaces
import com.davils.kiro.application.addon.navigation.host.internal.MOST_REBUILDS
import com.davils.kiro.application.addon.navigation.host.internal.MenuBarHost
import com.davils.kiro.application.addon.navigation.host.internal.WindowsHost
import com.davils.kiro.application.addon.navigation.host.internal.isLastClosed
import com.davils.kiro.application.addon.navigation.host.internal.restoredStateOf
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
import com.davils.kiro.ui.window.screen.ScreenApi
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
 * - **Geometry.** Where the user moves, resizes, maximizes or restores a window is reported to the router, so that a
 *   snapshot keeps it. A window restored from a snapshot opens where it was, moved onto the primary screen of
 *   [screens] when the screen it was on is gone or less than [minimumVisible] of it would show; any other window
 *   opens with the state of [state], in the middle of the screen if that names no position. One whose kind keeps only
 *   the size opens with that size and the position of [state].
 * - **Children.** A window with a [WindowHandle.parent] opens in the middle of it, whatever position [state] names, on
 *   the screen of its parent. The `origin` and the `memory` of its kind decide whether it has a parent and whether a
 *   snapshot keeps where it was; a window restored to a kept place opens there instead.
 * - **Popped-out views.** A window that a view of a workspace was moved to opens where it was dropped or was before,
 *   moved onto its screen as far as it takes, and in the middle of the window it belongs to when its screen is gone. It
 *   takes the keyboard only when the user opened it, never when it comes back with the workspace.
 * - **Last window.** When the last window closes and its kind exits on the last window, [onLastClosed] runs, which
 *   ends the application by default. The navigation stops its host in the same moment; an application that stops the
 *   host itself calls `application(exitProcessOnExit = false)` and stops the host after it returns.
 *
 * Quitting through the system and the links the system opens are wired by [ApplicationMenu].
 *
 * @param router the navigation.
 * @param shell the frame of every window around its pages.
 * @param platform the operating system whose windows the windows resemble.
 * @param style the style of the frame of every window.
 * @param title returns the title of a window from the title of its top page.
 * @param options returns the icon, the visibility and the keyboard handlers of a window.
 * @param state returns the state of a window, its position, size, placement and focus, when it first shows without
 *   a geometry, as a window does that was not restored from a snapshot.
 * @param screens the screens a restored window and a child are kept on.
 * @param minimumVisible the size of a restored window that must lie on a screen for it to open where it was; the
 *   minimum size of [style] by default.
 * @param menuBar the menu bar of the windows, or `null` for none.
 * @param shortcuts the keys of the menus whose shortcuts are bound in every window, next to those of its kind.
 * @param onLastClosed called when the last window closed and its kind follows [LastWindowPolicy.Exit].
 * @param leaveDialog shows the pending question of the leave confirmation of a window, or `null` while none is.
 * @param titleBar fills the slots of the title bar of a window with its title, the [WindowTitle] in the center by
 *   default.
 * @param rebuilds how often a window whose content failed is built anew within ten seconds, `0` or more; a window that
 *   fails once more ends as with [WindowRecovery.Fail].
 * @param onFailure called on the thread of the interface when the content of a window failed; says whether the window
 *   is built anew. What it throws counts as [WindowRecovery.Fail].
 * @since 1.0.0
 */
@Composable
public fun ApplicationScope.Windows(
    router: Router,
    shell: Shell,
    platform: DesktopPlatform = DesktopPlatform.current(),
    style: ChromeWindowStyle = chromeWindowStyle(platform),
    title: (window: WindowHandle, title: String) -> String = { _, text -> text },
    options: @Composable (window: WindowHandle) -> WindowOptions = { _ -> WindowOptions() },
    state: @Composable (window: WindowHandle) -> ChromeWindowState = { _ -> rememberChromeWindowState() },
    screens: ScreenApi = ScreenApi.System,
    minimumVisible: DpSize = style.minimumSize,
    menuBar: WindowMenuBar? = null,
    shortcuts: Set<MenuKey> = emptySet(),
    onLastClosed: () -> Unit = ::exitApplication,
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    },
    titleBar: WindowTitleBarScope.(window: WindowHandle, title: String) -> Unit = { _, text ->
        center { WindowTitle(text) }
    },
    rebuilds: Int = MOST_REBUILDS,
    onFailure: (window: WindowHandle, failure: Throwable) -> WindowRecovery = { _, _ -> WindowRecovery.Fail },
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
    val menus = remember(menuBar, router, shell, platform) {
        MenuBarHost(bar = menuBar, router = router, shell = shell, platform = platform)
    }
    val host = WindowsHost(
        router = router,
        platform = platform,
        style = style,
        title = title,
        options = options,
        shortcuts = shortcuts + setOfNotNull(menuBar?.key),
        menuBar = menus,
        leaveDialog = leaveDialog,
        titleBar = titleBar,
        scope = scope,
    )
    val places = remember(screens) { ChildPlaces(screens) }
    windows.forEach { window ->
        key(window.id) {
            val restored = restoredStateOf(window = window, screens = screens, minimumVisible = minimumVisible)
            val chrome = places.placed(
                window = window,
                chrome = restored ?: state(window),
                isRestored = restored != null,
            )
            host.Window(window = window, chrome = chrome, most = rebuilds) { failure -> onFailure(window, failure) }
        }
    }
}
