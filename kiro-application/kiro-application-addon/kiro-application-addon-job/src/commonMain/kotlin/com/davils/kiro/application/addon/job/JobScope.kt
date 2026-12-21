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

import com.davils.kaddon.core.addon.AddonLookup
import com.davils.kron.core.JobContext
import com.davils.kron.core.JobId
import com.davils.kron.core.JobRun
import kotlin.time.Instant

/**
 * What the action of a job sees of its run: when it was due, when it fired, how the run before ended, and the addons of
 * the application, through which it finds the services it works with.
 *
 * Immutable and safe to share between threads.
 *
 * @property addons the addons of the application, through which the action finds the services it works with.
 * @since 1.0.0
 */
public class JobScope internal constructor(context: JobContext, public val addons: AddonLookup) {
    /**
     * The id of the job.
     *
     * @since 1.0.0
     */
    public val id: JobId = context.id

    /**
     * The time the run was due, which is the time it started when it was started by `runNow`.
     *
     * @since 1.0.0
     */
    public val scheduledAt: Instant = context.scheduledAt

    /**
     * The time the run started.
     *
     * @since 1.0.0
     */
    public val firedAt: Instant = context.firedAt

    /**
     * The run before this one since the job was scheduled, or `null` for its first.
     *
     * @since 1.0.0
     */
    public val lastRun: JobRun? = context.lastRun

    /**
     * Shows the id and the due time, never anything of the action.
     *
     * @return the scope as text.
     * @since 1.0.0
     */
    override fun toString(): String = "JobScope($id, scheduledAt=$scheduledAt)"
}
