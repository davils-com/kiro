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
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val REQUEST: String = "org.freedesktop.portal.Request"

internal class PortalBus(private val connection: DbusConnection, private val scope: CoroutineScope) : Link {
    private val ended: CompletableDeferred<Unit> = CompletableDeferred()

    suspend fun start(): Boolean {
        val end = { val _ = ended.complete(Unit) }
        connection.listen(scope = scope, onClosed = end, onSignal = DbusMessage::closeFds)
        if (connection.call(Buses.bus(member = "Hello")) == null) return false
        return Buses.ownerOf(connection, BusPlace.Portal.service) != null
    }

    suspend fun inhibit(flags: Int, reason: InhibitReason): (() -> Unit)? {
        val reply = connection.call(inhibiting(flags, reason), onLate = ::giveBack) ?: return null
        val handle = Buses.read(reply) { reader().string() }
        return handle?.let { found -> { closed(found) } }
    }

    override suspend fun awaitEnd() {
        ended.await()
    }

    override fun close() {
        connection.close()
    }

    override fun toString(): String = "PortalBus"

    private fun giveBack(reply: DbusMessage) {
        if (reply.type != DbusMessage.REPLY) return
        val handle = isolated { reply.reader().string() }
        handle.getOrNull()?.let(::closed)
    }

    private fun closed(handle: String) {
        val _ = scope.launch { val _ = connection.call(closing(handle)) }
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
