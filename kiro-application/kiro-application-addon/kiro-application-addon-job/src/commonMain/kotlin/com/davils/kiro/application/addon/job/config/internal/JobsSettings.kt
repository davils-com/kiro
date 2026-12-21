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

package com.davils.kiro.application.addon.job.config.internal

import com.davils.kiro.application.addon.job.Limits
import com.davils.kiro.application.addon.job.ViolationCodes
import com.davils.kiro.application.addon.job.internal.Overrides
import com.davils.konfig.core.restart.RequiresRestart
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kron.core.JobId
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.serialization.Serializable

private const val NONE: String = "none"

@Serializable
internal class JobsSettings(
    @RequiresRestart
    val zone: String? = null,
    val jobs: Map<String, JobSettings> = emptyMap(),
) : Validatable {
    private val facts: List<Any?> get() = listOf(zone, jobs)

    override fun ValidationScope.validate() {
        val name = zone
        if (name != null && zoneOf(name) == null) {
            fail(::zone, "must name a known time zone", ViolationCodes.UNKNOWN_ZONE)
        }
        if (jobs.size > Limits.MAX_OVERRIDES) {
            fail(::jobs, "must name at most ${Limits.MAX_OVERRIDES} jobs", ViolationCodes.TOO_MANY_JOBS)
        }
        val unnamed = jobs.keys.count { key -> !JobId.isValid(key) }
        if (unnamed > 0) fail(::jobs, "must name every job by its id", ViolationCodes.INVALID_ID)
        each(::jobs, jobs) { job -> with(job) { validate() } }
    }

    fun toOverrides(): Overrides {
        val named = jobs.mapNotNull { [key, settings] ->
            val id = JobId.parseOrNull(key)
            id?.let { found -> found to settings.toOverride() }
        }
        return Overrides(zone = zone?.let(::zoneOf), jobs = named.toMap())
    }

    override fun equals(other: Any?): Boolean = other is JobsSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String = "JobsSettings(zone=${zone ?: NONE}, jobs=${jobs.size})"

    private fun zoneOf(name: String): TimeZone? = runCatching { TimeZoneContext.System.get(name) }.getOrNull()
}
