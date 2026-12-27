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

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kron.core.JobId
import com.davils.kron.core.job.JobBuilder
import com.davils.kron.core.trigger.Trigger

/**
 * Describes a [JobDefinition]: its options and its action.
 *
 * Not thread-safe; it is used by one thread while a job is described and cannot be changed after it was built.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class JobDefinitionBuilder internal constructor(private val id: JobId, private val trigger: Trigger) :
    ValidatingBuilder<JobDefinition>() {
    private var options: JobBuilder.() -> Unit = {}
    private var action: (suspend JobScope.() -> Unit)? = null

    override val subject: String get() = "job"

    /**
     * Whether the job keeps its record in the storage of the application, so that it continues its schedule after a
     * restart, and runs in one instance of the application at a time; `true` by default, as in kron.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var isPersistent: Boolean = true
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether each run of the job keeps the system awake with an inhibitor of the kind `Sleep` of the addon `System`;
     * `false` by default. The inhibitor lasts at most as long as the timeout of the run and only if the policy of the
     * addon `System` allows the kind; a refusal, or an application without the addon `System`, is logged with the id
     * of the job and the job still runs.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    @Suppress("BooleanPropertyNaming")
    public var keepsAwake: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Sets the options of kron for every run of the job, such as `overlap`, `misfire`, `timeout`, `jitter` and
     * `stages`. The timeout starts at the `defaultTimeout` of the addon, and an infinite one is refused when the job is
     * scheduled; `isPersistent` is set by the property of this builder, and a block that changes it is refused.
     *
     * @param block the options, as kron describes them; it runs each time the job is scheduled and must not fail.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun options(block: JobBuilder.() -> Unit) {
        checkOpen()
        options = block
    }

    /**
     * Sets what the job does. The action runs contained: a failure or a timeout ends its run, is reported to the
     * failure handler of the application and never stops the other jobs.
     *
     * A timeout, the loss of the lock and the end of the shutdown cancel the action, which a call that blocks its
     * thread does not notice: it keeps its place among the `parallelism` of the addon and degrades the health. Wrap
     * such a call, on the JVM in `runInterruptible`, or give it a timeout of its own. The action of a persistent job
     * that was cut off runs once more after the next start, unless its misfire policy skips it.
     *
     * @param block the action, with what it sees of its run.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun action(block: suspend JobScope.() -> Unit) {
        checkOpen()
        action = block
    }

    override fun assemble(): JobDefinition = JobDefinition(
        id = id,
        trigger = trigger,
        isPersistent = isPersistent,
        keepsAwake = keepsAwake,
        options = options,
        described = action,
    )
}
