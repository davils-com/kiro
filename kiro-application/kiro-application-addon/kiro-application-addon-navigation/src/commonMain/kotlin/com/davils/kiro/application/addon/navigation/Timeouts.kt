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

package com.davils.kiro.application.addon.navigation

import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val MESSAGE: String = "must be positive and at most 10 minutes"

/**
 * How long the code of the application may take for each step of a navigation, as [TimeoutsBuilder] describes it.
 *
 * A step that takes longer is cancelled and fails closed: a route guard or a leave guard with `TimedOut`, so the
 * navigation does not happen, and a handler of the close of an entry with a report to the telemetry, while the entry
 * closes anyway. A step that never suspends cannot be cancelled and is not bounded by its timeout.
 *
 * Immutable and thread-safe.
 *
 * @property guard how long one route guard may take; 5 seconds by default.
 * @property leave how long one leave guard may take, a question to the user included; 2 minutes by default.
 * @property close how long one handler of the close of an entry may take; 5 seconds by default.
 * @property pipeline how long one run of a pipeline of the navigation may take, its interceptors and the leave guards
 *   it waits for included; 3 minutes by default.
 * @property store how long one load or save of a [com.davils.kiro.application.addon.navigation.state.SnapshotStore]
 *   may take; 5 seconds by default.
 * @since 1.0.0
 */
public class Timeouts internal constructor(
    public val guard: Duration = DEFAULT_GUARD,
    public val leave: Duration = DEFAULT_LEAVE,
    public val close: Duration = DEFAULT_CLOSE,
    public val pipeline: Duration = DEFAULT_PIPELINE,
    public val store: Duration = DEFAULT_STORE,
) : Validatable {
    private val all: List<Duration> get() = listOf(guard, leave, close, pipeline, store)

    override fun ValidationScope.validate() {
        if (!isAllowed(guard)) fail(::guard, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
        if (!isAllowed(leave)) fail(::leave, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
        if (!isAllowed(close)) fail(::close, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
        if (!isAllowed(pipeline)) fail(::pipeline, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
        if (!isAllowed(store)) fail(::store, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
    }

    /**
     * Compares every timeout.
     *
     * @param other the object to compare with.
     * @return whether [other] has the same timeouts.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is Timeouts && other.all == all

    /**
     * Hashes every timeout.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = all.hashCode()

    /**
     * Shows every timeout.
     *
     * @return the timeouts as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "Timeouts(guard=$guard, leave=$leave, close=$close, pipeline=$pipeline, store=$store)"

    /**
     * The default timeouts.
     *
     * @since 1.0.0
     */
    public companion object {
        internal val DEFAULT_GUARD: Duration = 5.seconds
        internal val DEFAULT_LEAVE: Duration = 2.minutes
        internal val DEFAULT_CLOSE: Duration = 5.seconds
        internal val DEFAULT_PIPELINE: Duration = 3.minutes
        internal val DEFAULT_STORE: Duration = 5.seconds

        /**
         * The default timeouts: 5 seconds for a route guard, 2 minutes for a leave guard, 5 seconds for a handler
         * of the close of an entry, 3 minutes for a run of a pipeline and 5 seconds for the snapshot store.
         *
         * @since 1.0.0
         */
        public val DEFAULT: Timeouts = Timeouts()

        private fun isAllowed(timeout: Duration): Boolean = timeout.isPositive() && timeout <= Limits.MAX_TIMEOUT
    }
}
