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
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.platform.foreign.dbus.UnixFd
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds

private const val INBOX: Int = 64

private const val SLEEP: String = "sleep"

private const val SHUTDOWN: String = "shutdown"

private const val DELAY: String = "delay"

private const val BLOCK: String = "block"

private const val SLEEP_WHY: String = "kiro.system.suspend-tasks"

private const val SHUTDOWN_WHY: String = "kiro.system.shutdown"

private const val USER: String = "org.freedesktop.login1.User"

private const val MAX_HOLDER: Int = 64

private val Margin: Duration = 500.milliseconds

private val Whats: Map<Inhibition, String> = mapOf(
    Inhibition.Sleep to SLEEP,
    Inhibition.Idle to "idle",
    Inhibition.Shutdown to SHUTDOWN,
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
    private val identity: BusIdentity,
) {
    private val inbox: Channel<DbusMessage> = Channel(INBOX)
    private val owners: MutableMap<String, String> = ConcurrentHashMap()
    private val sleepDelay: AtomicReference<UnixFd?> = AtomicReference(null)
    private val shutdownDelay: AtomicReference<UnixFd?> = AtomicReference(null)
    private val ended: CompletableDeferred<Unit> = CompletableDeferred()
    private val claimed: MutableSet<SystemCapability> = ConcurrentHashMap.newKeySet()

    @Volatile
    private var session: String? = null

    @Volatile
    private var delay: Duration? = null

    @Volatile
    var zone: String? = null
        private set

    @Volatile
    var locale: LocaleReading? = null
        private set

    val capabilities: Set<SystemCapability> get() = claimed.toSet()

    suspend fun start(): Boolean {
        connection.listen(scope = scope, onClosed = { ended.complete(Unit) }) { message ->
            if (!inbox.trySend(message).isSuccess) message.closeFds()
        }
        if (connection.call(Buses.bus(member = "Hello")) == null) return false
        BusPlace.Watched.forEach { place ->
            val _ = connection.call(Buses.bus(member = "AddMatch", signature = "s") { string(ruleOf(place)) })
            Buses.ownerOf(connection, place.service)?.let { owner -> owners[place.service] = owner }
        }
        val _ = scope.launch {
            for (message in inbox) {
                val _ = attempted { dispatch(message) }
                message.closeFds()
            }
        }
        login()
        if (network()) claimed += SystemCapability.NetworkEvents
        zone = zoneOf()
        if (zone != null) claimed += SystemCapability.TimeZoneEvents
        locale = localeOf()
        if (locale != null) claimed += SystemCapability.LocaleEvents
        return true
    }

    suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
        val what = Whats[kind] ?: return null
        return inhibitor(what = what, why = reason.code, mode = BLOCK)
    }

    suspend fun awaitEnd() {
        ended.await()
    }

    fun close() {
        release(sleepDelay)
        release(shutdownDelay)
        val _ = inbox.close()
        connection.close()
    }

    override fun toString(): String = "SystemBus(capabilities=${claimed.size})"

    private suspend fun login() {
        if (owners[BusPlace.Login.service] == null) return
        claimed += setOf(SystemCapability.SuspendEvents, SystemCapability.ShutdownEvents)
        session = sessionOf()
        if (session != null) claimed += setOf(SystemCapability.LockEvents, SystemCapability.SessionEvents)
        val longest = Buses.property(connection, BusPlace.Login, "InhibitDelayMaxUSec") as? Long
        delay = longest?.microseconds
        if (!connection.isPassingFds || !identity.isInhibiting) return
        claimed += setOf(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle, SystemCapability.InhibitShutdown)
        sleepDelay.set(inhibitor(what = SLEEP, why = SLEEP_WHY, mode = DELAY))
        shutdownDelay.set(inhibitor(what = SHUTDOWN, why = SHUTDOWN_WHY, mode = DELAY))
        if (sleepDelay.get() != null) claimed += SystemCapability.SuspendDelay
        if (shutdownDelay.get() != null) claimed += SystemCapability.ShutdownDelay
    }

    private suspend fun sessionOf(): String? {
        val process: DbusWriter.() -> Unit = { int(identity.processId.toInt()) }
        val own = placeOf(member = "GetSessionByPID", signature = "u", write = process)
        val named = own ?: identity.sessionId?.let { id ->
            placeOf(member = "GetSession", signature = "s") { string(id) }
        }
        val user = named ?: placeOf(member = "GetUserByPID", signature = "u", write = process) ?: return null
        return named ?: displayOf(user)
    }

    private suspend fun displayOf(user: String): String? {
        val place = BusPlace(service = BusPlace.Login.service, path = user, interfaceName = USER)
        val display = Buses.property(connection, place, "Display") as? List<*>
        val path = display?.lastOrNull() as? String
        return path?.takeIf { found -> found.startsWith(BusPlace.Login.path) }
    }

    private suspend fun placeOf(member: String, signature: String, write: DbusWriter.() -> Unit): String? {
        val call = DbusCall(
            destination = BusPlace.Login.service,
            path = BusPlace.Login.path,
            interfaceName = BusPlace.Login.interfaceName,
            member = member,
            signature = signature,
            write = write,
        )
        val reply = connection.call(call) ?: return null
        return Buses.read(reply) { reader().string() }
    }

    private suspend fun dispatch(message: DbusMessage) {
        val path = message.path.orEmpty()
        val place = BusPlace.Watched.firstOrNull { found -> path.startsWith(found.path) }
        val sender = message.sender
        if (place == null || sender == null || !isTrusted(place, sender)) return
        when (place) {
            BusPlace.Login -> logind(message)
            BusPlace.Network -> refresh()
            BusPlace.Time -> zoneOf()?.let(sink::zoneChanged)
            BusPlace.Locale -> localeOf()?.let(sink::localeChanged)
        }
    }

    private suspend fun isTrusted(place: BusPlace, sender: String): Boolean {
        if (owners[place.service] == sender) return true
        val owner = Buses.ownerOf(connection, place.service)
        if (owner != null) owners[place.service] = owner
        return owner == sender
    }

    private suspend fun logind(message: DbusMessage) {
        val isSession = message.path == session
        when (message.member) {
            "PrepareForSleep" -> sleep(isStarting = isStarting(message))
            "PrepareForShutdown" -> shutdown(isStarting = isStarting(message))
            "Lock" -> locked(isSession = isSession, isLocked = true)
            "Unlock" -> locked(isSession = isSession, isLocked = false)
            "PropertiesChanged" -> sessionChanged(isSession = isSession, message = message)
        }
    }

    private fun isStarting(message: DbusMessage): Boolean = message.reader().read("b") == true

    private fun shutdown(isStarting: Boolean) {
        if (isStarting) sink.shutdownPending { release(shutdownDelay) }
    }

    private fun locked(isSession: Boolean, isLocked: Boolean) {
        if (isSession) sink.locked(isLocked)
    }

    private suspend fun sleep(isStarting: Boolean) {
        if (isStarting) {
            val deadline = delay?.run { (this - Margin).takeIf { found -> found.isPositive() } }
            sink.suspending(deadline.takeIf { sleepDelay.get() != null }) { release(sleepDelay) }
            return
        }
        sink.resumed()
        if (claimed.contains(SystemCapability.SuspendDelay) && sleepDelay.get() == null) {
            sleepDelay.set(inhibitor(what = SLEEP, why = SLEEP_WHY, mode = DELAY))
        }
    }

    private suspend fun refresh() {
        val _ = network()
    }

    private fun sessionChanged(isSession: Boolean, message: DbusMessage) {
        if (!isSession) return
        val reader = message.reader()
        val _ = reader.string()
        val changed = reader.variants()
        (changed["LockedHint"] as? Boolean)?.let(sink::locked)
        (changed["Active"] as? Boolean)?.let(sink::active)
    }

    private suspend fun network(): Boolean {
        val values = Buses.properties(connection, BusPlace.Network) ?: return false
        val level = Levels[values["Connectivity"] as? Int] ?: States[values["State"] as? Int]
        sink.connectivity(level ?: Connectivity.Unknown, Metered[values["Metered"] as? Int])
        return true
    }

    private suspend fun zoneOf(): String? = Buses.property(connection, BusPlace.Time, "Timezone") as? String

    private suspend fun localeOf(): LocaleReading? {
        val settings = Buses.property(connection, BusPlace.Locale, "Locale") as? List<*> ?: return null
        return PosixLocales.readingOf(settings.filterIsInstance<String>())
    }

    private suspend fun inhibitor(what: String, why: String, mode: String): UnixFd? {
        val call = DbusCall(
            destination = BusPlace.Login.service,
            path = BusPlace.Login.path,
            interfaceName = BusPlace.Login.interfaceName,
            member = "Inhibit",
            signature = "ssss",
        ) {
            string(what)
            string(identity.holder.take(MAX_HOLDER))
            string(why)
            string(mode)
        }
        val reply = connection.call(call) ?: return null
        val index = Buses.read(reply) { reader().fd() }
        val held = index?.let(reply::fd)
        reply.fds.filter { fd -> fd !== held }.forEach(UnixFd::close)
        return held
    }

    private fun release(held: AtomicReference<UnixFd?>) {
        held.getAndSet(null)?.close()
    }

    private fun ruleOf(place: BusPlace): String {
        val path = "path_namespace".takeIf { place == BusPlace.Login } ?: "path"
        return "type='signal',sender='${place.service}',$path='${place.path}'"
    }
}
