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
import com.davils.kiro.platform.foreign.dbus.DbusBus
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.platform.foreign.dbus.UnixFd
import com.davils.kiro.platform.foreign.linux.FakeLinuxSystem
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val LOGIN: String = "/org/freedesktop/login1"

private const val MANAGER: String = "org.freedesktop.login1.Manager"

private const val SESSION_INTERFACE: String = "org.freedesktop.login1.Session"

private const val PROPERTIES: String = "org.freedesktop.DBus.Properties"

private const val CHANGED: String = "PropertiesChanged"

private const val SLEEP: String = "PrepareForSleep"

private const val SHUTDOWN: String = "PrepareForShutdown"

private const val HOLDER: String = "plant"

private const val DELAY: String = "delay"

private const val SHUTDOWN_WHAT: String = "shutdown"

private const val SANDBOX: String = "com.acme.App"

private const val LIMITED: Int = 2

private const val IDLE_FLAG: Int = 8

private const val INHIBITS_AFTER_WAKE: Int = 3

private const val INHIBITS_AFTER_RETURN: Int = 4

private const val BROKEN: Int = 16

private const val LOCK: String = "Lock"

private const val LOCKED: String = "locked:true"

private val REASON: InhibitReason = InhibitReason("backup.upload")

private val ALL_BUT_DISPLAY: Set<SystemCapability> =
    SystemCapability.entries.toSet() - setOf(SystemCapability.Detector, SystemCapability.InhibitDisplay)

private fun DbusMock.manager(member: String, sender: String? = null, write: DbusWriter.() -> Unit) {
    if (sender == null) return signal(path = LOGIN, interfaceName = MANAGER, member = member, write = write)
    signal(path = LOGIN, interfaceName = MANAGER, member = member, sender = sender, write = write)
}

private fun DbusMock.changed(path: String, write: DbusWriter.() -> Unit = {}) {
    signal(path = path, interfaceName = PROPERTIES, member = CHANGED, write = write)
}

private suspend fun eventually(check: () -> Boolean) {
    withTimeout(10.seconds) { while (!check()) delay(10.milliseconds) }
}

private suspend fun followed(linux: LinuxBuses) {
    val source = linux.open()
    source.capabilities shouldBe ALL_BUT_DISPLAY
    source.zone shouldBe "Europe/Berlin"
    source.locale shouldBe LocaleReading(listOf("de", "en"), "DE")
    linux.sink.calls shouldContain "connectivity:Online:false"
    val inhibits = linux.inhibits()
    val delays = inhibits.map { inhibit -> inhibit.first() to inhibit.last() }
    delays shouldBe listOf("sleep" to DELAY, SHUTDOWN_WHAT to DELAY)
    inhibits.first()[1] shouldBe HOLDER
    linux.clock.jump()
    linux.system.manager(SLEEP) { boolean(true) }
    linux.sink.awaitCall("suspending:4.5s")
    val release = linux.sink.releases.single()
    release()
    linux.system.manager(SLEEP) { boolean(false) }
    linux.sink.awaitCall("resumed")
    eventually { linux.inhibits().size == INHIBITS_AFTER_WAKE }
    linux.system.signal(path = SESSION, interfaceName = SESSION_INTERFACE, member = LOCK)
    linux.sink.awaitCall(LOCKED)
    linux.system.changed(SESSION) {
        string(SESSION_INTERFACE)
        dictionary(mapOf("LockedHint" to ("b" to { boolean(false) }), "Active" to ("b" to { boolean(false) })))
        strings(emptyList())
    }
    linux.sink.awaitCall("active:false")
    linux.bus.connectivity = LIMITED
    val network = "/org/freedesktop/NetworkManager"
    linux.system.signal(path = network, interfaceName = "org.freedesktop.NetworkManager", member = "StateChanged")
    linux.sink.awaitCall("connectivity:Limited:false")
    linux.system.changed("/org/freedesktop/timedate1")
    linux.sink.awaitCall("zone:Europe/Berlin")
    linux.system.changed("/org/freedesktop/locale1")
    linux.sink.awaitCall("locale:[de, en]:DE")
    linux.system.manager(SHUTDOWN) { boolean(true) }
    linux.sink.awaitCall(SHUTDOWN_WHAT)
    linux.sink.calls shouldContain "clock"
    linux.sink.calls shouldContain "locked:false"
    "$source" shouldContain "isBus=true"
    source.close()
    linux.clock.clockFollowers shouldBe 0
}

private suspend fun spoofed(linux: LinuxBuses) {
    val source = linux.open()
    linux.system.manager(SHUTDOWN, sender = ":1.99") { boolean(true) }
    linux.system.signal(path = "/elsewhere", interfaceName = MANAGER, member = SHUTDOWN) { boolean(true) }
    linux.system.signal(path = SESSION, interfaceName = SESSION_INTERFACE, member = "Unlock")
    linux.sink.awaitCall("locked:false")
    linux.sink.calls.contains(SHUTDOWN_WHAT) shouldBe false
    source.close()
}

private suspend fun sandboxed(linux: LinuxBuses) {
    val source = linux.open()
    source.capabilities shouldContain SystemCapability.InhibitSleep
    linux.inhibits().size shouldBe 0
    val held = source.inhibit(Inhibition.Idle, REASON)
    source.inhibit(Inhibition.Display, REASON) shouldBe null
    val inhibit = linux.session.callsOf("Inhibit").single()
    val reader = inhibit.reader()
    reader.string() shouldBe ""
    reader.int() shouldBe IDLE_FLAG
    held?.close()
    held?.close()
    eventually { linux.session.callsOf("Close").size == 1 }
    val closed = linux.session.callsOf("Close").single()
    closed.path shouldBe HANDLE
    "$source" shouldContain "isPortal=true"
    source.close()
}

private suspend fun busless(dispatcher: CoroutineDispatcher = Dispatchers.IO) {
    val platform = LinuxPlatform(
        system = FakeLinuxSystem(),
        environment = { name -> "tcp:host=nowhere".takeIf { name == DbusBus.System.variable } },
        connector = null,
        processId = 1,
    )
    val scope = CoroutineScope(dispatcher)
    val source = platform.open(RecordingSink(), scope, HOLDER)
    source.capabilities shouldBe setOf(SystemCapability.ClockEvents)
    "$platform" shouldBe "LinuxPlatform"
    source.close()
    scope.cancel()
}

class LinuxPlatformTest : FunSpec({
    test("follows logind, NetworkManager, timedated and localed on the system bus and the clock") {
        LinuxBuses().use { linux -> followed(linux) }
    }

    test("believes a signal only from the owner of its service") {
        LinuxBuses().use { linux -> spoofed(linux) }
    }

    test("holds an inhibitor of logind as a descriptor that its close releases") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            val held = source.inhibit(Inhibition.Sleep, REASON).shouldBeInstanceOf<UnixFd>()
            source.inhibit(Inhibition.Display, REASON) shouldBe null
            linux.inhibits().last() shouldBe listOf("sleep", HOLDER, "backup.upload", "block")
            held.isOpen shouldBe true
            held.close()
            held.isOpen shouldBe false
            source.close()
        }
    }

    test("connects again when the bus ended, and tells both") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            linux.system.send(ByteArray(BROKEN) { -1 })
            linux.sink.awaitCall("reachable:false")
            linux.sink.awaitCall("reachable:true")
            linux.system.signal(path = SESSION, interfaceName = SESSION_INTERFACE, member = LOCK)
            linux.sink.awaitCall(LOCKED)
            linux.inhibits().size shouldBe INHIBITS_AFTER_RETURN
            source.close()
        }
    }

    test("finds the session of a process that a service of the user started") {
        listOf("GetSession" to "1", "Display" to null).forEach { [member, id] ->
            LinuxBuses(bus = FakeBus(sessionFrom = member), sessionId = id).use { linux ->
                val source = linux.open()
                source.capabilities shouldContain SystemCapability.LockEvents
                linux.system.signal(path = SESSION, interfaceName = SESSION_INTERFACE, member = LOCK)
                linux.sink.awaitCall(LOCKED)
                source.close()
            }
        }
    }

    test("inhibits through the portal in a sandbox of Flatpak") {
        LinuxBuses(sandbox = SANDBOX).use { linux -> sandboxed(linux) }
    }

    test("tells only the clock when the bus refuses") {
        LinuxBuses(bus = FakeBus(isRefusingHello = true), sandbox = SANDBOX).use { linux ->
            val source = linux.open()
            source.capabilities shouldBe setOf(SystemCapability.ClockEvents)
            source.zone shouldBe null
            source.locale shouldBe null
            source.inhibit(Inhibition.Sleep, REASON) shouldBe null
            source.close()
        }
    }

    test("claims only what the services on the bus offer") {
        LinuxBuses(bus = FakeBus(services = setOf(TIME_SERVICE))).use { linux ->
            val source = linux.open()
            source.capabilities shouldBe setOf(SystemCapability.ClockEvents, SystemCapability.TimeZoneEvents)
            source.locale shouldBe null
            source.inhibit(Inhibition.Sleep, REASON) shouldBe null
            source.close()
        }
    }

    test("tells only the clock without a bus") {
        busless()
    }

    test("reads the locale of a POSIX system") {
        PosixLocales.readingOf(listOf("LANG=C", "LC_TIME=en_GB.UTF-8@euro")) shouldBe
            LocaleReading(emptyList(), "GB")
        PosixLocales.readingOf(listOf("LANG=POSIX", "broken")) shouldBe null
        PosixLocales.readingOf(listOf("LANG=pt_BR")) shouldBe LocaleReading(listOf("pt-BR"), "BR")
        PosixLocales.tagOf("") shouldBe null
    }
})
