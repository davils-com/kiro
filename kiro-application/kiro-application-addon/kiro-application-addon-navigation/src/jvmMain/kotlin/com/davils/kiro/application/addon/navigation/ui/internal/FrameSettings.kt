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
import androidx.compose.ui.unit.DpSize
import com.davils.kiro.application.addon.navigation.host.WindowMenuBar
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.ChromeWindowStyle
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.screen.ScreenApi
import com.davils.kiro.ui.window.titlebar.WindowTitleBarScope

internal class FrameSettings(
    val screens: ScreenApi,
    val minimumVisible: DpSize?,
    val style: (@Composable () -> ChromeWindowStyle)?,
    val options: @Composable (WindowHandle) -> WindowOptions,
    val state: @Composable (WindowHandle) -> ChromeWindowState,
    val titleBar: WindowTitleBarScope.(DesktopSession, WindowHandle, String) -> Unit,
    val menuBar: WindowMenuBar?,
    val rebuilds: Int,
    val onFailure: (WindowHandle, Throwable) -> WindowRecovery,
)
