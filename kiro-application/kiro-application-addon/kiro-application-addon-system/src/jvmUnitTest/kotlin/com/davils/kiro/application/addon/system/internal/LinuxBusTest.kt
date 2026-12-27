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
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val LOGIN: String = "/org/freedesktop/login1"

private const val MANAGER: String = "org.freedesktop.login1.Manager"

private const val BUS: String = "org.freedesktop.DBus"

private const val SLEEP: String = "PrepareForSleep"

private const val SUSPENDING: String = "suspending:4.5s"

private const val RESUMED: String = "resumed"

private const val MISSED: String = "missed"

private const val INHIBIT: String = "Inhibit"

private const val CLOSE: String = "Close"

private const val REACHABLE: String = "reachable:true"

private const val STRANGER: String = ":1.99"

private const val SUCCESSOR: String = ":1.8"

private const val SANDBOX: String = "com.acme.App"

private const val FLOOD: Int = 500

private const val BROKEN: Int = 16

private const val LOCKS: Int = 2

private const val HELD_TWICE: Int = 2

private val REASON: InhibitReason = InhibitReason("backup.upload")

private val Oversized: ByteArray = ByteArray(DbusMessage.MAX_SIZE + 1)

private fun LinuxBuses.sleeps(isStarting: Boolean, sender: String = bus.owner) {
    system.signal(path = LOGIN, interfaceName = MANAGER, member = SLEEP, sender = sender) { boolean(isStarting) }
}

private fun LinuxBuses.large(sender: String) {
    system.signal(path = LOGIN, interfaceName = MANAGER, member = SLEEP, sender = sender) { bytes(Oversized) }
}

private fun LinuxBuses.letGo() {
    val release = sink.releases.single()
    release()
}

private fun DbusMock.broken() {
    send(ByteArray(BROKEN) { -1 })
}

private fun DbusMock.owned(service: String, owner: String) {
    val write: DbusWriter.() -> Unit = {
        string(service)
        string("")
        string(owner)
    }
    val path = "/org/freedesktop/DBus"
    signal(path = path, interfaceName = BUS, member = "NameOwnerChanged", sender = BUS, write = write)
}

private suspend fun eventually(check: () -> Boolean) {
    withTimeout(10.seconds) { while (!check()) delay(10.milliseconds) }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LinuxBusTest : FunSpec({
    test("keeps the connection and its locks when a stranger sends more than a message may hold") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            linux.large(STRANGER)
            linux.sleeps(isStarting = true)
            linux.sink.awaitCall(SUSPENDING)

            linux.inhibits().size shouldBe LOCKS
            linux.sink.calls shouldNotContain "reachable:false"
            linux.sink.calls shouldNotContain MISSED
            source.close()
        }
    }

    test("tells that a signal of logind was too large to read") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            linux.large(linux.bus.owner)
            linux.sink.awaitCall(MISSED)
            linux.sleeps(isStarting = true)
            linux.sink.awaitCall(SUSPENDING)
            source.close()
        }
    }

    test("takes the signals of strangers without asking the bus and without losing one of logind") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            val asked = linux.system.callsOf("GetNameOwner").size
            repeat(FLOOD) { linux.sleeps(isStarting = true, sender = STRANGER) }
            linux.sleeps(isStarting = true)
            linux.sink.awaitCall(SUSPENDING)

            linux.system.callsOf("GetNameOwner").size shouldBe asked
            linux.sink.calls.count { call -> call.startsWith("suspending") } shouldBe 1
            linux.sink.calls shouldNotContain MISSED
            source.close()
        }
    }

    test("follows logind to its new owner and takes its locks again") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            linux.sleeps(isStarting = true)
            linux.sink.awaitCall(SUSPENDING)
            linux.letGo()
            linux.bus.owner = SUCCESSOR
            linux.system.owned(service = "org.freedesktop.login1", owner = SUCCESSOR)
            linux.sink.awaitCall(RESUMED)
            linux.sleeps(isStarting = true, sender = SUCCESSOR)
            linux.sink.awaitCall(call = SUSPENDING, count = 2)
            source.close()
        }
    }

    test("catches up with a sleep and a wake that logind told while the connection was lost") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            linux.bus.isPreparingForSleep = true
            linux.system.broken()
            linux.sink.awaitCall(SUSPENDING)
            linux.sleeps(isStarting = true)
            linux.bus.isPreparingForSleep = false
            linux.system.broken()
            linux.sink.awaitCall(RESUMED)

            linux.sink.calls.count { call -> call == SUSPENDING } shouldBe 1
            source.close()
        }
    }

    test("catches up with a shutdown that logind told while the connection was lost") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            linux.bus.isPreparingForShutdown = true
            linux.system.broken()
            linux.sink.awaitCall("shutdown")
            source.close()
        }
    }

    test("no longer offers to delay a sleep when logind refuses the lock after a wake") {
        LinuxBuses().use { linux ->
            val source = linux.open()
            source.capabilities shouldContain SystemCapability.SuspendDelay
            linux.bus.isRefusingInhibit = true
            linux.sleeps(isStarting = true)
            linux.sink.awaitCall(SUSPENDING)
            linux.letGo()
            linux.sleeps(isStarting = false)
            linux.sink.awaitCall("capabilities")
            eventually { SystemCapability.SuspendDelay !in source.capabilities }
            linux.sleeps(isStarting = true)
            linux.sink.awaitCall("suspending:none")
            source.close()
        }
    }

    test("takes its inhibitors again when the portal comes back and offers none while it is gone") {
        LinuxBuses(sandbox = SANDBOX).use { linux ->
            val source = linux.open()
            val held = source.inhibit(Inhibition.Idle, REASON)
            held shouldNotBe null
            linux.bus.isRefusingHello = true
            linux.session.broken()
            eventually { SystemCapability.InhibitIdle !in source.capabilities }
            source.inhibit(Inhibition.Idle, REASON) shouldBe null
            linux.bus.isRefusingHello = false
            eventually { linux.session.callsOf(INHIBIT).size == HELD_TWICE }
            source.capabilities shouldContain SystemCapability.InhibitIdle
            held?.close()
            eventually { linux.session.callsOf(CLOSE).size == 1 }
            source.close()
        }
    }

    test("ends an inhibitor the portal granted after nobody waited for it anymore") {
        LinuxBuses(sandbox = SANDBOX, timeout = 1.seconds).use { linux ->
            val source = linux.open()
            linux.bus.isSilent = true
            source.inhibit(Inhibition.Idle, REASON) shouldBe null
            linux.session.reply(linux.session.callsOf(INHIBIT).single()) { string(HANDLE) }
            eventually { linux.session.callsOf(CLOSE).size == 1 }

            val closed = linux.session.callsOf(CLOSE).single()
            closed.path shouldBe HANDLE
            source.close()
        }
    }

    test("ends an inhibitor the portal granted just as nobody waited for it anymore") {
        LinuxBuses(sandbox = SANDBOX).use { linux ->
            val source = linux.open()
            val scheduler = TestCoroutineScheduler()
            linux.bus.isSilent = true
            val asking = CoroutineScope(StandardTestDispatcher(scheduler)).async {
                source.inhibit(Inhibition.Idle, REASON)
            }
            eventually {
                scheduler.runCurrent()
                linux.session.callsOf(INHIBIT).size == 1
            }
            val unanswered = linux.session.callsOf(INHIBIT).single()
            linux.bus.isSilent = false
            val next = async { source.inhibit(Inhibition.Sleep, REASON) }
            eventually {
                scheduler.runCurrent()
                next.isCompleted
            }
            next.await() shouldNotBe null
            linux.session.reply(unanswered) { string(HANDLE) }
            source.inhibit(Inhibition.Sleep, REASON) shouldNotBe null
            linux.session.callsOf(CLOSE).size shouldBe 0
            asking.cancel()
            scheduler.runCurrent()
            eventually { linux.session.callsOf(CLOSE).size == 1 }
            asking.isCancelled shouldBe true
            source.close()
        }
    }

    test("opens the bus once it answers when it did not at the start") {
        LinuxBuses(bus = FakeBus(isRefusingHello = true)).use { linux ->
            val source = linux.open()
            linux.bus.isRefusingHello = false
            linux.sink.awaitCall(REACHABLE)
            source.capabilities shouldContain SystemCapability.SuspendEvents
            source.close()
        }
    }
})
