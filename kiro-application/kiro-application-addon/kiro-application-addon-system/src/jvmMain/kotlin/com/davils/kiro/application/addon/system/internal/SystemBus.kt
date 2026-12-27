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
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.launch

private const val INBOX: Int = 64

private const val BLOCK: String = "block"

private val Whats: Map<Inhibition, String> = mapOf(
    Inhibition.Sleep to "sleep",
    Inhibition.Idle to "idle",
    Inhibition.Shutdown to "shutdown",
)

private val Levels: Map<Int, Connectivity> = mapOf(
    1 to Connectivity.Offline,
    2 to Connectivity.Limited,
    3 to Connectivity.Limited,
    4 to Connectivity.Online,
)

private val States: Map<Int, Connectivity> = mapOf(
    10 to Connectivity.Offline,
    20 to Connectivity.Offline,
    30 to Connectivity.Offline,
    50 to Connectivity.Limited,
    60 to Connectivity.Limited,
    70 to Connectivity.Online,
)

private val Metered: Map<Int, Boolean> = mapOf(1 to true, 2 to false, 3 to true, 4 to false)

@Suppress("MissingUseCall")
internal class SystemBus(
    private val connection: DbusConnection,
    private val sink: SystemSink,
    private val scope: CoroutineScope,
    identity: BusIdentity,
    states: LoginStates,
) : Link {
    private val claims: Claims = Claims(sink::capabilitiesChanged)
    private val owners: BusOwners = BusOwners()
    private val login: LoginBus =
        LoginBus(connection = connection, sink = sink, identity = identity, states = states, claims = claims)
    private val inbox: Channel<DbusMessage> = Channel(INBOX, onUndeliveredElement = DbusMessage::closeFds)
    private val refreshes: Map<BusPlace, Channel<Unit>> =
        (BusPlace.Watched - BusPlace.Login).associateWith { _ -> Channel(Channel.CONFLATED) }
    private val ended: CompletableDeferred<Unit> = CompletableDeferred()

    @Volatile
    var zone: String? = null
        private set

    @Volatile
    var locale: LocaleReading? = null
        private set

    val capabilities: Set<SystemCapability> get() = claims.all

    suspend fun start(): Boolean {
        connection.listen(
            scope = scope,
            onClosed = { val _ = ended.complete(Unit) },
            onSkipped = ::skipped,
            onSignal = ::heard,
        )
        if (connection.call(Buses.bus(member = "Hello")) == null) return false
        BusPlace.Watched.forEach { place ->
            val _ = connection.call(Buses.matching(ruleOf(place)))
            owners.follow(connection, place)
        }
        if (owners.isOwned(BusPlace.Login)) login.open()
        listOf(BusPlace.Network, BusPlace.Time, BusPlace.Locale).forEach { place -> refresh(place) }
        follow()
        return true
    }

    suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        val what = Whats[kind] ?: return null
        return login.inhibitor(what = what, why = reason.code, mode = BLOCK)
    }

    override suspend fun awaitEnd() {
        ended.await()
    }

    override fun close() {
        login.close()
        inbox.cancel()
        refreshes.values.forEach { refresh -> val _ = refresh.close() }
        connection.close()
    }

    override fun toString(): String = "SystemBus($claims)"

    private fun follow() {
        val _ = scope.launch {
            val _ = attempted { login.catchUp() }
            for (message in inbox) {
                val _ = attempted { told(message) }
                message.closeFds()
            }
        }
        refreshes.forEach { [place, refresh] ->
            val _ = scope.launch { refresh.consumeEach { _ -> refresh(place) } }
        }
    }

    private suspend fun told(message: DbusMessage) {
        if (!owners.isChange(message)) return login.dispatch(message)
        login.open()
        login.catchUp()
    }

    private fun heard(message: DbusMessage) {
        val place = placeOf(message)
        val isKept = place == BusPlace.Login && isWanted(message)
        if (!isKept) message.closeFds()
        if (isKept && !inbox.trySend(message).isSuccess) lost(message)
        if (!isKept) refreshes[place]?.let { refresh -> val _ = refresh.trySend(Unit) }
    }

    private fun lost(message: DbusMessage) {
        message.closeFds()
        sink.missed()
    }

    private fun skipped(message: DbusMessage) {
        val place = BusPlace.Watched.firstOrNull { found -> isOf(found, message) } ?: return
        if (place == BusPlace.Login && login.isWanted(message)) sink.missed()
        refreshes[place]?.let { refresh -> val _ = refresh.trySend(Unit) }
    }

    private fun placeOf(message: DbusMessage): BusPlace? {
        if (owners.isChange(message)) return owners.arrived(message)
        return BusPlace.Watched.firstOrNull { place -> isOf(place, message) }
    }

    private fun isOf(place: BusPlace, message: DbusMessage): Boolean =
        owners.isOwner(place, message.sender) && message.path.orEmpty().startsWith(place.path)

    private fun isWanted(message: DbusMessage): Boolean = owners.isChange(message) || login.isWanted(message)

    private suspend fun refresh(place: BusPlace) {
        when (place) {
            BusPlace.Network -> claims.set(SystemCapability.NetworkEvents, network())
            BusPlace.Time -> zoned()
            BusPlace.Locale -> located()
        }
    }

    private suspend fun zoned() {
        val found = Buses.property(connection, BusPlace.Time, "Timezone") as? String ?: return
        zone = found
        claims.add(SystemCapability.TimeZoneEvents)
        sink.zoneChanged(found)
    }

    private suspend fun located() {
        val settings = Buses.property(connection, BusPlace.Locale, "Locale") as? List<*> ?: return
        val found = PosixLocales.readingOf(settings.filterIsInstance<String>()) ?: return
        locale = found
        claims.add(SystemCapability.LocaleEvents)
        sink.localeChanged(found)
    }

    private suspend fun network(): Boolean {
        val values = Buses.properties(connection, BusPlace.Network) ?: return false
        val level = Levels[values["Connectivity"] as? Int] ?: States[values["State"] as? Int]
        sink.connectivity(level ?: Connectivity.Unknown, Metered[values["Metered"] as? Int])
        return true
    }

    private fun ruleOf(place: BusPlace): String {
        val path = "path_namespace".takeIf { place == BusPlace.Login } ?: "path"
        return "type='signal',sender='${place.service}',$path='${place.path}'"
    }
}
