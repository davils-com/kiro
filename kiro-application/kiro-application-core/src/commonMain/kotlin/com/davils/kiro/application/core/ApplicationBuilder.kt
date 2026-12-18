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

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.HostIdentityBuilder
import com.davils.kaddon.core.TelemetryBuilder
import com.davils.kiro.application.core.internal.Plan
import com.davils.kiro.application.core.internal.Problem
import com.davils.kiro.application.core.internal.Refusals
import com.davils.kiro.application.core.logging.LoggingProvider
import com.davils.kiro.application.core.process.ProcessProvider
import com.davils.knot.failure.FailureHandlerBuilder
import com.davils.knot.shutdown.ShutdownBuilder
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.validation.violation.ViolationPath

/**
 * Describes an application for [kiro]. Every block is declared at most once, and only [identity] is required.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ApplicationBuilder internal constructor() : ValidatingBuilder<ApplicationConfiguration>() {
    private val declared: MutableSet<String> = mutableSetOf()

    internal val plan: Plan = Plan()

    override val subject: String get() = "application"

    /**
     * Declares the identity of the application, which its host, its shutdown and its telemetry carry; required.
     *
     * @param block the identity.
     * @since 1.0.0
     */
    public fun identity(block: HostIdentityBuilder.() -> Unit) {
        once(Plan.IDENTITY) { plan.identity = block }
    }

    /**
     * Declares the event bus, the meters, the tracer, the clocks and the randomness of the application. The shutdown,
     * the failure handler and every addon share them; a bus and meters that are not set are created and closed by the
     * application. The failure handler is declared with [failure], never here.
     *
     * @param block the telemetry.
     * @since 1.0.0
     */
    public fun telemetry(block: TelemetryBuilder.() -> Unit) {
        once(Plan.TELEMETRY) { plan.telemetry = block }
    }

    /**
     * Enables the logging of the application through [provider]; without one the application writes no log. An
     * application calls `logging { }` of `kiro-application-addon-logging` instead, which runs kheck.
     *
     * @param provider opens the logging.
     * @since 1.0.0
     */
    public fun logging(provider: LoggingProvider) {
        once(Plan.LOGGING) { plan.logging = provider }
    }

    /**
     * Tunes the coordinated shutdown of the application: its budgets, its exit codes and the tasks of the application.
     * Its name, its telemetry and its logging are those of the application and cannot be changed here.
     *
     * @param block the shutdown.
     * @since 1.0.0
     */
    public fun shutdown(block: ShutdownBuilder.() -> Unit) {
        once(Plan.SHUTDOWN) { plan.shutdown = block }
    }

    /**
     * Ties the application to what it runs in through [provider]; without one the application touches nothing outside
     * of itself. An application calls `process { }` of `kiro-application-addon-process` instead, which ties it to the
     * process of the JVM or to the window of the browser.
     *
     * @param provider makes the tie.
     * @since 1.0.0
     */
    public fun process(provider: ProcessProvider) {
        once(Plan.PROCESS) { plan.process = provider }
    }

    /**
     * Tunes the failure handler of the application: which failures are fatal or ignored, its storm protection and the
     * sinks of its crash reports. Its telemetry, its logging and the shutdown a fatal failure runs are those of the
     * application and cannot be changed here.
     *
     * @param block the failure handler.
     * @since 1.0.0
     */
    public fun failure(block: FailureHandlerBuilder.() -> Unit) {
        once(Plan.FAILURE) { plan.failure = block }
    }

    /**
     * Describes the host of the application: the addons it starts with, their settings, the services it offers them and
     * its timeouts and limits. Its identity, its telemetry, its logger and its shutdown are those of the application
     * and cannot be changed here.
     *
     * @param block the host.
     * @since 1.0.0
     */
    public fun kaddon(block: HostBuilder.() -> Unit) {
        once(Plan.KADDON) { plan.kaddon = block }
    }

    internal fun refuse(refusals: Refusals) {
        refusals.all.forEach { refusal -> adopt(violations = refusal.violations, path = refusal.path) }
    }

    override fun assemble(): ApplicationConfiguration = ApplicationConfiguration(
        isLogged = plan.logging != null,
        isBound = plan.process != null,
    )

    private fun once(name: String, declare: () -> Unit) {
        checkOpen()
        if (declared.add(name)) return declare()
        adopt(violations = Problem.REPEATED.violations, path = ViolationPath.named(name))
    }
}
