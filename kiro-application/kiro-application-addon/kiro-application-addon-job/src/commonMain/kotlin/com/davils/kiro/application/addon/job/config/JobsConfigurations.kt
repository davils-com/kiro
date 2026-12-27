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

package com.davils.kiro.application.addon.job.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.job.config.internal.JobsConnector

/**
 * The prefix of the environment variables that override the settings of the jobs.
 *
 * @since 1.0.0
 */
public const val DEFAULT_ENVIRONMENT_PREFIX: String = "JOBS"

/**
 * Lets an administrator steer the jobs of the addon `Jobs` through the configuration `jobs`, at `config://jobs.yaml`,
 * or `config://jobs/jobs.yaml` next to the texts of its profiles once the application declares profiles, with the
 * layers of the addon Config: the defaults, the shared defaults, the text of the user, profiles, the environment and
 * the policy, which wins and lies at `policy://jobs.yaml` or `policy://jobs/jobs.yaml` by the same rule.
 *
 * ```yaml
 * zone: Europe/Berlin
 * jobs:
 *   billing.invoices:
 *     enabled: false
 *     cron: "0 4 * * *"
 *     timeout: 20m
 * ```
 *
 * `zone` reads the cron expressions without a zone of their own and applies after a restart. Each job id may set
 * `enabled`, a `cron` expression that replaces the trigger of the job, and a `timeout` from 1s to 1d. The settings
 * apply before the first job fires and while the application runs: a disabled job never fires, and a changed trigger
 * or timeout schedules the job anew, so that a persistent job forgets its record. A text that is not valid or has an
 * unknown key refuses the start, or while the application runs keeps the last good settings; a job id that no job
 * has yet is kept and logged once, because addons may contribute jobs later. When the addon Config is unloaded the
 * last settings stay in force.
 *
 * @param environmentPrefix the prefix of the environment variables that override the settings, or `null` for none.
 * @throws IllegalStateException if the builder was already built.
 * @since 1.0.0
 */
public fun ConfigBuilder.jobs(environmentPrefix: String? = DEFAULT_ENVIRONMENT_PREFIX) {
    connect(JobsConnector(environmentPrefix))
}
