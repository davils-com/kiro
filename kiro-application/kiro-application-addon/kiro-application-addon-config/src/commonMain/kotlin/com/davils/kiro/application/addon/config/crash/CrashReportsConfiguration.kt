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

package com.davils.kiro.application.addon.config.crash

import com.davils.kiro.application.addon.config.ViolationCodes
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.time.Duration

/**
 * The validated description of the crash reports that are kept, as [CrashReportsBuilder] describes it.
 *
 * Immutable and thread-safe.
 *
 * @property keep the most reports that are kept.
 * @property maxAge how long a report is kept.
 * @since 1.0.0
 */
public class CrashReportsConfiguration internal constructor(public val keep: Int, public val maxAge: Duration) :
    Validatable {
    override fun ValidationScope.validate() {
        if (keep !in 1..MAX_KEEP) fail(::keep, "must lie between 1 and $MAX_KEEP", ViolationCodes.INVALID_RETENTION)
        if (!maxAge.isPositive()) fail(::maxAge, "must be above zero", ViolationCodes.INVALID_RETENTION)
    }

    /**
     * Shows the limits.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "CrashReportsConfiguration(keep=$keep, maxAge=$maxAge)"

    /**
     * Holds the bounds.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The most reports an application can keep.
         *
         * @since 1.0.0
         */
        public const val MAX_KEEP: Int = 1_000
    }
}
