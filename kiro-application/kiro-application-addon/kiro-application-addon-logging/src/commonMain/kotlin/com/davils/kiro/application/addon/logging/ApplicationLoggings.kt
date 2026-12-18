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

package com.davils.kiro.application.addon.logging

import com.davils.kheck.core.LoggingBuilder
import com.davils.kiro.application.addon.logging.internal.KheckLoggingProvider
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.knot.shutdown.log.FailureLogging
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Enables the logging of the application and runs it with kheck: the application, its shutdown, its failure handler,
 * its event bus, its host and every addon write through it.
 *
 * ```
 * kiro {
 *     identity { … }
 *     logging {
 *         level = LogLevel.Info
 *         console()
 *     }
 *     kaddon { … }
 * }
 * ```
 *
 * The logging opens before everything that logs and closes as the last task of the shutdown, after the host and every
 * flushing task the application declares. Only the record with which the shutdown reports its own end comes later and
 * is dropped; the report of the shutdown holds the same. kheck runs on the dispatcher, with the clocks and in the scope
 * of the application, which also takes its meters.
 *
 * The problems of [block] are reported under `logging`, together with every other problem of the application.
 *
 * @param failures how much of a failure the shutdown and the failure handler show: by default only its type, because
 *   the message of a failure may hold secrets or personal data.
 * @param closeTimeout the longest wait for the sinks when the application ends; above zero and finite.
 * @param block configures the logging: its levels, its sinks and its masking.
 * @since 1.0.0
 */
public fun ApplicationBuilder.logging(
    failures: FailureLogging = FailureLogging.Type,
    closeTimeout: Duration = 5.seconds,
    block: LoggingBuilder.() -> Unit,
) {
    logging(KheckLoggingProvider(failures = failures, closeTimeout = closeTimeout, configure = block))
}
