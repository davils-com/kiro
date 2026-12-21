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

import com.davils.kron.core.JobId
import kotlinx.datetime.TimeZone

internal class Overrides(val zone: TimeZone?, val jobs: Map<JobId, JobOverride>) {
    fun of(id: JobId): JobOverride = jobs[id] ?: JobOverride.None

    override fun equals(other: Any?): Boolean = other is Overrides && other.zone == zone && other.jobs == jobs

    override fun hashCode(): Int = listOf(zone, jobs).hashCode()

    override fun toString(): String = "Overrides(zone=${zone?.id ?: "none"}, jobs=${jobs.size})"

    companion object {
        val None: Overrides = Overrides(zone = null, jobs = emptyMap())
    }
}
