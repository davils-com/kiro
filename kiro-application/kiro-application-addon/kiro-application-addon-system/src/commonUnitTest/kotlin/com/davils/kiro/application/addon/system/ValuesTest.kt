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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.internal.DetectorPlatform
import com.davils.kiro.application.addon.system.internal.Effective
import com.davils.kiro.application.addon.system.internal.EmptySource
import com.davils.kiro.application.addon.system.internal.LocaleReading
import com.davils.kiro.application.addon.system.internal.Locales
import com.davils.kiro.application.addon.system.internal.Policy
import com.davils.kiro.application.addon.system.internal.Signal
import com.davils.kiro.application.addon.system.internal.SignalSink
import com.davils.kiro.application.addon.system.internal.SystemOverlay
import com.davils.kiro.application.addon.system.internal.Timekeeper
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kron.testing.VirtualClock
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TimeSource

private const val CAPACITY: Int = 256

private const val OVERFLOW: Int = 44

private val AT: Instant = Instant.fromEpochSeconds(1_000)

private fun connectivityOf(connectivity: Connectivity, isMetered: Boolean?): SystemEvent =
    SystemEvent.ConnectivityChanged(
        source = EventSource.Os,
        observedAt = AT,
        connectivity = connectivity,
        isMetered = isMetered,
    )

private fun localeOf(locales: List<LanguageTag>, region: String): SystemEvent =
    SystemEvent.LocaleChanged(source = EventSource.Os, observedAt = AT, locales = locales, region = region)

class ValuesTest : FunSpec({
    test("a reason and the name of a task are codes") {
        InhibitReason("backup.upload-2").code shouldBe "backup.upload-2"
        InhibitReason("a") shouldBe InhibitReason("a")
        InhibitReason("a").hashCode() shouldBe InhibitReason("a").hashCode()
        "${InhibitReason("a")}" shouldBe "InhibitReason(a)"
        listOf("", "Upper", "with space", "trailing.", "x".repeat(Limits.MAX_REASON_LENGTH + 1)).forEach { text ->
            InhibitReason.isValid(text) shouldBe false
            shouldThrow<IllegalArgumentException> { InhibitReason(text) }
        }
        "${SuspendTask(name = "flush", budget = 1.seconds) {}}" shouldBe "SuspendTask(flush, budget=1s)"
        shouldThrow<IllegalArgumentException> { SuspendTask(name = "Bad", budget = 1.seconds) {} }
        shouldThrow<IllegalArgumentException> { SuspendTask(name = "flush", budget = Duration.ZERO) {} }
        shouldThrow<IllegalArgumentException> { SuspendTask(name = "flush", budget = 1.minutes) {} }
    }

    test("events compare their values and show only their kind and source") {
        val zone = SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC)
        zone shouldBe SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC)
        zone.hashCode() shouldBe SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC).hashCode()
        zone shouldNotBe SystemEvent.TimeZoneChanged(EventSource.Detector, AT, TimeZone.UTC)
        zone shouldNotBe SystemEvent.ShutdownPending(EventSource.Os, AT)
        "$zone" shouldBe "TimeZoneChanged(source=Os)"
        val events = listOf(
            SystemEvent.Suspending(EventSource.Os, AT, null),
            SystemEvent.Resumed(EventSource.Detector, AT, 1.hours),
            SystemEvent.ScreenLocked(EventSource.Os, AT),
            SystemEvent.ScreenUnlocked(EventSource.Os, AT),
            SystemEvent.SessionActive(EventSource.Os, AT),
            SystemEvent.SessionInactive(EventSource.Os, AT),
            connectivityOf(Connectivity.Limited, null),
            SystemEvent.ClockJumped(EventSource.Detector, AT, 1.minutes),
            localeOf(listOf(LanguageTag.of("de")), "DE"),
            SystemEvent.ShutdownPending(EventSource.Os, AT),
            zone,
        )
        events.map { event -> event.kind }.toSet() shouldBe SystemEventKind.entries.toSet()
        events.forEach { event -> event shouldBe event }
        events.zipWithNext().forEach { [first, second] -> first shouldNotBe second }
        SystemEvent.Suspending(EventSource.Os, AT, AT) shouldNotBe SystemEvent.Suspending(EventSource.Os, AT, null)
        SystemEvent.Resumed(EventSource.Os, AT, null) shouldNotBe SystemEvent.Resumed(EventSource.Os, AT, 1.hours)
        SystemEvent.ClockJumped(EventSource.Os, AT, 1.hours) shouldNotBe
            SystemEvent.ClockJumped(EventSource.Os, AT, 2.hours)
        connectivityOf(Connectivity.Online, true) shouldNotBe
            connectivityOf(Connectivity.Online, false)
        localeOf(emptyList(), "DE") shouldNotBe
            localeOf(emptyList(), "AT")
        "${SystemEvent.ScreenLocked(EventSource.Detector, AT)}" shouldBe "ScreenLocked(source=Detector)"
        events.forEach { event -> event.observedAt shouldBe AT }
        "${SystemEvent.TOPIC.name}" shouldBe "kiro.system"
    }

    test("audits and results compare their codes") {
        val holder = AddonId("com.acme")
        val reason = InhibitReason("a")
        val grant = {
            SystemAudit.InhibitionGranted(
                holder = holder,
                inhibition = Inhibition.Sleep,
                reason = reason,
                timeout = 1.minutes,
            )
        }
        val granted = grant()
        granted shouldBe grant()
        granted.hashCode() shouldBe grant().hashCode()
        granted shouldNotBe SystemAudit.SuspendTasksOverran(1, 1)
        val end = {
            SystemAudit.InhibitionEnded(
                holder = holder,
                inhibition = Inhibition.Idle,
                reason = reason,
                heldFor = 1.minutes,
                ending = InhibitionEnding.Revoked,
            )
        }
        "${end()}" shouldContain "Revoked"
        end() shouldBe end()
        "${SystemAudit.TOPIC.name}" shouldBe "kiro.system.audit"
        InhibitResult.Refused(InhibitRefusal.Limit).hashCode() shouldBe InhibitRefusal.Limit.hashCode()
        InhibitResult.Refused(InhibitRefusal.Limit) shouldNotBe InhibitResult.Refused(InhibitRefusal.Policy)
        "${InhibitResult.Refused(InhibitRefusal.Limit)}" shouldBe "Refused(Limit)"
        Inhibition.Display.capability shouldBe SystemCapability.InhibitDisplay
    }

    test("the policy of an administrator replaces the kinds and only shortens the longest inhibitor") {
        val builder = SystemBuilder().apply {
            allow(Inhibition.Sleep)
            ignore(SystemEventKind.Clock, SystemEventKind.Network)
            maxInhibition = 1.hours
        }
        val configuration = builder.build()
        val policy = Policy(
            inhibitions = setOf(Inhibition.Idle),
            maxInhibition = 4.hours,
            events = mapOf(SystemEventKind.Clock to true, SystemEventKind.Locale to false),
        )
        val effective = Effective.of(configuration, policy)
        effective.inhibitions shouldBe setOf(Inhibition.Idle)
        effective.maxInhibition shouldBe 1.hours
        effective.ignored shouldBe setOf(SystemEventKind.Network, SystemEventKind.Locale)
        effective.isOn(SystemEventKind.Clock) shouldBe true
        "$effective" shouldContain "Idle"
        Effective.of(configuration, Policy.None).inhibitions shouldBe setOf(Inhibition.Sleep)
        policy shouldBe Policy(setOf(Inhibition.Idle), 4.hours, events = policy.events)
        policy.hashCode() shouldBe Policy(setOf(Inhibition.Idle), 4.hours, events = policy.events).hashCode()
        "$policy" shouldBe "Policy(inhibitions=[Idle], maxInhibition=4h, events=2)"
        "${Policy.None}" shouldBe "Policy(inhibitions=none, maxInhibition=none, events=0)"
        "${SystemOverlay()}" shouldBe "SystemOverlay(isSettled=false)"
    }

    test("languages are bounded and checked") {
        val locales = Locales.of(LocaleReading(List(Limits.MAX_LOCALES + 4) { "de" } + "en", null))
        locales.languages shouldBe listOf(LanguageTag.of("de"))
        locales shouldBe Locales(listOf(LanguageTag.of("de")), null)
        locales.hashCode() shouldBe Locales(listOf(LanguageTag.of("de")), null).hashCode()
        "$locales" shouldBe "Locales(languages=1)"
        val reading = LocaleReading(listOf("de"), "DE")
        reading.hashCode() shouldBe LocaleReading(listOf("de"), "DE").hashCode()
        "$reading" shouldBe "LocaleReading(languages=1)"
    }

    test("the empty platform offers nothing") {
        val source = scoped { scope -> DetectorPlatform.open(SignalSink(), scope, "plant") }
        source shouldBe EmptySource
        source.capabilities shouldBe emptySet()
        source.zone shouldBe null
        source.locale shouldBe null
        source.inhibit(Inhibition.Sleep, InhibitReason("a")) shouldBe null
        source.close()
        "$source" shouldBe "EmptySource"
        "$DetectorPlatform" shouldBe "DetectorPlatform"
    }

    test("signals beyond the capacity are counted and their releases run at once") {
        val sink = SignalSink()
        val released = MutableStateFlow(0)
        repeat(CAPACITY + OVERFLOW) { sink.suspending(null) { released.update { count -> count + 1 } } }
        sink.droppedCount shouldBe OVERFLOW
        released.value shouldBe OVERFLOW
        sink.shutdownPending { released.update { count -> count + 1 } }
        released.value shouldBe OVERFLOW + 1
        "$sink" shouldBe "SignalSink(dropped=${OVERFLOW + 1})"
        sink.close()
        released.value shouldBe CAPACITY + OVERFLOW + 1
        sink.send(Signal.Tick)
        sink.droppedCount shouldBe OVERFLOW + 2
    }

    test("the timekeeper measures how far the wall clock left the monotonic time source") {
        val clock = VirtualClock(TimeSource.Monotonic)
        val keeper = Timekeeper(clock, TimeSource.Monotonic)
        clock.jump(1.hours)
        (keeper.drift() - 1.hours).absoluteValue.inWholeSeconds shouldBe 0
        (keeper.rebase() - 1.hours).absoluteValue.inWholeSeconds shouldBe 0
        keeper.drift().absoluteValue.inWholeSeconds shouldBe 0
        "$keeper" shouldBe "Timekeeper"
    }
})
