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
import com.davils.kiro.platform.foreign.windows.NetworkHint
import com.davils.kiro.platform.foreign.windows.WindowScope
import com.davils.kiro.platform.foreign.windows.WindowsSystem
import com.davils.kore.core.annotation.DavilsInternal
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
        val opened = Opened()
        return opened.orClosed { source(sink, opened) }
    }

    override fun toString(): String = "WindowsPlatform"

    @Suppress("MissingUseCall")
    private fun source(sink: SystemSink, opened: Opened): PlatformSource {
        val messages = WindowsMessageHandler(sink = sink, system = system, hold = hold)
        val window = system.window(WINDOW, WindowScope.TopLevel, messages)
        messages.window = window
        opened.add(window, SystemCapability.ClockEvents, SystemCapability.ShutdownEvents)
        if (window != null) {
            opened.add(system.followSuspend(window), SystemCapability.SuspendEvents)
            opened.add(system.followSessions(window), SystemCapability.LockEvents, SystemCapability.SessionEvents)
            opened.claim(SystemCapability.ShutdownDelay, SystemCapability.InhibitShutdown)
            if (system.timeZone() != null) opened.claim(SystemCapability.TimeZoneEvents)
            if (system.locale() != null) opened.claim(SystemCapability.LocaleEvents)
        }
        opened.add(system.followNetwork { hint -> network(sink, hint) }, SystemCapability.NetworkEvents)
        val probe = system.powerRequest(PROBE)
        probe?.close()
        if (probe != null) {
            opened.claim(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle, SystemCapability.InhibitDisplay)
        }
        return WindowsSource(system = system, messages = messages, opened = opened)
    }

    private fun network(sink: SystemSink, hint: NetworkHint) {
        val isLimited = hint.isOverDataLimit || hint.isApproachingDataLimit || hint.isRoaming
        val isMetered = true.takeIf { isLimited } ?: Costs[hint.cost]
        sink.connectivity(Levels[hint.level] ?: Connectivity.Unknown, isMetered)
    }
}
