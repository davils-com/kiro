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

package com.davils.kiro.application.addon.navigation.ui.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.ApplicationScope
import com.davils.kiro.application.addon.instance.InstanceState
import com.davils.kiro.application.addon.navigation.host.Windows
import com.davils.kiro.application.addon.navigation.host.internal.linkTextOf
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.application.ApplicationMenu
import com.davils.kiro.ui.window.application.QuitRequest
import com.davils.kiro.ui.window.chromeWindowStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.net.URI

internal class DesktopWindows(
    private val session: DesktopSessionImpl,
    private val instance: () -> InstanceState?,
    private val configuration: InterfaceConfiguration,
    private val desktop: DesktopInterfaceConfiguration,
    private val progress: WindowProgress,
    private val isRevealed: Boolean,
    private val onQuitRequest: (QuitRequest) -> Unit,
) {
    @Composable
    fun ApplicationScope.Content() {
        Menu()
        val router = session.router
        val shell = remember(router) {
            ReportingShell(shell = configuration.shell(router), progress = progress)
        }
        val frame = desktop.frame
        val style = frame.style?.invoke() ?: chromeWindowStyle(desktop.platform)
        val titleBar = frame.titleBar
        Windows(
            router = router,
            shell = shell,
            platform = desktop.platform,
            style = style,
            title = configuration.title,
            options = { window -> optionsOf(window) },
            state = frame.state,
            screens = frame.screens,
            minimumVisible = frame.minimumVisible ?: style.minimumSize,
            menuBar = frame.menuBar,
            shortcuts = configuration.shortcuts,
            onLastClosed = {},
            leaveDialog = configuration.leaveDialog,
            titleBar = { window, title -> titleBar(session, window, title) },
            rebuilds = frame.rebuilds,
            onFailure = frame.onFailure,
        )
    }

    @Composable
    private fun optionsOf(window: WindowHandle): WindowOptions {
        val options = desktop.frame.options(window)
        return options.copy(isVisible = options.isVisible && isRevealed)
    }

    @Composable
    private fun ApplicationScope.Menu() {
        val scope = rememberCoroutineScope()
        val actions = desktop.actions
        ApplicationMenu(
            onQuitRequest = { request -> quit(scope, request) },
            onAbout = actions.about?.let { action -> { session.call(name = "about", action = action) } },
            onSettings = actions.settings?.let { action -> { session.call(name = "settings", action = action) } },
            onOpenFiles = actions.openFiles?.let { action ->
                { files -> session.call(name = "open-files") { action(files) } }
            },
            onOpenUri = { uri -> open(scope, uri) },
            onReopen = session::show,
        )
    }

    private fun quit(scope: CoroutineScope, request: QuitRequest) {
        onQuitRequest(request)
        val _ = scope.launch {
            val isClosed = session.close()
            if (!isClosed) request.cancel()
        }
    }

    private fun open(scope: CoroutineScope, uri: URI) {
        val text = linkTextOf(uri)
        val actions = desktop.actions
        val isAllowed = instance()?.isAllowed(uri.toString()) ?: true
        val _ = scope.launch {
            val result = opened(text = text, isAllowed = isAllowed)
            session.call(name = "link") { actions.onLink(this, result) }
        }
    }

    private suspend fun opened(text: String, isAllowed: Boolean): LinkResult {
        if (!isAllowed) return LinkResult.Rejected(LinkRefusal.DisallowedScheme)
        return session.router.links.open(text = text, target = desktop.actions.linkTarget)
    }
}
