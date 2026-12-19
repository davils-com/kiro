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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun BrowserWindow(
    router: Router,
    shell: Shell,
    modifier: Modifier,
    title: (window: WindowHandle, title: String) -> String,
    shortcuts: Set<MenuKey>,
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit,
    browser: BrowserApi,
    basePath: String,
) {
    val windows by router.windows.windows.collectAsState()
    val focused by router.windows.focused.collectAsState()
    val window = focused ?: windows.firstOrNull() ?: return
    LaunchedEffect(browser) { browser.takeFocus() }
    key(window.id) {
        val message by window.title.collectAsState()
        val shown = title(window, message.text())
        LaunchedEffect(browser, shown) { browser.retitle(shown) }
        LaunchedEffect(browser, basePath) {
            BrowserHistory(links = router.links, window = window, browser = browser, basePath = basePath).run()
        }
        WindowContent(
            router = router,
            window = window,
            shell = shell,
            modifier = modifier,
            shortcuts = shortcuts,
            leaveDialog = leaveDialog,
        )
    }
}
