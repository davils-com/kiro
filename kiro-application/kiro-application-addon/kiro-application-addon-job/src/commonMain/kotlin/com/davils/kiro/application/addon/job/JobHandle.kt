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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kron.core.JobId
import com.davils.kron.core.JobRun
import kotlinx.coroutines.flow.StateFlow

/**
 * A job of the addon [Jobs] while the application runs: where it stands, how its last run ended and what can be done
 * with it. Everything that is refused answers [JobResult.Refused] and changes nothing.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface JobHandle {
    /**
     * The definition of the job.
     *
     * @since 1.0.0
     */
    public val definition: JobDefinition

    /**
     * The id of the job.
     *
     * @since 1.0.0
     */
    public val id: JobId get() = definition.id

    /**
     * The addon that brought the job: the contributing addon for a job of [JobDefinitions], and the addon [Jobs] for a
     * job of the application and one scheduled through [JobBoard.schedule].
     *
     * @since 1.0.0
     */
    public val origin: AddonId

    /**
     * Where the job stands.
     *
     * @since 1.0.0
     */
    public val status: StateFlow<JobStatus>

    /**
     * How the last run of the job in this instance ended, or `null` before its first.
     *
     * @since 1.0.0
     */
    public val lastRun: StateFlow<JobRun?>

    /**
     * Pauses the job: it does not fire until it is resumed, and a run that runs ends as it would.
     *
     * @return [JobResult.Done], or why not.
     * @since 1.0.0
     */
    public suspend fun pause(): JobResult

    /**
     * Resumes a paused job; a time it missed meanwhile is not caught up.
     *
     * @return [JobResult.Done], or [JobRefusal.Disabled] while an administrator disabled it, or why else not.
     * @since 1.0.0
     */
    public suspend fun resume(): JobResult

    /**
     * Runs the job once now, under its options, and keeps its schedule.
     *
     * @return [JobResult.Done] once the run was asked for, or [JobRefusal.Disabled] or [JobRefusal.Standby] when the
     *   job may not run here now, or why else not.
     * @since 1.0.0
     */
    public suspend fun runNow(): JobResult

    /**
     * Cancels the job until the application starts again. A persistent job forgets its record, unless it waits in
     * standby, where the record belongs to the instance that holds the lock.
     *
     * @return [JobResult.Done], or why not.
     * @since 1.0.0
     */
    public suspend fun cancel(): JobResult
}
