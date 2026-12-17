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

import com.davils.knot.failure.FailureHandler
import com.davils.kollect.core.MeterRegistry
import com.davils.kollect.core.trace.Tracer
import com.davils.konfetti.core.EventBus
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.random.Entropy
import com.davils.kore.core.random.SecureEntropy
import com.davils.kore.kheck.Logger
import kotlin.time.Clock
import kotlin.time.TimeSource

/**
 * Describes the telemetry of an application. Every value has a default, so an application without this block reports
 * through an event bus, meters and a failure handler of its own and logs nothing.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class TelemetryBuilder internal constructor() : ValidatingBuilder<Telemetry>() {
    override val subject: String get() = "telemetry"

    /**
     * The event bus the application and its plugins publish to; `null`, the default, for one the application creates
     * and closes in its shutdown.
     *
     * @since 1.0.0
     */
    public var events: EventBus? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The meters of the application; `null`, the default, for a registry of its own.
     *
     * @since 1.0.0
     */
    public var meters: MeterRegistry? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The tracer of the application; [Tracer.None] by default.
     *
     * @since 1.0.0
     */
    public var tracer: Tracer = Tracer.None
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The clock of the application; [Clock.System] by default.
     *
     * @since 1.0.0
     */
    public var clock: Clock = Clock.System
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The time source of the application; [TimeSource.Monotonic] by default.
     *
     * @since 1.0.0
     */
    public var timeSource: TimeSource.WithComparableMarks = TimeSource.Monotonic
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The secure randomness of the application; [SecureEntropy] by default.
     *
     * @since 1.0.0
     */
    public var entropy: Entropy = SecureEntropy
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The failure handler every failure of a coroutine of a plugin is reported to; `null`, the default, for one the
     * application creates, which shuts the application down on a fatal failure.
     *
     * @since 1.0.0
     */
    public var failures: FailureHandler? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The logger of the application, of the shutdown and of the failure handler it creates, and the root of the
     * loggers of its plugins; [Logger.None] by default.
     *
     * @since 1.0.0
     */
    public var logger: Logger = Logger.None
        set(value) {
            checkOpen()
            field = value
        }

    override fun assemble(): Telemetry = Telemetry(
        events = events,
        meters = meters,
        tracer = tracer,
        clock = clock,
        timeSource = timeSource,
        entropy = entropy,
        failures = failures,
        logger = logger,
    )
}
