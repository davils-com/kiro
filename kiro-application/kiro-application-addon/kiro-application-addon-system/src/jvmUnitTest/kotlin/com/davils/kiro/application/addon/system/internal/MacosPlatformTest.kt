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
import com.davils.kiro.platform.foreign.macos.FakeMacosSystem
import com.davils.kiro.platform.foreign.macos.MacosSystem
import com.davils.kiro.platform.foreign.macos.NetworkPath
import com.davils.kiro.platform.foreign.macos.NotificationCenter
import com.davils.kiro.platform.foreign.macos.PathStatus
import com.davils.kiro.platform.foreign.macos.PowerMessage
import com.davils.kiro.platform.foreign.macos.SleepAssertion
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.time.Duration.Companion.seconds

private const val HOLDER: String = "plant"

private fun platformScope(dispatcher: CoroutineDispatcher = Dispatchers.Default): CoroutineScope =
    CoroutineScope(dispatcher)

private const val BACKUP: String = "backup.upload"

private val REASON: InhibitReason = InhibitReason(BACKUP)

class MacosPlatformTest : FunSpec({
    test("tells every notification of macOS to the sink") {
        val system = FakeMacosSystem()
        val sink = RecordingSink()
        val source = MacosPlatform(system).open(sink, platformScope(), HOLDER)
        val missing = setOf(
            SystemCapability.Detector,
            SystemCapability.InhibitShutdown,
            SystemCapability.ShutdownDelay,
        )
        source.capabilities shouldBe SystemCapability.entries.toSet() - missing
        system.post(NotificationCenter.Distributed, "com.apple.screenIsLocked")
        system.post(NotificationCenter.Distributed, "com.apple.screenIsUnlocked")
        system.post(NotificationCenter.Workspace, "NSWorkspaceSessionDidResignActiveNotification")
        system.post(NotificationCenter.Workspace, "NSWorkspaceSessionDidBecomeActiveNotification")
        system.post(NotificationCenter.Default, "NSSystemClockDidChangeNotification")
        system.zone = "Asia/Tokyo"
        system.post(NotificationCenter.Default, "NSSystemTimeZoneDidChangeNotification")
        system.zone = null
        system.post(NotificationCenter.Distributed, "NSSystemTimeZoneDidChangeDistributedNotification")
        system.systemLocale = SystemLocale(languages = listOf("de-DE"), region = "AT")
        system.post(NotificationCenter.Default, "NSCurrentLocaleDidChangeNotification")
        system.systemLocale = null
        system.post(NotificationCenter.Distributed, "AppleLanguagePreferencesChangedNotification")
        system.emit(NetworkPath(PathStatus.Satisfied, isExpensive = true, isConstrained = false))
        system.emit(NetworkPath(PathStatus.Invalid, isExpensive = false, isConstrained = false))
        system.post(NotificationCenter.Workspace, "NSWorkspaceWillPowerOffNotification")
        sink.calls shouldBe listOf(
            "locked:true",
            "locked:false",
            "active:false",
            "active:true",
            "clock",
            "zone:Asia/Tokyo",
            "locale:[de-DE]:AT",
            "connectivity:Online:true",
            "connectivity:Unknown:false",
            "shutdown",
        )
        source.close()
        system.observed shouldBe emptyList()
        system.networkFollowers shouldBe 0
        system.powerFollowers shouldBe 0
    }

    test("answers a sleep once the tasks ran and an idle sleep at once") {
        val system = FakeMacosSystem()
        val sink = RecordingSink(isReleasing = false)
        val source = MacosPlatform(system, deadline = 20.seconds).open(sink, platformScope(), HOLDER)
        system.emit(PowerMessage.CanSleep, notification = 1)
        system.emit(PowerMessage.WillSleep, notification = 2)
        system.emit(PowerMessage.WillPowerOn, notification = 3)
        system.emit(PowerMessage.HasPoweredOn, notification = 4)
        system.answers shouldBe listOf(1L to true)
        sink.calls shouldBe listOf("suspending:20s", "resumed")
        sink.releases.single().invoke()
        system.answers shouldBe listOf(1L to true, 2L to true)
        source.close()
    }

    test("keeps the system and the display awake through assertions and holds no shutdown") {
        val system = FakeMacosSystem()
        val source = MacosPlatform(system).open(RecordingSink(), platformScope(), HOLDER)
        val sleep = source.inhibit(Inhibition.Sleep, REASON)
        val display = source.inhibit(Inhibition.Display, REASON)
        source.inhibit(Inhibition.Shutdown, REASON) shouldBe null
        system.assertions.map { [assertion, _] -> assertion } shouldContainAll
            listOf(SleepAssertion.IdleSystemSleep, SleepAssertion.IdleDisplaySleep)
        system.assertions.map { [_, reason] -> reason }.toSet() shouldBe setOf(BACKUP)
        sleep?.close()
        display?.close()
        system.assertions shouldBe emptyList()
        source.zone shouldBe "Europe/Berlin"
        source.locale shouldBe LocaleReading(listOf("en-US"), "US")
        "$source" shouldContain "MacosSource"
        "${MacosPlatform(system)}" shouldBe "MacosPlatform"
        source.close()
    }

    test("tells everything else when a source of macOS is missing or fails") {
        val fake = FakeMacosSystem().apply { systemLocale = null }
        val system = object : MacosSystem by fake {
            override fun followNetwork(listener: (NetworkPath) -> Unit): AutoCloseable? = error("No network monitor")
        }
        val sink = RecordingSink()
        val source = MacosPlatform(system).open(sink, platformScope(), HOLDER)
        val absent = listOf(SystemCapability.NetworkEvents, SystemCapability.LocaleEvents)
        absent.none(source.capabilities::contains) shouldBe true
        sink.calls.toSet() shouldBe absent.map { capability -> "unavailable:$capability" }.toSet()
        fake.post(NotificationCenter.Distributed, "com.apple.screenIsLocked")
        sink.calls.last() shouldBe "locked:true"
        source.close()
        fake.observed shouldBe emptyList()
    }

    test("claims nothing when macOS refuses everything") {
        val system = FakeMacosSystem().apply { isRefusing = true }
        val source = MacosPlatform(system).open(RecordingSink(), platformScope(), HOLDER)
        source.capabilities shouldBe emptySet()
        source.zone shouldBe null
        source.locale shouldBe null
        source.close()
    }
})
