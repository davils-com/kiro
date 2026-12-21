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

import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kron.core.JobId
import com.davils.kron.core.trigger.Trigger

/**
 * The extension point through which other addons contribute jobs while they run, keyed by the id of the job. The jobs
 * of an addon are scheduled once the addon [Jobs] started and cancelled when their addon is unloaded; a cancelled
 * persistent job forgets its record and starts afresh when it comes back.
 *
 * @since 1.0.0
 */
public val JobDefinitions: ExtensionPoint<JobDefinition> =
    extensionPoint(name = "kiro.jobs.definitions") { key { definition -> definition.id.value } }

/**
 * Describes a job as a value, to be installed with `job(definition)` of [JobsBuilder] or contributed through
 * [JobDefinitions].
 *
 * @param id the id of the job, unique within the application.
 * @param trigger when the job fires, such as `cron(expression)`, `every(5.minutes)` or `once(after = 1.hours)` of
 *   kron.
 * @param block the options and the action of the job.
 * @return the definition.
 * @throws com.davils.kore.core.validation.report.ValidationException if the trigger is not valid or the action is
 *   missing.
 * @since 1.0.0
 */
public fun jobDefinition(id: JobId, trigger: Trigger, block: JobDefinitionBuilder.() -> Unit): JobDefinition {
    val builder = JobDefinitionBuilder(id = id, trigger = trigger)
    builder.block()
    return builder.build()
}
