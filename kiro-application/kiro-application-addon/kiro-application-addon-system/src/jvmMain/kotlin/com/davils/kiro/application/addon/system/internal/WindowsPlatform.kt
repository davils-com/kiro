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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.windows.ConnectivityCost
import com.davils.kiro.platform.foreign.windows.ConnectivityLevel
import com.davils.kiro.platform.foreign.windows.MessageWindow
import com.davils.kiro.platform.foreign.windows.NetworkHint
import com.davils.kiro.platform.foreign.windows.WindowScope
import com.davils.kiro.platform.foreign.windows.WindowsSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Duration

private const val WINDOW: String = "kiro-system"

private const val PROBE: String = "kiro.system.probe"

private val Levels: Map<ConnectivityLevel, Connectivity> = mapOf(
    ConnectivityLevel.None to Connectivity.Offline,
    ConnectivityLevel.LocalAccess to Connectivity.Limited,
    ConnectivityLevel.ConstrainedInternetAccess to Connectivity.Limited,
    ConnectivityLevel.InternetAccess to Connectivity.Online,
)

private val Costs: Map<ConnectivityCost, Boolean> = mapOf(
    ConnectivityCost.Unrestricted to false,
    ConnectivityCost.Fixed to true,
    ConnectivityCost.Variable to true,
)

internal class WindowsPlatform(
    private val system: WindowsSystem,
    private val hold: Duration = Limits.SHUTDOWN_HOLD,
) : SystemPlatform {
    override suspend fun open(sink: SystemSink, scope: CoroutineScope, holder: String): PlatformSource {
        val opened = Opened(sink)
        return opened.orClosed { source(sink, opened) }
    }

    override fun toString(): String = "WindowsPlatform"

    @Suppress("MissingUseCall")
    private fun source(sink: SystemSink, opened: Opened): PlatformSource {
        val blocks = ShutdownBlocks(system)
        val messages = WindowsMessageHandler(sink = sink, system = system, blocks = blocks, hold = hold)
        val window = opened.add(SystemCapability.ShutdownEvents, SystemCapability.ClockEvents) {
            system.window(WINDOW, WindowScope.TopLevel, messages)
        }
        blocks.window = window
        if (window != null) follow(window, opened)
        val _ = opened.add(SystemCapability.NetworkEvents) { system.followNetwork { hint -> network(sink, hint) } }
        val probe = isolated { system.powerRequest(PROBE) }.getOrNull()
        probe?.close()
        if (probe != null) {
            opened.claim(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle, SystemCapability.InhibitDisplay)
        }
        return WindowsSource(system = system, blocks = blocks, opened = opened)
    }

    private fun follow(window: MessageWindow, opened: Opened) {
        val _ = opened.add(SystemCapability.SuspendEvents) { system.followSuspend(window) }
        val _ = opened.add(SystemCapability.LockEvents, SystemCapability.SessionEvents) {
            system.followSessions(window)
        }
        opened.claim(SystemCapability.ShutdownDelay, SystemCapability.InhibitShutdown)
        val zone = isolated(system::timeZone).getOrNull()
        val locale = isolated(system::locale).getOrNull()
        if (zone != null) opened.claim(SystemCapability.TimeZoneEvents)
        if (locale != null) opened.claim(SystemCapability.LocaleEvents)
    }

    private fun network(sink: SystemSink, hint: NetworkHint) {
        val isLimited = hint.isOverDataLimit || hint.isApproachingDataLimit || hint.isRoaming
        val isMetered = true.takeIf { isLimited } ?: Costs[hint.cost]
        sink.connectivity(Levels[hint.level] ?: Connectivity.Unknown, isMetered)
    }
}
