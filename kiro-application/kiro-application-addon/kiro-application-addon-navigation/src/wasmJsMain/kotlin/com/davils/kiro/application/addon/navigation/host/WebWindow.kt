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
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.host.internal.BrowserWindow
import com.davils.kiro.application.addon.navigation.host.internal.WindowBrowser
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.window.WindowHandle

/**
 * Shows the window of [router] in the browser, the focused one or else the first, with its content drawn through
 * [shell], and connects it to the history of the browser.
 *
 * - **Address.** Each page the window shows puts its deep link into the address bar: a new page as a new entry of
 *   the history, a page that replaces the top one, such as a link, in the same entry.
 * - **Back and forward.** The back and forward buttons of the browser go back and forward in the window, through
 *   the leave guards of its entries; when a guard refuses, the address goes back to where it was.
 * - **Start.** The address the application opens with is opened as a link in the window, so that a deep link or a
 *   reload shows the same page; an address that is not a valid link leaves the start page of the window.
 * - **Focus.** When nothing else on the page has the focus, the window takes it, so that its keys work without a
 *   click.
 * - **Title.** The title of the document follows the title of the top page through [title].
 *
 * The application sets [WebWindowPlatform] as the platform of its navigation, with the same [basePath], so that a
 * second window opens as a browser tab. The window takes the whole page only through [modifier].
 *
 * @param router the navigation.
 * @param shell the frame of the window around its pages.
 * @param modifier the modifier of the window.
 * @param basePath the path the application is served under, such as `/console`; empty when it is served at the root.
 * @param title returns the title of the document from the title of the top page.
 * @param shortcuts the keys of the menus whose shortcuts are bound next to those of the kind of the window.
 * @param leaveDialog shows the pending question of the leave confirmation, or `null` while none is.
 * @since 1.0.0
 */
@Composable
public fun WebWindow(
    router: Router,
    shell: Shell,
    modifier: Modifier = Modifier,
    basePath: String = "",
    title: (window: WindowHandle, title: String) -> String = { _, text -> text },
    shortcuts: Set<MenuKey> = emptySet(),
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    },
) {
    BrowserWindow(
        router = router,
        shell = shell,
        modifier = modifier,
        title = title,
        shortcuts = shortcuts,
        leaveDialog = leaveDialog,
        browser = WindowBrowser,
        basePath = basePath,
    )
}
