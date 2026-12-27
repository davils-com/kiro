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

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.InhibitResult
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SuspendTask
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.application.addon.system.SystemConfiguration
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemSession
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.concurrent.Volatile
import kotlin.time.Duration

internal class SystemSessionImpl(
    private val context: AddonContext,
    configuration: SystemConfiguration,
    private val platform: SystemPlatform,
    tasks: Extensions<SuspendTask>,
    overlays: Extensions<SystemOverlay>,
) : SystemSession {
    private val scope: CoroutineScope = childOf(context.scope)
    private val telemetry: SystemTelemetry = SystemTelemetry(context)
    private val rules: Rules = Rules(configuration, overlays, telemetry)
    private val hold: ShutdownHold = ShutdownHold(context, rules)
    private val sink: SignalSink = SignalSink { release -> val _ = hold.take(release) }
    private val timekeeper: Timekeeper = Timekeeper(context.clock, context.timeSource)
    private val publisher: Publisher = Publisher(rules, telemetry)
    private val inhibitors: Inhibitors =
        Inhibitors(scope = scope, timeSource = context.timeSource, telemetry = telemetry, rules = rules)
    private val observer: Observer = Observer(
        scope = scope,
        hold = hold,
        sink = sink,
        timekeeper = timekeeper,
        rules = rules,
        parts = ObserverParts(telemetry, publisher, SuspendRunner(scope, tasks, telemetry)),
        window = configuration.dedupeWindow,
    )

    @Volatile
    private var source: PlatformSource = EmptySource

    override val events: Flow<SystemEvent> get() = publisher.events

    override val connectivity: StateFlow<Connectivity> = observer.network.asStateFlow()

    override val locales: StateFlow<List<LanguageTag>> = observer.languages.asStateFlow()

    override val capabilities: Set<SystemCapability> get() = source.capabilities + SystemCapability.Detector

    override suspend fun inhibit(
        holder: AddonId,
        kind: Inhibition,
        reason: InhibitReason,
        timeout: Duration,
    ): InhibitResult = inhibitors.inhibit(holder = holder, kind = kind, reason = reason, timeout = timeout)

    suspend fun open() {
        var isOpen = false
        try {
            val _ = withTimeoutOrNull(Limits.OPEN_TIMEOUT) {
                attempted { source = platform.open(sink, scope, context.host.name) }
            }
            if (source === EmptySource) telemetry.openFailed()
            inhibitors.attach(source)
            val _ = observer.start(source)
            val _ = followRules()
            telemetry.opened(capabilities)
            isOpen = true
        } finally {
            if (!isOpen) withContext(NonCancellable) { close() }
        }
    }

    fun health(): HealthStatus = telemetry.health()

    suspend fun close() {
        withContext(NonCancellable) {
            inhibitors.close()
            sink.close()
            scope.cancel()
            hold.whenOver { val _ = isolated { source.close() } }
        }
    }

    override fun toString(): String = "SystemSession(capabilities=${capabilities.size}, $inhibitors)"

    private fun followRules(): Job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
        rules.changes().collect(inhibitors::follow)
    }

    private companion object {
        fun childOf(scope: CoroutineScope): CoroutineScope {
            val parent = scope.coroutineContext
            return CoroutineScope(parent + SupervisorJob(parent[Job]))
        }
    }
}
