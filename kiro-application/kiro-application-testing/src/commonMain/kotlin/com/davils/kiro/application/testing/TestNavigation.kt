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

import com.davils.kaddon.core.Host
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.knot.shutdown.report.ShutdownReport
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * A started test host with the [Navigation] addon, made by [testNavigation].
 *
 * Thread-safe.
 *
 * @property host the host, to stop it, to load or unload other addons or to read its health.
 * @property platform the window platform of the navigation, unless the configuration chose another.
 * @since 1.0.0
 */
public class TestNavigation internal constructor(public val host: Host, public val platform: FakeWindowPlatform) {
    /**
     * The router, the instance of the navigation.
     *
     * @throws IllegalStateException if the navigation stopped or was unloaded.
     * @since 1.0.0
     */
    public val router: Router
        get() = checkNotNull(host.addons.find(Navigation)) { "The navigation is not running" }

    /**
     * The open windows, in the order they opened.
     *
     * @since 1.0.0
     */
    public val windows: List<WindowHandle>
        get() = router.windows.windows.value

    /**
     * Waits until exactly [count] windows are open, such as the first window the navigation opens once the host
     * started.
     *
     * @param count how many windows.
     * @param timeout how long to wait.
     * @return the open windows, in the order they opened.
     * @throws kotlinx.coroutines.TimeoutCancellationException if [timeout] passes first.
     * @since 1.0.0
     */
    public suspend fun awaitWindows(count: Int, timeout: Duration = DEFAULT_TIMEOUT): List<WindowHandle> {
        val open = router.windows.windows
        return withTimeout(timeout) { open.first { found -> found.size == count } }
    }

    /**
     * Waits until a window of [kind] is open.
     *
     * @param kind the kind of the window.
     * @param timeout how long to wait.
     * @return the first open window of [kind].
     * @throws kotlinx.coroutines.TimeoutCancellationException if [timeout] passes first.
     * @since 1.0.0
     */
    public suspend fun awaitWindow(kind: WindowKind<*>, timeout: Duration = DEFAULT_TIMEOUT): WindowHandle {
        val open = router.windows.windows
        val found = withTimeout(timeout) { open.first { windows -> windows.any { window -> window.kind == kind } } }
        return found.first { window -> window.kind == kind }
    }

    /**
     * Stops the host, which closes every window and stops the navigation.
     *
     * @return the report of the shutdown.
     * @since 1.0.0
     */
    public suspend fun stop(): ShutdownReport = host.stop()

    override fun toString(): String = "TestNavigation(state=${host.state.value})"

    private companion object {
        val DEFAULT_TIMEOUT: Duration = 5.seconds
    }
}
