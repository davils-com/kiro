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

package com.davils.kiro.application.testing.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object IdleWindowRouter : WindowRouter {
    override val windows: StateFlow<List<WindowHandle>> = MutableStateFlow(emptyList<WindowHandle>()).asStateFlow()

    override val focused: StateFlow<WindowHandle?> = MutableStateFlow<WindowHandle?>(null).asStateFlow()

    override suspend fun open(kind: WindowKind<*>, route: Route?): WindowOpenResult = WindowOpenResult.Unsupported

    override suspend fun close(window: WindowHandle): WindowCloseResult = WindowCloseResult.NotOpen

    override suspend fun closeAll(reason: LeaveReason): WindowCloseResult = WindowCloseResult.Closed

    override fun focus(window: WindowHandle): Boolean = false

    override fun reportGeometry(window: WindowHandle, geometry: WindowGeometry): Boolean = false

    override fun toString(): String = "WindowRouter(idle)"
}
