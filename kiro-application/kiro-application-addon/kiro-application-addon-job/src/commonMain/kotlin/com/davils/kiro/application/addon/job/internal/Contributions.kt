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

import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.JobResult
import kotlinx.coroutines.sync.withLock

internal class Contributions(
    private val state: SessionState,
    private val placements: Placements,
    private val definitions: Extensions<JobDefinition>,
) {
    suspend fun follow() {
        definitions.values.collect { found -> state.guard.withLock { contributed(found) } }
    }

    private suspend fun contributed(found: List<Extension<JobDefinition>>) {
        if (state.isClosed) return
        val offered = found.associateBy { extension -> extension.value.id }
        val withdrawn = state.entries.value.filter { entry ->
            entry.isContributed && offered[entry.id]?.value !== entry.definition
        }
        withdrawn.forEach { entry -> placements.withdrawn(entry) }
        val fresh = found.filter { extension -> state.entryOf(extension.value.id)?.definition !== extension.value }
        fresh.forEach { extension -> offer(extension) }
        placements.settled()
        state.telemetry.retainContributionRefusals(offered.keys)
    }

    private suspend fun offer(extension: Extension<JobDefinition>) {
        val definition = extension.value
        val result = placements.added(definition, origin = extension.addon, isContributed = true)
        val refusal = (result as? JobResult.Refused)?.refusal ?: return
        state.telemetry.refused(definition.id, refusal, isContribution = true)
    }
}
