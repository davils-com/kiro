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

package com.davils.kiro.application.core.internal

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.TelemetryBuilder
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.logging.ApplicationLogging
import com.davils.kiro.application.core.logging.LoggingContext
import com.davils.kiro.application.core.process.ApplicationProcess
import com.davils.kiro.application.core.process.ProcessContext
import com.davils.knot.failure.FailureHandler
import com.davils.knot.shutdown.Shutdown
import com.davils.knot.shutdown.ShutdownBuilder
import com.davils.knot.shutdown.shutdown
import com.davils.kollect.core.MeterRegistry
import com.davils.kollect.core.meterRegistry
import com.davils.konfetti.core.EventBus
import com.davils.konfetti.core.eventBus
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.identity.generator.UuidGenerator
import com.davils.kore.core.validation.violation.ViolationPath
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import com.davils.kaddon.core.kaddon as hostOf

private const val EVENTS_LOGGER: String = "events"

internal class Composition(
    private val plan: Plan,
    private val parent: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
) {
    private val scope: CoroutineScope =
        CoroutineScope(parent.coroutineContext + SupervisorJob(parent.coroutineContext[Job]))
    private var name: String = ShutdownBuilder.DEFAULT_NAME
    private var logging: ApplicationLogging = SilentLogging
    private var process: ApplicationProcess? = null
    private var handler: FailureHandler? = null
    private var host: Host? = null
    private var isFinished: Boolean = false

    val refusals: Refusals = Refusals()

    fun compose(instances: UuidGenerator<UuidV7>) {
        var wiring: Wiring? = null
        host = refusals.contained(ViolationPath.ROOT) {
            hostOf(scope = scope, dispatcher = dispatcher, instances = instances) {
                declareIdentity()
                val wired = wired()
                wiring = wired
                describe(wired)
            }
        }
        val isMisplaced = host != null && plan.identity == null
        if (isMisplaced) refusals.add(path = ViolationPath.named(Plan.IDENTITY), problem = Problem.MISPLACED_IDENTITY)
        val wired = wiring ?: return
        if (refusals.isEmpty) ShutdownTasks(name = name, wiring = wired, refusals = refusals).register()
    }

    fun finish(): Application {
        val composed = checkNotNull(host) { "Only a valid description is finished" }
        isFinished = true
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { release(after = composed.shutdown) }
        ApplicationLog(logging.logger).assembled(host = composed, isBound = process != null)
        return Application(host = composed, logger = logging.logger, process = process)
    }

    fun settle() {
        if (isFinished) return
        releaseProcess()
        handler?.close()
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val _ = attempted { logging.close(logging.closeTimeout) }
            scope.cancel()
        }
    }

    private suspend fun release(after: Shutdown) {
        try {
            val _ = after.awaitTermination()
        } finally {
            releaseProcess()
            scope.cancel()
        }
    }

    private fun releaseProcess() {
        val released = isolated { process?.release() }
        released.onFailure(ApplicationLog(logging.logger)::releaseFailed)
    }

    private fun HostBuilder.declareIdentity() {
        val declare = plan.identity ?: return
        identity {
            declare()
            this@Composition.name = name
        }
    }

    private fun HostBuilder.wired(): Wiring {
        var wiring: Wiring? = null
        telemetry { wiring = wire() }
        return checkNotNull(wiring) { "The telemetry block runs at once" }
    }

    private fun HostBuilder.describe(wiring: Wiring) {
        val root = wiring.signals.logging.logger
        shutdown = wiring.shutdown
        logger = root
        plan.kaddon.invoke(this)
        refusals.reserve(
            block = Plan.KADDON,
            kept = mapOf("shutdown" to (shutdown === wiring.shutdown), "logger" to (logger === root)),
        )
    }

    private fun TelemetryBuilder.wire(): Wiring {
        plan.telemetry.invoke(this)
        refusals.reserve(block = Plan.TELEMETRY, kept = mapOf("failures" to (failures == null)))
        val signals = signals()
        val stopping = shutdownOf(signals)
        val bound = boundTo(stopping)
        process = bound
        val reporting = Reporting(
            plan = plan,
            signals = signals,
            stopping = stopping,
            process = bound,
            scope = scope,
            refusals = refusals,
        )
        handler = reporting.failures
        bound?.report(reporting.failures)
        events = signals.events
        meters = signals.meters
        failures = reporting.failures
        return Wiring(signals = signals, shutdown = stopping, failures = reporting.failures)
    }

    private fun TelemetryBuilder.signals(): Signals {
        val registry = meters ?: meterRegistry(clock = clock, timeSource = timeSource)
        logging = openedLogging(registry)
        return Signals(telemetry = this, meters = registry, logging = logging, events = events ?: ownEvents())
    }

    private fun TelemetryBuilder.openedLogging(registry: MeterRegistry): ApplicationLogging {
        val provider = plan.logging ?: return SilentLogging
        val context = LoggingContext(
            scope = scope,
            dispatcher = dispatcher,
            meters = registry,
            clock = clock,
            timeSource = timeSource,
        )
        return refusals.contained(ViolationPath.named(Plan.LOGGING)) { provider.open(context) } ?: SilentLogging
    }

    private fun TelemetryBuilder.ownEvents(): EventBus {
        val source = timeSource
        val root = logging.logger
        val branch = isolated { root.child(EVENTS_LOGGER) }.getOrDefault(Logger.None)
        return eventBus(scope) {
            timeSource = source
            logging { logger = branch }
        }
    }

    private fun shutdownOf(signals: Signals): Shutdown {
        val path = ViolationPath.named(Plan.SHUTDOWN)
        val ownName = ViolationPath.named("name")
        val declared = refusals.contained(path = path, isShown = { violation -> violation.path != ownName }) {
            shutdown(parent) { declare(signals) }
        }
        return declared ?: shutdown(parent)
    }

    private fun ShutdownBuilder.declare(signals: Signals) {
        val declaredName = this@Composition.name
        name = declaredName
        events = signals.events
        meters = signals.meters
        tracer = signals.tracer
        clock = signals.clock
        timeSource = signals.timeSource
        logging {
            logger = signals.logging.logger
            failures = signals.logging.failures
        }
        plan.shutdown.invoke(this)
        refusals.reserve(
            block = Plan.SHUTDOWN,
            kept = mapOf(
                "name" to (name == declaredName),
                "events" to (events === signals.events),
                "meters" to (meters === signals.meters),
                "tracer" to (tracer === signals.tracer),
                "clock" to (clock === signals.clock),
                "timeSource" to (timeSource === signals.timeSource),
            ),
        )
    }

    private fun boundTo(shutdown: Shutdown): ApplicationProcess? {
        val provider = plan.process ?: return null
        val context = ProcessContext(shutdown) { property ->
            refusals.reserve(block = Plan.PROCESS, kept = mapOf(property to false))
        }
        return refusals.contained(ViolationPath.named(Plan.PROCESS)) { provider.bind(context) }
    }
}
