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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.EventSource
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemEventKind
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.time.TimeMark

internal class Observer(
    private val scope: CoroutineScope,
    private val hold: ShutdownHold,
    private val sink: SignalSink,
    private val timekeeper: Timekeeper,
    private val rules: Rules,
    private val parts: ObserverParts,
    private val window: Duration = Limits.DEDUPE_WINDOW,
) {
    private val telemetry: SystemTelemetry get() = parts.telemetry
    private var source: PlatformSource = EmptySource
    private var told: Set<SystemCapability> = emptySet()
    private var zone: String? = null
    private var locale: Locales? = null
    private var isLocked: Boolean? = null
    private var isActive: Boolean? = null
    private var isMetered: Boolean? = null
    private var suspendedAt: Instant? = null
    private var lastOs: TimeMark? = null
    private var lastOsResume: TimeMark? = null
    private var lastDetectedWake: TimeMark? = null
    private var isShutdownPending: Boolean = false
    private var reportedDrops: Int = 0

    val network: MutableStateFlow<Connectivity> = MutableStateFlow(Connectivity.Unknown)

    val languages: MutableStateFlow<List<LanguageTag>> = MutableStateFlow(emptyList())

    fun start(source: PlatformSource): List<Job> {
        this.source = source
        told = source.capabilities
        zone = source.zone ?: isolated { TimeZoneContext.System.currentTimeZoneId() }.getOrNull()
        locale = source.locale?.let(Locales::of)
        languages.value = locale?.languages.orEmpty()
        val handling = scope.launch {
            for (signal in sink.signals) handle(signal)
        }
        val detecting = scope.launch {
            while (isActive) {
                delay(rules.current.detectorInterval)
                sink.send(Signal.Tick)
            }
        }
        return listOf(handling, detecting)
    }

    override fun toString(): String = "Observer(connectivity=${network.value}, isShutdownPending=$isShutdownPending)"

    private fun handle(signal: Signal) {
        reportDrops()
        when (signal) {
            is Signal.Suspending -> suspending(signal.deadline, signal.release)
            Signal.Resumed -> resumed()
            is Signal.Locked -> locked(signal.isLocked)
            is Signal.Active -> active(signal.isActive)
            is Signal.Network -> network(signal.connectivity, signal.isMetered)
            Signal.ClockChanged -> clockChanged()
            is Signal.Zone -> zone(signal.id)
            is Signal.Locale -> locale(signal.reading)
            is Signal.Shutdown -> shutdown(signal.release)
            is Signal.OfSource -> sourceChanged(signal)
            Signal.Tick -> tick()
            is Signal.Check -> check(signal.detected, signal.isResume)
        }
    }

    private fun sourceChanged(signal: Signal.OfSource) {
        when (signal) {
            is Signal.Source -> telemetry.reachable(signal.isReachable)
            Signal.Capabilities -> capabilitiesChanged()
            is Signal.Unavailable -> telemetry.unavailable(signal.capability, signal.cause)
        }
    }

    private fun reportDrops() {
        val dropped = sink.droppedCount
        if (dropped == reportedDrops) return
        telemetry.dropped(dropped - reportedDrops)
        reportedDrops = dropped
    }

    private fun suspending(deadline: Duration?, release: () -> Unit) {
        if (!rules.current.isOn(SystemEventKind.Power)) {
            val _ = isolated(release)
            return
        }
        val now = timekeeper.now()
        suspendedAt = now
        val until = deadline?.let { found -> now + found }
        parts.publisher.publish(SystemEvent.Suspending(source = EventSource.Os, observedAt = now, deadline = until))
        val _ = parts.runner.run(deadline, release)
    }

    private fun resumed() {
        val drift = timekeeper.drift()
        val isRepeated = lastOsResume.isWithinWindow() || lastDetectedWake.isWithinWindow()
        val mark = timekeeper.mark()
        lastOs = mark
        lastOsResume = mark
        telemetry.reported(SystemEventKind.Power)
        val announced = suspendedAt
        if (announced == null && isRepeated && drift.absoluteValue <= rules.current.detectorTolerance) return
        suspendedAt = null
        val _ = timekeeper.rebase()
        val now = timekeeper.now()
        val slept = announced?.run { (now - this).takeIf(Duration::isPositive) }
        val asleepFor = slept ?: drift.takeIf { found -> found > rules.current.detectorTolerance }
        parts.publisher.publish(SystemEvent.Resumed(EventSource.Os, now, asleepFor))
    }

    private fun capabilitiesChanged() {
        val now = source.capabilities
        if (now == told) return
        told = now
        telemetry.changed(now + SystemCapability.Detector)
    }

    private fun locked(locked: Boolean) {
        if (isLocked == locked) return
        isLocked = locked
        val now = timekeeper.now()
        val event = SystemEvent.ScreenLocked(EventSource.Os, now).takeIf { locked }
            ?: SystemEvent.ScreenUnlocked(EventSource.Os, now)
        parts.publisher.publish(event)
    }

    private fun active(active: Boolean) {
        if (isActive == active) return
        isActive = active
        val now = timekeeper.now()
        val event = SystemEvent.SessionActive(EventSource.Os, now).takeIf { active }
            ?: SystemEvent.SessionInactive(EventSource.Os, now)
        parts.publisher.publish(event)
    }

    private fun network(connectivity: Connectivity, metered: Boolean?) {
        if (network.value == connectivity && isMetered == metered) return
        network.value = connectivity
        isMetered = metered
        val event = SystemEvent.ConnectivityChanged(
            source = EventSource.Os,
            observedAt = timekeeper.now(),
            connectivity = connectivity,
            isMetered = metered,
        )
        parts.publisher.publish(event)
    }

    private fun clockChanged() {
        lastOs = timekeeper.mark()
        telemetry.reported(SystemEventKind.Clock)
        val isWaking = suspendedAt != null && timekeeper.drift().isPositive()
        if (isWaking) return
        val drift = timekeeper.rebase()
        if (drift.absoluteValue <= rules.current.detectorTolerance) return
        parts.publisher.publish(SystemEvent.ClockJumped(EventSource.Os, timekeeper.now(), drift))
    }

    private fun zone(id: String) {
        if (id.length > Limits.MAX_NAME_LENGTH || id == zone) return
        val found = isolated { TimeZoneContext.System.getOrNull(id) }.getOrNull()
        if (found == null) return telemetry.unknownZone()
        zone = id
        parts.publisher.publish(SystemEvent.TimeZoneChanged(EventSource.Os, timekeeper.now(), found))
    }

    private fun locale(reading: LocaleReading) {
        val next = Locales.of(reading)
        if (next == locale) return
        locale = next
        languages.value = next.languages
        val event = SystemEvent.LocaleChanged(
            source = EventSource.Os,
            observedAt = timekeeper.now(),
            locales = next.languages,
            region = next.region,
        )
        parts.publisher.publish(event)
    }

    private fun shutdown(release: () -> Unit) {
        val isFollowed = rules.current.isOn(SystemEventKind.Shutdown)
        if (!isFollowed) {
            val _ = isolated(release)
            return
        }
        hold.drain(release)
        if (isShutdownPending) return
        isShutdownPending = true
        parts.publisher.publish(SystemEvent.ShutdownPending(EventSource.Os, timekeeper.now()))
        telemetry.shutdownStarted()
    }

    private fun tick() {
        val drift = timekeeper.rebase()
        if (drift.absoluteValue <= rules.current.detectorTolerance) return
        val mark = timekeeper.mark()
        if (drift.isPositive()) lastDetectedWake = mark
        val now = timekeeper.now()
        val isResume = drift >= Limits.DETECTOR_RESUME_GAP || (suspendedAt != null && drift.isPositive())
        if (isResume) suspendedAt = null
        val event = SystemEvent.Resumed(EventSource.Detector, now, drift).takeIf { isResume }
            ?: SystemEvent.ClockJumped(EventSource.Detector, now, drift)
        parts.publisher.publish(event)
        val _ = scope.launch {
            delay(window)
            sink.send(Signal.Check(mark, isResume))
        }
    }

    private fun check(detected: TimeMark, isResume: Boolean) {
        val isConfirmed = lastOs?.run { elapsedNow() <= detected.elapsedNow() } == true
        val capability = SystemCapability.SuspendEvents.takeIf { isResume } ?: SystemCapability.ClockEvents
        val kind = SystemEventKind.Power.takeIf { isResume } ?: SystemEventKind.Clock
        val isExpected = capability in source.capabilities && rules.current.isOn(kind)
        if (!isConfirmed && isExpected) telemetry.unreported(kind)
    }

    private fun TimeMark?.isWithinWindow(): Boolean = this != null && elapsedNow() <= window
}
