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

import com.davils.kore.core.validation.report.ValidationReport

/**
 * Why the addon [Jobs] did not do what was asked of a job.
 *
 * @since 1.0.0
 */
public sealed interface JobRefusal {
    /**
     * No job has the id, or it was cancelled.
     *
     * @since 1.0.0
     */
    public object Unknown : JobRefusal {
        override fun toString(): String = "Unknown"
    }

    /**
     * A job with the same id exists.
     *
     * @since 1.0.0
     */
    public object Duplicate : JobRefusal {
        override fun toString(): String = "Duplicate"
    }

    /**
     * The application already has `maxJobs` jobs.
     *
     * @since 1.0.0
     */
    public object Full : JobRefusal {
        override fun toString(): String = "Full"
    }

    /**
     * The addon stops or stopped.
     *
     * @since 1.0.0
     */
    public object Closed : JobRefusal {
        override fun toString(): String = "Closed"
    }

    /**
     * The settings of an administrator disabled the job.
     *
     * @since 1.0.0
     */
    public object Disabled : JobRefusal {
        override fun toString(): String = "Disabled"
    }

    /**
     * The job is persistent and waits in standby for the lock that another instance holds.
     *
     * @since 1.0.0
     */
    public object Standby : JobRefusal {
        override fun toString(): String = "Standby"
    }

    /**
     * The trigger of the job will not fire again.
     *
     * @since 1.0.0
     */
    public object Completed : JobRefusal {
        override fun toString(): String = "Completed"
    }

    /**
     * The options of the job set an infinite timeout.
     *
     * @since 1.0.0
     */
    public object UnboundedTimeout : JobRefusal {
        override fun toString(): String = "UnboundedTimeout"
    }

    /**
     * The options of the job changed `isPersistent`, which only the definition sets.
     *
     * @since 1.0.0
     */
    public object PersistenceInOptions : JobRefusal {
        override fun toString(): String = "PersistenceInOptions"
    }

    /**
     * The options of the job failed while they were applied.
     *
     * @since 1.0.0
     */
    public object FailedOptions : JobRefusal {
        override fun toString(): String = "FailedOptions"
    }

    /**
     * kron refused the options or the trigger of the job.
     *
     * @property report what kron refused.
     * @since 1.0.0
     */
    public class Invalid internal constructor(public val report: ValidationReport) : JobRefusal {
        override fun toString(): String = "Invalid(errors=${report.errors.size})"
    }
}
