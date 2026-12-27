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

import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration

private val Flags: Map<Inhibition, Int> = mapOf(
    Inhibition.Shutdown to 1,
    Inhibition.Sleep to 4,
    Inhibition.Idle to 8,
)

private val Offered: Set<SystemCapability> =
    setOf(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle, SystemCapability.InhibitShutdown)

@Suppress("MissingUseCall")
internal class PortalInhibitor(
    private val sink: SystemSink,
    private val scope: CoroutineScope,
    firstWait: Duration,
    private val connect: suspend () -> DbusConnection?,
) {
    private val held: MutableSet<PortalHold> = ConcurrentHashMap.newKeySet()
    private val link: BusLink<PortalBus> =
        BusLink(firstWait = firstWait, onLost = sink::capabilitiesChanged, onBack = ::back) { portal() }

    val capabilities: Set<SystemCapability> get() = Offered.takeIf { link.link != null }.orEmpty()

    suspend fun open() {
        link.open(scope)
    }

    suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        val flags = Flags[kind] ?: return null
        val hold = PortalHold(flags, reason, held::remove)
        val isTaken = link.link?.let { bus -> hold.take(bus) } == true
        if (isTaken) held += hold
        return hold.takeIf { isTaken }
    }

    fun close() {
        link.close()
    }

    override fun toString(): String = "PortalInhibitor(held=${held.size})"

    private fun back(bus: PortalBus) {
        sink.capabilitiesChanged()
        val _ = scope.launch { held.toList().forEach { hold -> val _ = hold.take(bus) } }
    }

    private suspend fun portal(): PortalBus? {
        val connection = connect() ?: return null
        val bus = PortalBus(connection, scope)
        var isStarted = false
        try {
            isStarted = attempted { bus.start() }.getOrNull() == true
        } finally {
            if (!isStarted) bus.close()
        }
        return bus.takeIf { isStarted }
    }
}
