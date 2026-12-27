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

import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey
import com.davils.kron.core.JobId

/**
 * What the addon [Jobs] publishes on [TOPIC], next to the events of kron on `kron.jobs`. An event shows ids, states and
 * refusals, never an action, a setting or the message of an exception.
 *
 * @since 1.0.0
 */
public sealed class JobsEvent : Event {
    internal abstract val parts: List<Any>

    override fun equals(other: Any?): Boolean =
        other is JobsEvent && other::class == this::class && other.parts == parts

    override fun hashCode(): Int = parts.hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}(${parts.joinToString()})"

    /**
     * This instance took or lost the lock of the persistent jobs.
     *
     * @property isHeld whether it holds the lock now.
     * @since 1.0.0
     */
    public class ExclusivityChanged internal constructor(public val isHeld: Boolean) : JobsEvent() {
        override val parts: List<Any> get() = listOf(isHeld)
    }

    /**
     * The settings of an administrator disabled a job.
     *
     * @property id the job.
     * @since 1.0.0
     */
    public class Disabled internal constructor(public val id: JobId) : JobsEvent() {
        override val parts: List<Any> get() = listOf(id)
    }

    /**
     * The settings of an administrator enabled a job again.
     *
     * @property id the job.
     * @since 1.0.0
     */
    public class Enabled internal constructor(public val id: JobId) : JobsEvent() {
        override val parts: List<Any> get() = listOf(id)
    }

    /**
     * The settings of an administrator changed the trigger or the timeout of a job, which was scheduled anew.
     *
     * @property id the job.
     * @since 1.0.0
     */
    public class Rescheduled internal constructor(public val id: JobId) : JobsEvent() {
        override val parts: List<Any> get() = listOf(id)
    }

    /**
     * A job was refused, such as one that an addon contributed.
     *
     * @property id the job.
     * @property refusal why.
     * @since 1.0.0
     */
    public class Refused internal constructor(public val id: JobId, public val refusal: JobRefusal) : JobsEvent() {
        override val parts: List<Any> get() = listOf(id, refusal)
    }

    /**
     * The last run of a persistent job never ended, because its instance lost the lock, was ended by the system or
     * stopped before the run did; published by the instance that runs the persistent jobs now.
     *
     * @property id the job.
     * @property isRepeated whether the job runs once more now, as its misfire policy says; a run is repeated only once.
     * @since 1.0.0
     */
    public class CutOff internal constructor(public val id: JobId, public val isRepeated: Boolean) : JobsEvent() {
        override val parts: List<Any> get() = listOf(id, isRepeated)
    }

    /**
     * The topic of the events of the addon.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic `kiro.jobs`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<JobsEvent> = TopicKey("kiro.jobs")
    }
}
