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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.JobHandle
import com.davils.kiro.application.addon.job.JobResult
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kron.core.JobRun
import com.davils.kron.core.JobState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.concurrent.Volatile

internal class JobEntry(
    override val definition: JobDefinition,
    override val origin: AddonId,
    val isContributed: Boolean,
    private val operations: JobOperations,
) : JobHandle {
    private val mutableStatus: MutableStateFlow<JobStatus> = MutableStateFlow(JobStatus.Pending)
    private val mutableLastRun: MutableStateFlow<JobRun?> = MutableStateFlow(null)

    override val status: StateFlow<JobStatus> = mutableStatus.asStateFlow()

    override val lastRun: StateFlow<JobRun?> = mutableLastRun.asStateFlow()

    var placement: Placement? = null

    @Volatile
    var override: JobOverride = JobOverride.None

    var isPausedByUser: Boolean = false

    fun show(shown: JobStatus) {
        mutableStatus.value = shown
    }

    fun follow(state: JobState) {
        val shown = when (state) {
            is JobState.Waiting -> JobStatus.Waiting(state.next)
            JobState.Running -> JobStatus.Running
            JobState.Paused -> JobStatus.Disabled.takeUnless { override.isEnabled } ?: JobStatus.Paused
            JobState.Completed -> JobStatus.Completed
            JobState.Cancelled -> return
        }
        mutableStatus.value = shown
    }

    fun ran(run: JobRun) {
        mutableLastRun.value = run
    }

    override suspend fun pause(): JobResult = operations.pause(this)

    override suspend fun resume(): JobResult = operations.resume(this)

    override suspend fun runNow(): JobResult = operations.runNow(this)

    override suspend fun cancel(): JobResult = operations.cancel(this)

    override fun toString(): String = "JobHandle($id, origin=${origin.value}, status=${status.value})"
}
