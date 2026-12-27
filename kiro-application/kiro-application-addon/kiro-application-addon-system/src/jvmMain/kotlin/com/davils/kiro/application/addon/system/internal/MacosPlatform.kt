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
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.macos.MacosSystem
import com.davils.kiro.platform.foreign.macos.NetworkPath
import com.davils.kiro.platform.foreign.macos.PathStatus
import com.davils.kiro.platform.foreign.macos.PowerMessage
import com.davils.kiro.platform.foreign.macos.PowerRegistration
import com.davils.kiro.platform.foreign.macos.SleepAssertion
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val PROBE: String = "kiro.system.probe"

private val Paths: Map<PathStatus, Connectivity> = mapOf(
    PathStatus.Satisfied to Connectivity.Online,
    PathStatus.Satisfiable to Connectivity.Limited,
    PathStatus.Unsatisfied to Connectivity.Offline,
)

internal class MacosPlatform(
    private val system: MacosSystem,
    private val deadline: Duration = SLEEP_DEADLINE,
) : SystemPlatform {
    override suspend fun open(sink: SystemSink, scope: CoroutineScope, holder: String): PlatformSource {
        val opened = Opened(sink)
        return opened.orClosed { source(sink, opened) }
    }

    override fun toString(): String = "MacosPlatform"

    @Suppress("MissingUseCall")
    private fun source(sink: SystemSink, opened: Opened): PlatformSource {
        val registration = AtomicReference<PowerRegistration?>()
        val power = opened.add(SystemCapability.SuspendEvents, SystemCapability.SuspendDelay) {
            system.followPower { message, notification ->
                told(sink = sink, registration = registration, message = message, notification = notification)
            }
        }
        registration.set(power)
        observe(opened, sink)
        val _ = opened.add(SystemCapability.NetworkEvents) { system.followNetwork { path -> network(sink, path) } }
        val probe = isolated { system.preventSleep(SleepAssertion.IdleSystemSleep, PROBE) }.getOrNull()
        probe?.close()
        if (probe != null) opened.claim(SystemCapability.InhibitSleep, SystemCapability.InhibitIdle)
        if (probe != null) opened.claim(SystemCapability.InhibitDisplay)
        return MacosSource(system, opened)
    }

    private fun observe(opened: Opened, sink: SystemSink) {
        val zone = { system.timeZone()?.let(sink::zoneChanged) ?: Unit }
        val locale = { system.locale()?.let { found -> sink.localeChanged(readingOf(found)) } ?: Unit }
        val actions: Map<MacosNotification, () -> Unit> = mapOf(
            MacosNotification.Locked to { sink.locked(true) },
            MacosNotification.Unlocked to { sink.locked(false) },
            MacosNotification.Resigned to { sink.active(false) },
            MacosNotification.Became to { sink.active(true) },
            MacosNotification.PowerOff to { sink.shutdownPending {} },
            MacosNotification.Clock to sink::clockChanged,
            MacosNotification.Zone to zone,
            MacosNotification.ZoneDistributed to zone,
            MacosNotification.Locale to locale,
            MacosNotification.Languages to locale,
        )
        val readable = mapOf(
            SystemCapability.TimeZoneEvents to (isolated(system::timeZone).getOrNull() != null),
            SystemCapability.LocaleEvents to (isolated(system::locale).getOrNull() != null),
        )
        actions.forEach { [notification, action] ->
            val isReadable = readable[notification.capability] ?: true
            val _ = opened.add(notification.capability) {
                notification.takeIf { isReadable }?.run { system.observe(center, this.notification, action) }
            }
        }
    }

    private fun told(
        sink: SystemSink,
        registration: AtomicReference<PowerRegistration?>,
        message: PowerMessage,
        notification: Long,
    ) {
        when (message) {
            PowerMessage.WillSleep -> sink.suspending(deadline) { allow(registration, notification) }
            PowerMessage.CanSleep -> allow(registration, notification)
            PowerMessage.HasPoweredOn -> sink.resumed()
            PowerMessage.WillNotSleep, PowerMessage.WillRestart, PowerMessage.WillPowerOn -> Unit
        }
    }

    private fun allow(registration: AtomicReference<PowerRegistration?>, notification: Long) {
        val _ = registration.get()?.allow(notification)
    }

    private fun network(sink: SystemSink, path: NetworkPath) {
        val connectivity = Paths[path.status] ?: Connectivity.Unknown
        sink.connectivity(connectivity, path.isExpensive || path.isConstrained)
    }

    private companion object {
        val SLEEP_DEADLINE: Duration = 25.seconds
    }
}
