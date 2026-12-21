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
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

private const val REQUEST: String = "org.freedesktop.portal.Request"

private val Flags: Map<Inhibition, Int> = mapOf(
    Inhibition.Shutdown to 1,
    Inhibition.Sleep to 4,
    Inhibition.Idle to 8,
)

internal class PortalInhibitor(private val connection: DbusConnection, private val scope: CoroutineScope) {
    val capabilities: Set<SystemCapability> =
        setOf(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle, SystemCapability.InhibitShutdown)

    suspend fun start(): Boolean {
        connection.listen(scope) { message -> message.closeFds() }
        if (connection.call(Buses.bus(member = "Hello")) == null) return false
        return Buses.ownerOf(connection, BusPlace.Portal.service) != null
    }

    suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        val flags = Flags[kind] ?: return null
        val reply = connection.call(inhibiting(flags, reason))
        val handle = reply?.let { found -> Buses.read(found) { reader().string() } }
        return handle?.let(::requestOf)
    }

    fun close() {
        connection.close()
    }

    override fun toString(): String = "PortalInhibitor"

    private fun requestOf(handle: String): AutoCloseable {
        val isClosed = AtomicBoolean(false)
        return AutoCloseable {
            if (isClosed.compareAndSet(false, true)) {
                val _ = scope.launch { val _ = connection.call(closing(handle)) }
            }
        }
    }

    private fun inhibiting(flags: Int, reason: InhibitReason): DbusCall = DbusCall(
        destination = BusPlace.Portal.service,
        path = BusPlace.Portal.path,
        interfaceName = BusPlace.Portal.interfaceName,
        member = "Inhibit",
        signature = "sua{sv}",
    ) {
        string("")
        int(flags)
        dictionary(mapOf("reason" to ("s" to { string(reason.code) })))
    }

    private fun closing(handle: String): DbusCall = DbusCall(
        destination = BusPlace.Portal.service,
        path = handle,
        interfaceName = REQUEST,
        member = "Close",
    )
}
