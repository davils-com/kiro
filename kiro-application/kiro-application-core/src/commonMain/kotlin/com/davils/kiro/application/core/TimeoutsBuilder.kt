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

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Describes how long a plugin may take for each phase of its start. Each timeout must be positive and at most
 * [Limits.MAX_TIMEOUT].
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class TimeoutsBuilder internal constructor() : ValidatingBuilder<Timeouts>() {
    override val subject: String get() = "timeouts"

    /**
     * How long the start of one plugin may take; [DEFAULT_START] by default.
     *
     * @since 1.0.0
     */
    public var start: Duration = DEFAULT_START
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long the work one plugin declared for after the start may take; [DEFAULT_STARTED] by default.
     *
     * @since 1.0.0
     */
    public var started: Duration = DEFAULT_STARTED
        set(value) {
            checkOpen()
            field = value
        }

    override fun assemble(): Timeouts = Timeouts(start = start, started = started)

    /**
     * The defaults of the timeouts.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default timeout of the start of a plugin.
         *
         * @since 1.0.0
         */
        public val DEFAULT_START: Duration = 30.seconds

        /**
         * The default timeout of the work after the start of a plugin.
         *
         * @since 1.0.0
         */
        public val DEFAULT_STARTED: Duration = 30.seconds
    }
}
