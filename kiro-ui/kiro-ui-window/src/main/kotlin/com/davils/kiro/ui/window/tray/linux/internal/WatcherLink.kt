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

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

private const val OWNER_CHANGED: String = "NameOwnerChanged"

private val rules: List<String> = listOf(
    "type='signal',sender='${BusNames.BUS}',interface='${BusNames.BUS}',member='$OWNER_CHANGED'," +
        "arg0='${BusNames.WATCHER}'",
    "type='signal',sender='${BusNames.WATCHER}',interface='${BusNames.WATCHER}'",
)

private val hostSignals: Set<String> = setOf("StatusNotifierHostRegistered", "StatusNotifierHostUnregistered")

internal class WatcherLink(
    private val connection: DbusConnection,
    private val retry: Duration,
    private val onShown: (Boolean) -> Unit,
) {
    private val checks: Channel<Unit> = Channel(Channel.CONFLATED)
    private var registeredAt: String? = null

    fun heard(signal: DbusMessage) {
        val isOwner = signal.interfaceName == BusNames.BUS && signal.member == OWNER_CHANGED
        val isHost = signal.interfaceName == BusNames.WATCHER && signal.member in hostSignals
        if (!isOwner && !isHost) return
        val _ = checks.trySend(Unit)
    }

    suspend fun greet(): String? = text(bus(member = "Hello"))

    suspend fun follow(name: String) {
        rules.forEach { rule -> val _ = connection.call(bus(member = "AddMatch", signature = "s") { string(rule) }) }
        while (true) {
            val owner = text(bus(member = "GetNameOwner", signature = "s") { string(BusNames.WATCHER) })
            val isRegistered = owner != null && isRegisteredAt(owner = owner, name = name)
            registeredAt = owner.takeIf { isRegistered }
            onShown(isRegistered && isHosted())
            val pause = retry.takeIf { owner != null && !isRegistered } ?: Duration.INFINITE
            val _ = withTimeoutOrNull(pause) { checks.receive() }
        }
    }

    override fun toString(): String = "WatcherLink(isRegistered=${registeredAt != null})"

    private suspend fun isRegisteredAt(owner: String, name: String): Boolean {
        if (registeredAt == owner) return true
        val call = watcher(
            interfaceName = BusNames.WATCHER,
            member = "RegisterStatusNotifierItem",
            signature = "s",
        ) { string(name) }
        return connection.call(call) != null
    }

    private suspend fun isHosted(): Boolean {
        val call = watcher(interfaceName = BusNames.PROPERTIES, member = "Get", signature = "ss") {
            string(BusNames.WATCHER)
            string("IsStatusNotifierHostRegistered")
        }
        val answer = connection.call(call)
        val read = attempted { answer?.run { reader().value() } }
        return read.getOrNull() != false
    }

    private suspend fun text(call: DbusCall): String? {
        val answer = connection.call(call)
        val read = attempted { answer?.run { reader().string() } }
        return read.getOrNull()
    }

    private fun bus(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
        destination = BusNames.BUS,
        path = BusNames.BUS_PATH,
        interfaceName = BusNames.BUS,
        member = member,
        signature = signature,
        write = write,
    )

    private fun watcher(
        interfaceName: String,
        member: String,
        signature: String,
        write: DbusWriter.() -> Unit,
    ): DbusCall = DbusCall(
        destination = BusNames.WATCHER,
        path = BusNames.WATCHER_PATH,
        interfaceName = interfaceName,
        member = member,
        signature = signature,
        write = write,
    )
}
