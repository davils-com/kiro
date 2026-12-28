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

package com.davils.kiro.application.core

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostOutcome
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.core.internal.Launch
import com.davils.kiro.application.core.internal.ProcessSlot
import com.davils.kiro.application.core.process.ApplicationProcess
import com.davils.kiro.application.core.translation.ApplicationTranslation
import com.davils.kiro.application.core.ui.ApplicationInterface
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.Shutdown
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.outcome.map
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private val INTERFACE: FailureOrigin = FailureOrigin.Component(kind = "application", name = "interface")

private const val RUN: String = "kaddon.host.run"

/**
 * An application of Kiro, as [kiro] describes it: a [host] of Kaddon with the coordinated [shutdown] and the [failures]
 * every application has.
 *
 * It has no lifecycle of its own: it starts and stops its [host], whose state is that of the application.
 *
 * Thread-safe.
 *
 * @property host the host of the addons of the application.
 * @property logger the root of every logger of the application, which writes nothing unless an addon brings a logging.
 * @property arguments the arguments the process was started with, as given to `kiro { }`; never logged.
 * @param launch starts the host, and gives it up once the application shuts down.
 * @param slot holds the tie of the application to its process.
 * @param interfaces the interface an addon shows the application with, if any.
 * @param translations the language an addon gives the application, if any.
 * @since 1.0.0
 */
public class Application internal constructor(
    public val host: Host,
    public val logger: Logger,
    public val arguments: List<String>,
    private val launch: Launch,
    private val slot: ProcessSlot,
    private val interfaces: Extensions<ApplicationInterface>,
    private val translations: Extensions<ApplicationTranslation>,
) {
    private val untranslated: StateFlow<Formats> = MutableStateFlow(Formats(Language.Root)).asStateFlow()

    /**
     * The coordinated shutdown of the application. A component registers its tasks here.
     *
     * @since 1.0.0
     */
    public val shutdown: Shutdown get() = host.shutdown

    /**
     * The failure handler of the application, for a failure that the application catches and wants reported.
     *
     * @since 1.0.0
     */
    public val failures: FailureHandler get() = host.failures

    /**
     * The tie of the application to its process, or `null` while no addon brings one. Once the shutdown ended the
     * process has been given back, but the tie is still found here, such as to end the process.
     *
     * @since 1.0.0
     */
    public val process: ApplicationProcess? get() = slot.process

    /**
     * The language and the formats the application speaks, as an addon such as `Translation` gives them through
     * [com.davils.kiro.application.core.translation.ApplicationTranslations]; without one those of
     * [com.davils.kiro.translation.core.locale.Language.Root], with which every message shows the text it was written
     * with.
     *
     * @since 1.0.0
     */
    public val formats: StateFlow<Formats>
        get() {
            val extension = translations.values.value.firstOrNull()
            return extension?.run { value.formats } ?: untranslated
        }

    /**
     * Starts the addons of the application, such as before the windows of a desktop application open.
     *
     * When it fails, every addon that had started is stopped again; the application still holds its logging and
     * its tie to the process until [stop] releases them.
     *
     * A shutdown that begins meanwhile gives the start up: the addon that starts is cancelled, every addon that had
     * started stops, and the result is [StartFailure.ShuttingDown]. Only an addon that blocks its thread holds that up.
     *
     * An addon may conclude the start instead, such as Instance in a second start of the application that handed its
     * arguments, files and links to the one that runs: then no later addon starts, every addon that started stops
     * again and the result is [HostOutcome.Concluded]. Nothing failed; the application only has to [stop] and end,
     * without showing anything.
     *
     * @return [HostOutcome.Running] once the application runs, [HostOutcome.Concluded] when an addon concluded the
     *   start, or why it does not run.
     * @since 1.0.0
     */
    public suspend fun start(): Outcome<HostOutcome, StartFailure> = launch.start()

    /**
     * Starts the application and waits until its shutdown ended. When the start fails, the shutdown runs at once and
     * the failure is returned; when an addon concludes the start, the shutdown runs at once as well and nothing is
     * shown.
     *
     * An addon that brings an [ApplicationInterface], such as `Navigation` with its `ui { }`, shows the application
     * meanwhile: what it shows during the start, its windows and what is left of them until the shutdown ended. When
     * the interface itself fails, its failure is reported to [failures], the application shuts down and the failure is
     * thrown on.
     *
     * @return the report of the shutdown, or why the application did not start.
     * @since 1.0.0
     */
    public suspend fun run(): Outcome<ShutdownReport, StartFailure> {
        val extension = interfaces.values.value.firstOrNull() ?: return unseen()
        val shown = attempted { extension.value.run(this) }
        shown.onFailure { failure ->
            failures.submit(failure, INTERFACE)
            val _ = stop()
        }
        return shown.getOrThrow()
    }

    /**
     * Shuts the application down and waits until the shutdown ended. A second call waits for the same shutdown. A start
     * that is still under way is given up, so nothing runs or starts once this returns.
     *
     * An addon whose stop fails or runs out of time makes the report unclean, with the exit code of a failure, and
     * reaches [failures] with its id. A report of a failure that could not be written in time does so as well.
     *
     * After a start that failed the shutdown has the exit code of a failure, unless [reason] names one.
     *
     * @param reason why the application stops.
     * @return the report of the shutdown.
     * @since 1.0.0
     */
    public suspend fun stop(reason: ShutdownReason = ShutdownReason.Requested()): ShutdownReport =
        host.stop(failedOf(reason) ?: reason)

    private fun failedOf(reason: ShutdownReason): ShutdownReason? {
        val requested = reason as? ShutdownReason.Requested ?: return null
        val isFailed = host.state.value == HostState.Failed && requested.exitCode == null
        return ShutdownReason.Requested(source = requested.source, exitCode = ExitCode.FAILURE).takeIf { isFailed }
    }

    private suspend fun unseen(): Outcome<ShutdownReport, StartFailure> {
        val outcome = start()
        val isRunning = outcome.getOrNull() == HostOutcome.Running
        if (isRunning) return Outcome.Success(shutdown.awaitTermination())
        val failed = ShutdownReason.Requested(source = RUN, exitCode = ExitCode.FAILURE)
        val report = stop(failed.takeIf { outcome is Outcome.Failure } ?: ShutdownReason.Requested(source = RUN))
        return outcome.map { _ -> report }
    }

    /**
     * Shows the identity and the state of the application.
     *
     * @return the application as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Application(${host.identity}, ${host.state.value})"
}
