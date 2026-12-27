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
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationSource
import com.davils.kiro.application.core.activation.Limits
import com.davils.kiro.application.core.logging.LoggingContext
import com.davils.kiro.application.core.process.ProcessContext
import com.davils.knot.failure.FailureHandler
import com.davils.knot.shutdown.Shutdown
import com.davils.knot.shutdown.ShutdownBuilder
import com.davils.knot.shutdown.shutdown
import com.davils.kollect.core.meterRegistry
import com.davils.konfetti.core.EventBus
import com.davils.konfetti.core.eventBus
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.identity.generator.UuidGenerator
import com.davils.kore.core.validation.violation.ViolationPath
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import com.davils.kaddon.core.kaddon as hostOf

private const val EVENTS_LOGGER: String = "events"

internal class Composition(
    private val plan: Plan,
    private val parent: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
    arguments: List<String>,
) {
    private val scope: CoroutineScope =
        CoroutineScope(parent.coroutineContext + SupervisorJob(parent.coroutineContext[Job]))
    private var host: Host? = null
    private val stopping: HostDispatcher = HostDispatcher(
        source = HostDispatcher.sourceOf(context = parent.coroutineContext, fallback = dispatcher),
        isStarting = false,
        found = { host },
    )
    private var name: String = ShutdownBuilder.DEFAULT_NAME
    private val relay: LogRelay = LogRelay()
    private val log: ApplicationLog = ApplicationLog(relay.logger)
    private val isBounded: Boolean = Limits.isBounded(arguments)
    private val points: ApplicationPoints = ApplicationPoints(launchOf(arguments.takeIf { isBounded }.orEmpty()))
    private val sinks: SinkRelay = SinkRelay(log)
    private var logging: LoggingSlot? = null
    private var process: ProcessSlot? = null
    private var handler: FailureHandler? = null
    private var isFinished: Boolean = false

    val refusals: Refusals = Refusals()

    fun compose(instances: UuidGenerator<UuidV7>) {
        if (!isBounded) refusals.add(path = ViolationPath.named(ARGUMENTS), problem = Problem.UNBOUNDED_ARGUMENTS)
        var wiring: Wiring? = null
        host = refusals.contained(ViolationPath.ROOT) {
            hostOf(scope = scope, dispatcher = dispatcher, instances = instances) {
                declareIdentity()
                val wired = wired()
                wiring = wired
                install(points.addon)
                describe(wired)
            }
        }
        val isMisplaced = host != null && plan.identity == null
        if (isMisplaced) refusals.add(path = ViolationPath.named(Plan.IDENTITY), problem = Problem.MISPLACED_IDENTITY)
        wiring?.takeIf { refusals.isEmpty }?.let(::extended)
    }

    fun finish(): Application {
        val composed = checkNotNull(host) { UNFINISHED }
        val bound = checkNotNull(process) { UNFINISHED }
        isFinished = true
        points.belongTo(composed)
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { release(after = composed.shutdown) }
        follow(composed.shutdown)
        log.assembled(host = composed, isBound = bound.process != null)
        return Application(
            host = composed,
            launch = Launch(host = composed, log = log),
            logger = relay.logger,
            arguments = points.launch.arguments,
            slot = bound,
            interfaces = points.interfaces,
            translations = points.translations,
        )
    }

    fun settle() {
        if (isFinished) return
        process?.release()
        handler?.close()
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            logging?.close()
            scope.cancel()
        }
    }

    private fun extended(wiring: Wiring) {
        val signals = wiring.signals
        val context = LoggingContext(
            scope = scope,
            dispatcher = dispatcher,
            meters = signals.meters,
            clock = signals.clock,
            timeSource = signals.timeSource,
        )
        val writing = LoggingSlot(relay = relay, log = log, context = context)
        val tied = ProcessSlot(log = log, context = ProcessContext(wiring.shutdown), failures = wiring.failures)
        logging = writing
        process = tied
        sinks.use(points.sinks.values.value)
        val isLogged = contribute(points.loggings, writing::open)
        if (!isLogged) relay.detach()
        val _ = contribute(points.processes, tied::bind)
        val _ = contribute(points.interfaces) { shown -> shown.check(checkNotNull(host) { UNFINISHED }) }
        if (refusals.isEmpty) concluding(wiring, writing)
    }

    private fun concluding(wiring: Wiring, logging: LoggingSlot) {
        val stops = AddonStops(wiring.failures)
        val tasks = ShutdownTasks(name = name, wiring = wiring, refusals = refusals, log = log)
        tasks.register(logging, stops)
        if (!refusals.isEmpty) return
        stops.follow(host = checkNotNull(host) { UNFINISHED }, events = wiring.signals.events)
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { tasks.flushing.follow() }
    }

    private fun <T : Any> contribute(extensions: Extensions<T>, use: (T) -> Unit): Boolean {
        val extension = extensions.values.value.firstOrNull() ?: return false
        val path = ViolationPath.named(ADDONS).key(extension.addon.value)
        return refusals.contained(path) { use(extension.value) } != null
    }

    private fun follow(shutdown: Shutdown) {
        val _ = scope.launch {
            points.loggings.values.collect { found ->
                if (!shutdown.isStarted) logging?.follow(found.firstOrNull()?.value)
            }
        }
        val _ = scope.launch {
            points.sinks.values.collect { found ->
                if (!shutdown.isStarted) sinks.use(found)
            }
        }
        val _ = scope.launch {
            points.processes.values.collect { found ->
                if (!shutdown.isStarted) process?.follow(found.firstOrNull()?.value)
            }
        }
    }

    private suspend fun release(after: Shutdown) {
        try {
            val report = after.awaitTermination()
            process?.ended(report)
        } finally {
            process?.release()
            scope.cancel()
        }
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
        val root = wiring.signals.logger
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
        val reporting = Reporting(
            plan = plan,
            signals = signals,
            stopping = stopping,
            scope = scope,
            refusals = refusals,
            relay = sinks,
            log = log,
        )
        handler = reporting.failures
        events = signals.events
        meters = signals.meters
        failures = reporting.failures
        return Wiring(signals = signals, shutdown = stopping, failures = reporting.failures)
    }

    private fun TelemetryBuilder.signals(): Signals = Signals(
        telemetry = this,
        meters = meters ?: meterRegistry(clock = clock, timeSource = timeSource),
        events = events ?: ownEvents(),
        logger = relay.logger,
        failureDetail = plan.failureDetail,
    )

    private fun TelemetryBuilder.ownEvents(): EventBus {
        val source = timeSource
        val branch = relay.logger.child(EVENTS_LOGGER)
        return eventBus(scope) {
            timeSource = source
            logging { logger = branch }
        }
    }

    private fun shutdownOf(signals: Signals): Shutdown {
        val path = ViolationPath.named(Plan.SHUTDOWN)
        val ownName = ViolationPath.named("name")
        val declared = refusals.contained(path = path, isShown = { violation -> violation.path != ownName }) {
            shutdown(parent + stopping) { declare(signals) }
        }
        return declared ?: shutdown(parent + stopping)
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
            logger = signals.logger
            failures = signals.failureDetail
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

    private companion object {
        const val ADDONS: String = "addons"
        const val ARGUMENTS: String = "arguments"
        const val UNFINISHED: String = "Only a valid description is finished"

        fun launchOf(arguments: List<String>): Activation = Activation(ActivationSource.Launch, arguments)
    }
}
