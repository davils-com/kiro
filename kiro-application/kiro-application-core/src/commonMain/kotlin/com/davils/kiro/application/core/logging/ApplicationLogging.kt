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

package com.davils.kiro.application.core.logging

import com.davils.knot.shutdown.log.FailureLogging
import com.davils.kore.kheck.Logger
import kotlin.time.Duration

/**
 * The open logging of an application, as a [LoggingProvider] opened it.
 *
 * @since 1.0.0
 */
public interface ApplicationLogging {
    /**
     * The root of every logger of the application.
     *
     * @since 1.0.0
     */
    public val logger: Logger

    /**
     * How much of a failure the shutdown and the failure handler show in the log.
     *
     * @since 1.0.0
     */
    public val failures: FailureLogging

    /**
     * The longest the application waits for [close] in its shutdown; above zero and finite.
     *
     * @since 1.0.0
     */
    public val closeTimeout: Duration

    /**
     * Writes what is waiting and closes the logging. The application calls it as the last task of its shutdown, after
     * its host and every task of the application that flushes ended, or when its description is refused.
     *
     * @param timeout the longest wait, never longer than the shutdown still has.
     * @since 1.0.0
     */
    public suspend fun close(timeout: Duration)
}
