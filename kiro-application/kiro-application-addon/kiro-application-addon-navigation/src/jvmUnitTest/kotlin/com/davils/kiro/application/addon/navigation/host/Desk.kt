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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ApplicationScope
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.shell.Outlet
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.testing.WindowFrameMock
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.ConcurrentHashMap

internal val PageShell: Shell = Shell { Outlet() }

internal class Desk(val router: Router) : ApplicationScope {
    private val chromes: MutableMap<WindowId, ChromeWindowState> = ConcurrentHashMap()

    val host: RecordingHost = RecordingHost()

    @Volatile
    var exits: Int = 0
        private set

    override fun exitApplication() {
        exits += 1
    }

    fun chromeOf(window: WindowHandle): ChromeWindowState = checkNotNull(chromes[window.id])

    fun frameOf(window: WindowHandle): WindowFrameMock = host.frameOf(chromeOf(window).window)

    fun infoOf(window: WindowHandle): FocusInfo = host.infoOf(chromeOf(window).window)

    fun close(window: WindowHandle) {
        host.specOf(chromeOf(window).window).onCloseRequest()
    }

    @Composable
    fun Show(content: @Composable Desk.() -> Unit = { DefaultWindows() }) {
        Themed {
            CompositionLocalProvider(LocalWindowHost provides host) { content() }
        }
    }

    @Composable
    fun DefaultWindows() {
        Windows(
            router = router,
            shell = PageShell,
            platform = DesktopPlatform.Linux,
            state = { window -> stateOf(window) },
        )
    }

    @Composable
    fun stateOf(window: WindowHandle): ChromeWindowState = remember(window) {
        ChromeWindowState().also { chrome -> chromes[window.id] = chrome }
    }
}
