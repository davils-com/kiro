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

import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kron.core.JobId
import com.davils.kron.core.job.JobBuilder
import com.davils.kron.core.trigger.Trigger

/**
 * A job of an application: its id, when it fires, the options kron runs it with and what it does. Made with
 * [jobDefinition], or inside `install(Jobs) { job(…) { … } }`, and usually kept as a top-level value.
 *
 * A persistent job keeps its record in the storage of the application and runs in one instance of the application at a
 * time; whether a job is persistent is said by [isPersistent], never inside its options.
 *
 * Immutable and safe to share between threads.
 *
 * @since 1.0.0
 */
public class JobDefinition internal constructor(
    id: JobId,
    trigger: Trigger,
    isPersistent: Boolean,
    keepsAwake: Boolean,
    internal val options: JobBuilder.() -> Unit,
    private val described: (suspend JobScope.() -> Unit)?,
) : Validatable {
    /**
     * The id of the job, unique within the application.
     *
     * @since 1.0.0
     */
    public val id: JobId = id

    /**
     * When the job fires.
     *
     * @since 1.0.0
     */
    public val trigger: Trigger = trigger

    /**
     * Whether the job keeps its record and runs in one instance of the application at a time.
     *
     * @since 1.0.0
     */
    public val isPersistent: Boolean = isPersistent

    /**
     * Whether a run of the job holds an inhibitor of the kind `Sleep` of the addon `System`, so that the system does
     * not sleep while it runs.
     *
     * @since 1.0.0
     */
    @Suppress("BooleanPropertyNaming")
    public val keepsAwake: Boolean = keepsAwake

    internal val action: suspend JobScope.() -> Unit get() = described ?: {}

    override fun ValidationScope.validate() {
        within(::trigger) { with(trigger) { validate() } }
        if (described == null) fail(::action, "must be given", ViolationCodes.MISSING_ACTION)
    }

    /**
     * Shows the id, the trigger, whether the job is persistent and whether it keeps the system awake, never its options
     * or its action.
     *
     * @return the definition as text.
     * @since 1.0.0
     */
    override fun toString(): String = "JobDefinition($id, $trigger, isPersistent=$isPersistent, keepsAwake=$keepsAwake)"
}
