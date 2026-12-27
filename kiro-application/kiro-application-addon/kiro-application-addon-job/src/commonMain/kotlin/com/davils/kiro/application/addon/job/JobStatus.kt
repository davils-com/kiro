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

import kotlin.time.Instant

/**
 * Where a job of the addon [Jobs] stands.
 *
 * @since 1.0.0
 */
public sealed interface JobStatus {
    /**
     * The job is known but not scheduled yet, while the addon starts.
     *
     * @since 1.0.0
     */
    public object Pending : JobStatus {
        override fun toString(): String = "Pending"
    }

    /**
     * The job waits for its next time.
     *
     * @property next when it fires next.
     * @since 1.0.0
     */
    public class Waiting internal constructor(public val next: Instant) : JobStatus {
        override fun equals(other: Any?): Boolean = other is Waiting && other.next == next

        override fun hashCode(): Int = next.hashCode()

        override fun toString(): String = "Waiting(next=$next)"
    }

    /**
     * A run of the job runs, also one from before the job was scheduled anew.
     *
     * @since 1.0.0
     */
    public object Running : JobStatus {
        override fun toString(): String = "Running"
    }

    /**
     * The job was paused through its handle and fires again once it is resumed.
     *
     * @since 1.0.0
     */
    public object Paused : JobStatus {
        override fun toString(): String = "Paused"
    }

    /**
     * The settings of an administrator disabled the job; it fires again only once they enable it.
     *
     * @since 1.0.0
     */
    public object Disabled : JobStatus {
        override fun toString(): String = "Disabled"
    }

    /**
     * The job is persistent and another instance of the application holds the lock of the persistent jobs; it runs here
     * once that lock is taken.
     *
     * @since 1.0.0
     */
    public object Standby : JobStatus {
        override fun toString(): String = "Standby"
    }

    /**
     * The trigger of the job will not fire again, such as a one-time job after its run.
     *
     * @since 1.0.0
     */
    public object Completed : JobStatus {
        override fun toString(): String = "Completed"
    }
}
