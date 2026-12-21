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

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The codes of the violations by which the addon [Jobs] refuses a description or the settings of an administrator.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * `parallelism` lies outside of 1 to [Limits.MAX_PARALLELISM].
     *
     * @since 1.0.0
     */
    public val INVALID_PARALLELISM: ViolationCode = ViolationCode("kiro.application.job.invalid-parallelism")

    /**
     * `maxJobs` lies outside of 1 to [Limits.MAX_JOBS].
     *
     * @since 1.0.0
     */
    public val INVALID_MAX_JOBS: ViolationCode = ViolationCode("kiro.application.job.invalid-max-jobs")

    /**
     * `failureThreshold` lies outside of 1 to [Limits.MAX_FAILURE_THRESHOLD].
     *
     * @since 1.0.0
     */
    public val INVALID_FAILURE_THRESHOLD: ViolationCode =
        ViolationCode("kiro.application.job.invalid-failure-threshold")

    /**
     * A timeout lies outside of [Limits.MIN_TIMEOUT] to [Limits.MAX_TIMEOUT].
     *
     * @since 1.0.0
     */
    public val INVALID_TIMEOUT: ViolationCode = ViolationCode("kiro.application.job.invalid-timeout")

    /**
     * `drainTimeout` lies outside of [Limits.MIN_DRAIN] to [Limits.MAX_DRAIN].
     *
     * @since 1.0.0
     */
    public val INVALID_DRAIN: ViolationCode = ViolationCode("kiro.application.job.invalid-drain")

    /**
     * `standbyPoll` lies outside of [Limits.MIN_STANDBY_POLL] to [Limits.MAX_STANDBY_POLL].
     *
     * @since 1.0.0
     */
    public val INVALID_STANDBY_POLL: ViolationCode = ViolationCode("kiro.application.job.invalid-standby-poll")

    /**
     * Two jobs have the same id.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_JOB: ViolationCode = ViolationCode("kiro.application.job.duplicate-job")

    /**
     * More jobs are described than `maxJobs` allows, or the settings name more than [Limits.MAX_OVERRIDES].
     *
     * @since 1.0.0
     */
    public val TOO_MANY_JOBS: ViolationCode = ViolationCode("kiro.application.job.too-many-jobs")

    /**
     * A job has no action.
     *
     * @since 1.0.0
     */
    public val MISSING_ACTION: ViolationCode = ViolationCode("kiro.application.job.missing-action")

    /**
     * The settings name a job by a text that is no job id.
     *
     * @since 1.0.0
     */
    public val INVALID_ID: ViolationCode = ViolationCode("kiro.application.job.invalid-id")

    /**
     * The settings give a job a text that is no cron expression.
     *
     * @since 1.0.0
     */
    public val INVALID_CRON: ViolationCode = ViolationCode("kiro.application.job.invalid-cron")

    /**
     * The settings name a time zone that is not known.
     *
     * @since 1.0.0
     */
    public val UNKNOWN_ZONE: ViolationCode = ViolationCode("kiro.application.job.unknown-zone")
}
