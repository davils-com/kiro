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

import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusConnector
import com.davils.kiro.platform.foreign.dbus.DbusConnectors
import com.davils.kiro.platform.foreign.linux.Flatpak
import com.davils.kiro.platform.foreign.linux.LinuxSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val FLATPAK_ID: String = "FLATPAK_ID"

private const val SESSION_ID: String = "XDG_SESSION_ID"

internal class LinuxPlatform(
    private val system: LinuxSystem,
    private val environment: (String) -> String?,
    private val connector: DbusConnector?,
    private val processId: Long,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeout: Duration = 3.seconds,
    private val firstWait: Duration = 1.seconds,
) : SystemPlatform {
    override suspend fun open(sink: SystemSink, scope: CoroutineScope, holder: String): PlatformSource {
        val opened = Opened()
        var bus: BusLink? = null
        var isOpen = false
        try {
            opened.add(system.followClock(sink::clockChanged), SystemCapability.ClockEvents)
            val isSandboxed = environment(FLATPAK_ID)?.let(Flatpak::isValid) == true
            val identity = BusIdentity(
                holder = holder,
                processId = processId,
                sessionId = environment(SESSION_ID)?.ifBlank { null },
                isInhibiting = !isSandboxed,
            )
            val link = BusLink(sink = sink, firstWait = firstWait) { systemBus(sink, scope, identity) }
            bus = link
            link.open(scope)
            val portal = scope.takeIf { isSandboxed }?.let { found -> portal(found) }
            isOpen = true
            return LinuxSource(opened = opened, link = link, portal = portal)
        } finally {
            if (!isOpen) {
                opened.close()
                bus?.close()
            }
        }
    }

    override fun toString(): String = "LinuxPlatform"

    private suspend fun systemBus(sink: SystemSink, scope: CoroutineScope, identity: BusIdentity): SystemBus? {
        val path = DbusAddress.system(environment)
        val connection = path?.let { found ->
            DbusConnection.open(
                path = found,
                dispatcher = dispatcher,
                timeout = timeout,
                connector = connector ?: DbusConnectors.channel,
            )
        } ?: return null
        val bus = SystemBus(connection = connection, sink = sink, scope = scope, identity = identity)
        var isStarted = false
        try {
            isStarted = attempted { bus.start() }.getOrNull() == true
        } finally {
            if (!isStarted) bus.close()
        }
        return bus.takeIf { isStarted }
    }

    private suspend fun portal(scope: CoroutineScope): PortalInhibitor? {
        val path = DbusAddress.of(environment)
        val connection = path?.let { found -> DbusConnection.open(found, dispatcher, timeout) } ?: return null
        val portal = PortalInhibitor(connection, scope)
        var isStarted = false
        try {
            isStarted = attempted { portal.start() }.getOrNull() == true
        } finally {
            if (!isStarted) portal.close()
        }
        return portal.takeIf { isStarted }
    }
}
