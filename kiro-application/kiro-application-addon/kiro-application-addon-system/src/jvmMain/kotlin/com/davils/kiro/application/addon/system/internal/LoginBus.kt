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
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.platform.foreign.dbus.UnixFd
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds

private const val SLEEP: String = "sleep"

private const val SHUTDOWN: String = "shutdown"

private const val DELAY: String = "delay"

private const val SLEEP_WHY: String = "kiro.system.suspend-tasks"

private const val SHUTDOWN_WHY: String = "kiro.system.shutdown"

private const val USER: String = "org.freedesktop.login1.User"

private const val MAX_HOLDER: Int = 64

private const val PREPARE_SLEEP: String = "PrepareForSleep"

private const val PREPARE_SHUTDOWN: String = "PrepareForShutdown"

private val Margin: Duration = 500.milliseconds

private val OfManager: Set<String> = setOf(PREPARE_SLEEP, PREPARE_SHUTDOWN)

private val OfSession: Set<String> = setOf("Lock", "Unlock", "PropertiesChanged")

@Suppress("MissingUseCall")
internal class LoginBus(
    private val connection: DbusConnection,
    private val sink: SystemSink,
    private val identity: BusIdentity,
    private val states: LoginStates,
    private val claims: Claims,
) {
    private val sleepDelay: DelayLock = DelayLock(SystemCapability.SuspendDelay, claims) {
        inhibitor(what = SLEEP, why = SLEEP_WHY, mode = DELAY)
    }
    private val shutdownDelay: DelayLock = DelayLock(SystemCapability.ShutdownDelay, claims) {
        inhibitor(what = SHUTDOWN, why = SHUTDOWN_WHY, mode = DELAY)
    }

    @Volatile
    private var session: String? = null

    @Volatile
    private var longest: Duration? = null

    suspend fun open() {
        claims.add(SystemCapability.SuspendEvents, SystemCapability.ShutdownEvents)
        session = sessionOf()
        if (session != null) claims.add(SystemCapability.LockEvents, SystemCapability.SessionEvents)
        val found = Buses.property(connection, BusPlace.Login, "InhibitDelayMaxUSec") as? Long
        longest = found?.microseconds
        if (!isInhibiting()) return
        claims.add(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle, SystemCapability.InhibitShutdown)
        renew()
    }

    suspend fun catchUp() {
        val isSleeping = Buses.property(connection, BusPlace.Login, "PreparingForSleep") as? Boolean
        val isEnding = Buses.property(connection, BusPlace.Login, "PreparingForShutdown") as? Boolean
        if (isSleeping != null && states.sleep.isMissed(isSleeping)) sleep(isSleeping)
        if (isEnding != null && states.shutdown.isMissed(isEnding)) shutdown(isEnding)
    }

    fun isWanted(message: DbusMessage): Boolean {
        val isOfManager = message.path == BusPlace.Login.path && message.member in OfManager
        return isOfManager || (message.path == session && message.member in OfSession)
    }

    suspend fun dispatch(message: DbusMessage) {
        when (message.member) {
            PREPARE_SLEEP -> toldSleep(isStarting(message))
            PREPARE_SHUTDOWN -> shutdown(isStarting(message))
            "Lock" -> sink.locked(true)
            "Unlock" -> sink.locked(false)
            "PropertiesChanged" -> sessionChanged(message)
        }
    }

    suspend fun inhibitor(what: String, why: String, mode: String): UnixFd? {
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

    fun close() {
        sleepDelay.close()
        shutdownDelay.close()
    }

    override fun toString(): String = "LoginBus($sleepDelay, $shutdownDelay)"

    private fun isInhibiting(): Boolean = connection.isPassingFds && identity.isInhibiting

    private suspend fun renew() {
        if (!isInhibiting()) return
        sleepDelay.renew()
        shutdownDelay.renew()
    }

    private suspend fun toldSleep(isStarting: Boolean) {
        if (states.sleep.isToldAnew(isStarting)) sleep(isStarting)
    }

    private suspend fun sleep(isStarting: Boolean) {
        if (isStarting) {
            val held = sleepDelay.handOver()
            val deadline = longest?.let { found -> (found - Margin).takeIf(Duration::isPositive) }
            return sink.suspending(deadline.takeIf { held != null }) { held?.close() }
        }
        sink.resumed()
        renew()
    }

    private suspend fun shutdown(isStarting: Boolean) {
        val _ = states.shutdown.isToldAnew(isStarting)
        if (!isStarting) return renew()
        val held = shutdownDelay.handOver()
        sink.shutdownPending { held?.close() }
    }

    private fun isStarting(message: DbusMessage): Boolean = message.reader().read("b") == true

    private fun sessionChanged(message: DbusMessage) {
        val reader = message.reader()
        val _ = reader.string()
        val changed = reader.variants()
        (changed["LockedHint"] as? Boolean)?.let(sink::locked)
        (changed["Active"] as? Boolean)?.let(sink::active)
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
}
