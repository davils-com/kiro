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

package com.davils.kiro.application.addon.job.internal

import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.JobRefusal
import com.davils.kore.core.failure.isolated
import com.davils.kron.core.job.JobBuilder
import com.davils.kron.core.job.Misfire
import com.davils.kron.core.job.Overlap
import kotlin.time.Duration

internal class OptionsGate(
    private val definition: JobDefinition,
    private val defaultTimeout: Duration,
    private val override: JobOverride,
) {
    var refusal: JobRefusal? = null
        private set

    var timeout: Duration = defaultTimeout
        private set

    var overlap: Overlap = Overlap.Skip
        private set

    var misfire: Misfire = Misfire.RunOnce
        private set

    fun configure(builder: JobBuilder) {
        builder.timeout = defaultTimeout
        builder.isPersistent = definition.isPersistent
        val applied = isolated { definition.options(builder) }
        override.timeout?.let { timeout -> builder.timeout = timeout }
        val found = refusalOf(builder, isFailed = applied.isFailure)
        refusal = found
        timeout = builder.timeout
        overlap = builder.overlap
        misfire = builder.misfire
        if (found != null) builder.timeout = Duration.ZERO
    }

    private fun refusalOf(builder: JobBuilder, isFailed: Boolean): JobRefusal? {
        val failed = JobRefusal.FailedOptions.takeIf { isFailed }
        val mixed = JobRefusal.PersistenceInOptions.takeIf { builder.isPersistent != definition.isPersistent }
        val unbounded = JobRefusal.UnboundedTimeout.takeIf { builder.timeout.isInfinite() }
        return failed ?: mixed ?: unbounded
    }
}
