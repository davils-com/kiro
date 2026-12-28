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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.testing.internal.IdleWindowRouter
import com.davils.kiro.application.testing.internal.Log
import kotlinx.coroutines.flow.StateFlow

/**
 * A [WindowRouter] that records every request in [calls] before it hands the request to [delegate].
 *
 * Wrap the windows of the router of [testNavigation] to see what a shell or a menu asked for while the real router
 * answers:
 *
 * ```
 * val windows = RecordingWindowRouter(navigation.router.windows)
 * windows.open(ProjectWindow)
 * windows.calls.value shouldBe listOf(WindowCall.Open(ProjectWindow, route = null))
 * ```
 *
 * Without a delegate the router is idle: it has no windows and none is focused, opening a window is answered with
 * [WindowOpenResult.Unsupported], closing one with [WindowCloseResult.NotOpen], closing all with
 * [WindowCloseResult.Closed], and focusing one or reporting its geometry with `false`.
 *
 * Thread-safe.
 *
 * @param delegate the router that answers the requests.
 * @since 1.0.0
 */
public class RecordingWindowRouter(private val delegate: WindowRouter = IdleWindowRouter) : WindowRouter {
    private val log: Log<WindowCall> = Log()

    /**
     * The requests this router received, in the order they came.
     *
     * @since 1.0.0
     */
    public val calls: StateFlow<List<WindowCall>> = log.all

    override val windows: StateFlow<List<WindowHandle>> get() = delegate.windows

    override val focused: StateFlow<WindowHandle?> get() = delegate.focused

    override suspend fun open(kind: WindowKind<*>, route: Route?): WindowOpenResult {
        log.add(WindowCall.Open(kind = kind, route = route))
        return delegate.open(kind = kind, route = route)
    }

    override suspend fun close(window: WindowHandle): WindowCloseResult {
        log.add(WindowCall.Close(window))
        return delegate.close(window)
    }

    override suspend fun closeAll(reason: LeaveReason): WindowCloseResult {
        log.add(WindowCall.CloseAll(reason))
        return delegate.closeAll(reason)
    }

    override fun focus(window: WindowHandle): Boolean {
        log.add(WindowCall.Focus(window))
        return delegate.focus(window)
    }

    override fun reportGeometry(window: WindowHandle, geometry: WindowGeometry): Boolean {
        log.add(WindowCall.ReportGeometry(window = window, geometry = geometry))
        return delegate.reportGeometry(window = window, geometry = geometry)
    }

    /**
     * Forgets the recorded requests.
     *
     * @since 1.0.0
     */
    public fun clear() {
        log.clear()
    }

    override fun toString(): String = "RecordingWindowRouter(calls=${calls.value.size}, delegate=$delegate)"
}
