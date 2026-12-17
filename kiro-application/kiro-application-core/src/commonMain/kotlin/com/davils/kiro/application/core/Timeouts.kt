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

import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.time.Duration

/**
 * How long a plugin may take for each phase of its start, as [TimeoutsBuilder] describes it.
 *
 * Immutable and thread-safe.
 *
 * @property start how long the start of one plugin may take.
 * @property started how long the work one plugin declared for after the start may take.
 * @since 1.0.0
 */
public class Timeouts internal constructor(public val start: Duration, public val started: Duration) : Validatable {
    override fun ValidationScope.validate() {
        if (!isAllowed(start)) fail(::start, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
        if (!isAllowed(started)) fail(::started, MESSAGE, ViolationCodes.INVALID_TIMEOUT)
    }

    override fun equals(other: Any?): Boolean = other is Timeouts && other.start == start && other.started == started

    override fun hashCode(): Int = listOf(start, started).hashCode()

    override fun toString(): String = "Timeouts(start=$start, started=$started)"

    private companion object {
        private val MESSAGE: String = "must be positive and at most ${Limits.MAX_TIMEOUT}"

        private fun isAllowed(timeout: Duration): Boolean = timeout.isPositive() && timeout <= Limits.MAX_TIMEOUT
    }
}
