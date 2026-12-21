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

package com.davils.kiro.application.addon.job

import com.davils.kron.core.JobId
import kotlinx.coroutines.flow.StateFlow

/**
 * The jobs of an application, the instance of the addon [Jobs].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface JobBoard {
    /**
     * Every job that is not cancelled, in the order in which they were added.
     *
     * @since 1.0.0
     */
    public val jobs: StateFlow<List<JobHandle>>

    /**
     * Whether this instance of the application holds the lock of the persistent jobs and runs them.
     *
     * @since 1.0.0
     */
    public val exclusivity: StateFlow<Boolean>

    /**
     * Finds a job.
     *
     * @param id the id of the job.
     * @return the job, or `null` when there is none with the id.
     * @since 1.0.0
     */
    public operator fun get(id: JobId): JobHandle?

    /**
     * Schedules a job while the application runs, with the settings of an administrator laid over it; it is cancelled
     * when the application stops.
     *
     * @param definition the job.
     * @return [JobResult.Done] once it is scheduled, waits in standby or is disabled, or why not.
     * @since 1.0.0
     */
    public suspend fun schedule(definition: JobDefinition): JobResult
}
