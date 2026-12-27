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
import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kiro.platform.foreign.windows.ConnectivityCost
import com.davils.kiro.platform.foreign.windows.ConnectivityLevel
import com.davils.kiro.platform.foreign.windows.FakeMessageWindow
import com.davils.kiro.platform.foreign.windows.FakeWindowsSystem
import com.davils.kiro.platform.foreign.windows.NetworkHint
import com.davils.kiro.platform.foreign.windows.PowerRequestKind
import com.davils.kiro.platform.foreign.windows.WindowScope
import com.davils.kiro.platform.foreign.windows.WindowsMessages
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

private const val POWER_STATUS_CHANGE: Long = 0x000A

private const val SESSION_REMOTE_CONTROL: Int = 0x9

private const val CREATE: Int = 0x0001

private const val INHIBITORS: Int = 32

private const val EXPORT: String = "plan.export"

private const val DRAIN: String = "kiro.system.drain"

private const val SHUTDOWN: String = "shutdown"

private const val HOLDER: String = "plant"

private fun platformScope(dispatcher: CoroutineDispatcher = Dispatchers.Default): CoroutineScope =
    CoroutineScope(dispatcher)

private const val BACKUP: String = "backup.upload"

private val REASON: InhibitReason = InhibitReason(BACKUP)

private fun hint(level: ConnectivityLevel, cost: ConnectivityCost, isRoaming: Boolean = false): NetworkHint =
    NetworkHint(
        level = level,
        cost = cost,
        isApproachingDataLimit = false,
        isOverDataLimit = false,
        isRoaming = isRoaming,
    )

private val FakeWindowsSystem.window: FakeMessageWindow get() = windows.single()

class WindowsPlatformTest : FunSpec({
    test("opens a top-level window, follows the session, the sleep and the network and claims what it offers") {
        val system = FakeWindowsSystem()
        val source = WindowsPlatform(system).open(RecordingSink(), platformScope(), HOLDER)
        system.window.scope shouldBe WindowScope.TopLevel
        system.suspendFollowers shouldBe setOf(system.window)
        system.sessionFollowers shouldBe setOf(system.window)
        system.networkListeners shouldBe 1
        val missing = setOf(
            SystemCapability.Detector,
            SystemCapability.SuspendDelay,
        )
        source.capabilities shouldBe SystemCapability.entries.toSet() - missing
        system.powerRequests.single().isClosed shouldBe true
        source.zone shouldBe "Europe/Berlin"
        source.locale shouldBe LocaleReading(listOf("en-US"), "US")
        "$source" shouldContain "WindowsSource"
        "${WindowsPlatform(system)}" shouldBe "WindowsPlatform"
        source.close()
        system.window.isOpen shouldBe false
        system.networkListeners shouldBe 0
    }

    test("tells the messages of Windows to the sink") {
        val system = FakeWindowsSystem()
        val sink = RecordingSink()
        val source = WindowsPlatform(system).open(sink, platformScope(), HOLDER)
        val window = system.window
        window.send(WindowsMessages.POWER_BROADCAST, WindowsMessages.POWER_SUSPEND.toLong()) shouldBe 1
        window.send(WindowsMessages.POWER_BROADCAST, WindowsMessages.POWER_RESUME_AUTOMATIC.toLong()) shouldBe 1
        window.send(WindowsMessages.POWER_BROADCAST, POWER_STATUS_CHANGE) shouldBe 1
        listOf(
            WindowsMessages.SESSION_LOCK,
            WindowsMessages.SESSION_UNLOCK,
            WindowsMessages.SESSION_CONSOLE_DISCONNECT,
            WindowsMessages.SESSION_LOGON,
            SESSION_REMOTE_CONTROL,
        ).forEach { change -> window.send(WindowsMessages.WTS_SESSION_CHANGE, change.toLong()) shouldBe 0 }
        system.zone = "Asia/Tokyo"
        window.send(WindowsMessages.TIME_CHANGE) shouldBe 0
        system.systemLocale = SystemLocale(languages = listOf("de-DE"), region = "DE")
        window.send(WindowsMessages.SETTING_CHANGE) shouldBe 0
        system.zone = null
        system.systemLocale = null
        window.send(WindowsMessages.SETTING_CHANGE) shouldBe 0
        window.send(CREATE) shouldBe null
        system.emit(hint(ConnectivityLevel.InternetAccess, ConnectivityCost.Unrestricted))
        system.emit(hint(ConnectivityLevel.LocalAccess, ConnectivityCost.Unknown, isRoaming = true))
        system.emit(hint(ConnectivityLevel.Hidden, ConnectivityCost.Unknown))
        sink.calls shouldBe listOf(
            "suspending:none",
            "resumed",
            "locked:true",
            "locked:false",
            "active:false",
            "active:true",
            "clock",
            "zone:Asia/Tokyo",
            "zone:Asia/Tokyo",
            "locale:[de-DE]:DE",
            "connectivity:Online:false",
            "connectivity:Limited:true",
            "connectivity:Unknown:none",
        )
        source.close()
    }

    test("asks Windows to wait for the shutdown of the application while it drains") {
        val system = FakeWindowsSystem()
        val sink = RecordingSink(isReleasing = false)
        val source = WindowsPlatform(system, hold = 5.seconds).open(sink, platformScope(), HOLDER)
        val window = system.window
        window.send(WindowsMessages.QUERY_END_SESSION) shouldBe 1
        window.send(WindowsMessages.QUERY_END_SESSION) shouldBe 1
        sink.calls shouldBe emptyList()
        system.shutdownBlocks.values.single() shouldBe DRAIN
        window.send(WindowsMessages.END_SESSION, wParam = 0) shouldBe 0
        system.shutdownBlocks shouldBe emptyMap()
        sink.calls shouldBe emptyList()
        window.send(WindowsMessages.QUERY_END_SESSION) shouldBe 1
        val ending = platformScope().async { window.send(WindowsMessages.END_SESSION, wParam = 1) }
        delay(100.milliseconds)
        ending.isCompleted shouldBe false
        sink.calls shouldBe listOf(SHUTDOWN)
        system.shutdownBlocks.size shouldBe 1
        sink.releases.single().invoke()
        ending.await() shouldBe 0
        system.shutdownBlocks shouldBe emptyMap()
        source.close()
    }

    test("gives up waiting for the drain after the hold and starts it for an end without a query") {
        val system = FakeWindowsSystem()
        val sink = RecordingSink(isReleasing = false)
        val source = WindowsPlatform(system, hold = 100.milliseconds).open(sink, platformScope(), HOLDER)
        system.window.send(WindowsMessages.END_SESSION, wParam = 1) shouldBe 0
        sink.calls shouldBe listOf(SHUTDOWN)
        source.close()
    }

    test("holds power requests and a shutdown block that refuses the query while it is held") {
        val system = FakeWindowsSystem()
        val sink = RecordingSink()
        val source = WindowsPlatform(system).open(sink, platformScope(), HOLDER)
        val sleep = source.inhibit(Inhibition.Sleep, REASON)
        val display = source.inhibit(Inhibition.Display, REASON)
        val requests = system.powerRequests.drop(1)
        requests.map { request -> request.kinds } shouldBe
            listOf(setOf(PowerRequestKind.SystemRequired), setOf(PowerRequestKind.DisplayRequired))
        requests.map { request -> request.reason }.toSet() shouldBe setOf(BACKUP)
        val shutdown = source.inhibit(Inhibition.Shutdown, REASON)
        system.shutdownBlocks.values.single() shouldBe BACKUP
        system.window.send(WindowsMessages.QUERY_END_SESSION) shouldBe 0
        shutdown?.close()
        system.shutdownBlocks shouldBe emptyMap()
        sleep?.close()
        display?.close()
        requests.all { request -> request.isClosed } shouldBe true
        source.close()
    }

    test("lifts the reason of a shutdown with the last inhibitor and shows the first one until then") {
        val system = FakeWindowsSystem()
        val source = WindowsPlatform(system).open(RecordingSink(), platformScope(), HOLDER)
        val first = source.inhibit(Inhibition.Shutdown, REASON)
        val second = source.inhibit(Inhibition.Shutdown, InhibitReason(EXPORT))
        system.shutdownBlocks.values.single() shouldBe BACKUP
        first?.close()
        first?.close()
        system.shutdownBlocks.values.single() shouldBe EXPORT
        system.window.send(WindowsMessages.QUERY_END_SESSION) shouldBe 0
        second?.close()
        system.shutdownBlocks shouldBe emptyMap()
        system.window.send(WindowsMessages.QUERY_END_SESSION) shouldBe 1
        source.close()
    }

    test("lets the inhibitors go at once while Windows waits for the shutdown of the application") {
        val system = FakeWindowsSystem(hasThreads = true)
        val sink = RecordingSink(isReleasing = false)
        val source = WindowsPlatform(system, hold = 60.seconds).open(sink, platformScope(), HOLDER)
        val held = List(INHIBITORS) { _ -> source.inhibit(Inhibition.Shutdown, REASON) }
        val ending = platformScope().async { system.window.send(WindowsMessages.END_SESSION, wParam = 1) }
        sink.awaitCall(SHUTDOWN)
        val spent = measureTime { held.forEach { hold -> hold?.close() } }
        system.shutdownBlocks.values.single() shouldBe DRAIN
        ending.isCompleted shouldBe false
        sink.releases.single().invoke()
        ending.await() shouldBe 0
        spent shouldBeLessThan 3.seconds
        system.shutdownBlocks shouldBe emptyMap()
        source.close()
    }

    test("tells everything else when one source of Windows is missing") {
        val system = FakeWindowsSystem().apply { isTellingNetwork = false }
        val sink = RecordingSink()
        val source = WindowsPlatform(system).open(sink, platformScope(), HOLDER)
        val missing =
            setOf(SystemCapability.Detector, SystemCapability.SuspendDelay, SystemCapability.NetworkEvents)
        source.capabilities shouldBe SystemCapability.entries.toSet() - missing
        sink.calls shouldBe listOf("unavailable:NetworkEvents")
        source.close()
    }

    test("claims nothing and refuses holds when Windows refuses everything") {
        val system = FakeWindowsSystem().apply { isRefusing = true }
        val source = WindowsPlatform(system).open(RecordingSink(), platformScope(), HOLDER)
        source.capabilities shouldBe emptySet()
        source.inhibit(Inhibition.Sleep, REASON) shouldBe null
        source.inhibit(Inhibition.Shutdown, REASON) shouldBe null
        source.close()
    }
})
