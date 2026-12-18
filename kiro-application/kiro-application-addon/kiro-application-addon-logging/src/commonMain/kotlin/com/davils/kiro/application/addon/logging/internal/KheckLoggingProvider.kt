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

package com.davils.kiro.application.addon.logging.internal

import com.davils.kheck.core.LoggingBuilder
import com.davils.kheck.core.logging
import com.davils.kiro.application.core.logging.ApplicationLogging
import com.davils.kiro.application.core.logging.LoggingContext
import com.davils.kiro.application.core.logging.LoggingProvider
import com.davils.knot.shutdown.log.FailureLogging
import kotlin.time.Duration

internal class KheckLoggingProvider(
    private val failures: FailureLogging,
    private val closeTimeout: Duration,
    private val configure: LoggingBuilder.() -> Unit,
) : LoggingProvider {
    override fun open(context: LoggingContext): ApplicationLogging {
        val opened = logging(scope = context.scope, dispatcher = context.dispatcher) {
            clock = context.clock
            timeSource = context.timeSource
            configure()
        }
        return KheckLogging(
            logging = opened,
            registry = context.meters,
            failures = failures,
            closeTimeout = closeTimeout,
        )
    }
}
