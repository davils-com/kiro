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

package com.davils.kiro.application.core

import com.davils.kiro.application.core.internal.plugin.Assembled
import com.davils.kiro.application.core.internal.plugin.Instances
import com.davils.kiro.application.core.internal.plugin.Lookup
import com.davils.kiro.application.core.internal.plugin.PluginPipeline
import com.davils.kiro.application.core.internal.plugin.StartedPlugin
import com.davils.kiro.application.core.plugin.Plugin
import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.failure.failures
import com.davils.knot.shutdown.Shutdown
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.ShutdownRegistration
import com.davils.knot.shutdown.eventBus
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.knot.shutdown.shutdown
import com.davils.kollect.core.MeterRegistry
import com.davils.kollect.core.meterRegistry
import com.davils.konfetti.core.EventBus
import com.davils.konfetti.core.eventBus
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

/**
 * An application assembled from plugins, as [kiro] describes it.
 *
 * The plugins start one after another in the order of their dependencies, each on the dispatcher of the application,
 * within [Timeouts.start], and with a scope of its own whose failures stay with the plugin: a coroutine of a plugin
 * that fails is reported to [failures], published as [ApplicationEvent.PluginFailed] and logged, and the application
 * keeps running. Once every plugin started, the work every plugin declared with
 * [com.davils.kiro.application.core.plugin.PluginSetup.started] runs within [Timeouts.started], and the application is
 * [ApplicationState.Running]. When a start fails or runs out of time, every plugin that already started is stopped
 * again in the reverse order, and the application is [ApplicationState.Failed].
 *
 * The coordinated [shutdown] stops the application in the phases of Knot: it announces the stop, runs the tasks of the
 * plugins, drains and closes the event bus and the failure handler the application created, and finally cancels the
 * scope of every plugin in the reverse order of their start.
 *
 * Thread-safe. [start] runs once; a second call and a call during the shutdown are refused.
 *
 * @since 1.0.0
 */
public class Application internal constructor(
    configuration: ApplicationConfiguration,
    scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
) {
    private val applicationScope: CoroutineScope =
        CoroutineScope(scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job]))
    private val telemetry: Telemetry = configuration.telemetry
    private val timeouts: Timeouts = configuration.timeouts
    private val order: List<Assembled<*, *>> = configuration.order
    private val instances: Instances = Instances()
    private val started: MutableList<StartedPlugin> = mutableListOf()
    private val lock: Mutex = Mutex()
    private val stateFlow: MutableStateFlow<ApplicationState> = MutableStateFlow(ApplicationState.Created)

    /**
     * The identity of the application.
     *
     * @since 1.0.0
     */
    public val identity: ApplicationIdentity = configuration.applicationIdentity

    private val log: ApplicationLog = ApplicationLog(root = telemetry.logger, identity = identity)

    /**
     * The event bus of the application: the one [TelemetryBuilder.events] names, or one the application created and
     * closes in its shutdown.
     *
     * @since 1.0.0
     */
    public val events: EventBus = telemetry.events ?: eventBus(applicationScope)

    /**
     * The meters of the application: the registry [TelemetryBuilder.meters] names, or one of its own.
     *
     * @since 1.0.0
     */
    public val meters: MeterRegistry =
        telemetry.meters ?: meterRegistry(clock = telemetry.clock, timeSource = telemetry.timeSource)

    /**
     * The coordinated shutdown of the application: the one [ApplicationBuilder.shutdown] names, or one of its own.
     * The application never installs it in the process; that is left to the caller.
     *
     * @since 1.0.0
     */
    public val shutdown: Shutdown = configuration.shutdown ?: shutdown(applicationScope) {
        name = identity.name
        events = this@Application.events
        meters = this@Application.meters
        tracer = telemetry.tracer
        clock = telemetry.clock
        timeSource = telemetry.timeSource
        logging { logger = telemetry.logger }
    }

    /**
     * The failure handler of the application, to which every failure of a coroutine of a plugin is reported: the one
     * [TelemetryBuilder.failures] names, or one the application created, which shuts the application down on a fatal
     * failure and is drained and closed in its shutdown.
     *
     * @since 1.0.0
     */
    public val failures: FailureHandler = telemetry.failures ?: failures(applicationScope) {
        events = this@Application.events
        meters = this@Application.meters
        tracer = telemetry.tracer
        clock = telemetry.clock
        shutdown = this@Application.shutdown
        logging { logger = telemetry.logger }
    }

    private val emitter: Emitter<ApplicationEvent> = Emitter(events, ApplicationEvent.TOPIC)

    private val lookup: Lookup = Lookup(order.map { assembled -> assembled.plugin }, instances)

    /**
     * The state of the application.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<ApplicationState> = stateFlow.asStateFlow()

    /**
     * The names of the installed plugins, in the order they start.
     *
     * @since 1.0.0
     */
    public val plugins: List<String> = lookup.installed

    init {
        val isOwningEvents = telemetry.events == null
        val isOwningFailures = telemetry.failures == null
        val registration = shutdown.register {
            announce { task(ANNOUNCE_TASK) { action { announce() } } }
            flush { task(FLUSH_TASK) { action { finish() } } }
            if (isOwningEvents) eventBus(bus = events, name = EVENTS_TASK)
            if (isOwningFailures) failures(handler = failures, name = FAILURES_TASK)
        }
        registration.getOrThrow()
    }

    /**
     * Starts every plugin, as the description of this class explains.
     *
     * When the caller is cancelled during the start, every plugin that already started is stopped again, the
     * application is [ApplicationState.Failed] and the cancellation is rethrown.
     *
     * @return success once the application is running, or why it is not.
     * @since 1.0.0
     */
    public suspend fun start(): Outcome<Unit, StartFailure> = lock.withLock {
        val refusal = refusalOf()
        if (refusal != null) return@withLock Outcome.Failure(refusal)
        try {
            launch()
        } catch (cancelled: CancellationException) {
            withdraw()
            stateFlow.value = ApplicationState.Failed
            throw cancelled
        }
    }

    /**
     * Shuts the application down through its coordinated [shutdown] and waits until the shutdown ended. A second
     * call waits for the same shutdown.
     *
     * @param reason why the application stops.
     * @return the report of the shutdown.
     * @since 1.0.0
     */
    public suspend fun stop(reason: ShutdownReason = ShutdownReason.Requested()): ShutdownReport =
        shutdown.initiate(reason)

    /**
     * Returns the instance of a started plugin of this application.
     *
     * @param I the instance of the plugin.
     * @param plugin the plugin.
     * @return its instance, or null when the plugin is not installed or not started.
     * @since 1.0.0
     */
    public fun <I : Any> plugin(plugin: Plugin<*, *, I>): I? = lookup.find(plugin)

    override fun toString(): String = "Application($identity, ${stateFlow.value})"

    private fun refusalOf(): StartFailure? {
        if (shutdown.isStarted) return StartFailure.ShuttingDown
        val isFirst = stateFlow.compareAndSet(expect = ApplicationState.Created, update = ApplicationState.Starting)
        return StartFailure.AlreadyStarted.takeUnless { isFirst }
    }

    private suspend fun launch(): Outcome<Unit, StartFailure> {
        val mark = telemetry.timeSource.markNow()
        val failure = order.firstNotNullOfOrNull { assembled -> startOf(assembled) } ?: afterStart()
        if (failure != null) {
            withdraw()
            stateFlow.value = ApplicationState.Failed
            val _ = emitter.emit { ApplicationEvent.StartFailed(identity, failure) }
            log.startFailed(failure)
            return Outcome.Failure(failure)
        }
        stateFlow.value = ApplicationState.Running
        val _ = emitter.emit { ApplicationEvent.Started(identity, plugins) }
        log.started(plugins = plugins.size, elapsed = mark.elapsedNow())
        return Outcome.Success(Unit)
    }

    private suspend fun startOf(assembled: Assembled<*, *>): StartFailure? {
        if (shutdown.isStarted) return StartFailure.ShuttingDown
        assembled.bind(instances)
        val pluginJob = SupervisorJob(applicationScope.coroutineContext[Job])
        val pluginScope = pluginScopeOf(assembled.name, pluginJob)
        val pipeline = pipelineOf(assembled.name, pluginScope)
        val failure = timed(assembled.name, StartPhase.Start, timeouts.start) { assembled.start(pipeline, instances) }
        if (failure != null) pluginJob.cancel()
        return failure ?: registered(StartedPlugin.Unregistered(assembled, pipeline, pluginScope))
    }

    private fun registered(plugin: StartedPlugin.Unregistered): StartFailure? {
        val registration = plugin.assembled.register(shutdown, instances)
        started += plugin.registeredWith(registration)
        val refused = registration as? ShutdownRegistration.Refused
        return refused?.let { StartFailure.ShutdownRefused(plugin.assembled.name) }
    }

    private suspend fun afterStart(): StartFailure? = started.toList().firstNotNullOfOrNull { plugin ->
        val name = plugin.assembled.name
        timed(name, StartPhase.Started, timeouts.started) { plugin.assembled.started(plugin.pipeline) }
    }

    private suspend fun timed(
        plugin: String,
        phase: StartPhase,
        timeout: Duration,
        block: suspend () -> Result<Unit>,
    ): StartFailure? {
        val outcome = withTimeoutOrNull(timeout) { withContext(dispatcher) { block() } }
            ?: return StartFailure.TimedOut(plugin = plugin, phase = phase, timeout = timeout)
        return outcome.exceptionOrNull()?.let { cause -> StartFailure.PluginFailed(plugin = plugin, cause = cause) }
    }

    private fun pluginScopeOf(plugin: String, job: Job): CoroutineScope {
        val reporting = failures.coroutineHandler(FailureOrigin.Component(kind = PLUGIN_ORIGIN, name = plugin))
        val handler = CoroutineExceptionHandler { context, cause ->
            val _ = isolated { reporting.handleException(context, cause) }
            val _ = emitter.emit { ApplicationEvent.PluginFailed(identity, plugin, cause) }
            log.pluginFailed(plugin, cause)
        }
        return CoroutineScope(applicationScope.coroutineContext + job + CoroutineName(plugin) + handler)
    }

    private fun pipelineOf(plugin: String, pluginScope: CoroutineScope): PluginPipeline = PluginPipeline(
        identity = identity,
        scope = pluginScope,
        dispatcher = dispatcher,
        events = events,
        meters = meters,
        tracer = telemetry.tracer,
        clock = telemetry.clock,
        timeSource = telemetry.timeSource,
        entropy = telemetry.entropy,
        shutdown = shutdown,
        failures = failures,
        logger = log.pluginLogger(plugin),
        plugins = lookup,
    )

    private fun withdraw() {
        started.asReversed().forEach(StartedPlugin::withdraw)
        started.clear()
        instances.clear()
    }

    private fun announce() {
        val isRunning = stateFlow.compareAndSet(expect = ApplicationState.Running, update = ApplicationState.Stopping)
        if (!isRunning) return
        val _ = emitter.emit { ApplicationEvent.Stopping(identity) }
        log.stopping()
    }

    private suspend fun finish() {
        lock.withLock {
            started.asReversed().forEach(StartedPlugin::cancel)
            started.clear()
            stateFlow.update { current -> current.takeIf { found -> found == ApplicationState.Failed } ?: STOPPED }
            log.stopped()
        }
    }

    private companion object {
        private const val ANNOUNCE_TASK: String = "kiro.application.announce"
        private const val FLUSH_TASK: String = "kiro.application.finish"
        private const val EVENTS_TASK: String = "kiro.events"
        private const val FAILURES_TASK: String = "kiro.failures"
        private const val PLUGIN_ORIGIN: String = "plugin"
        private val STOPPED: ApplicationState = ApplicationState.Stopped
    }
}
