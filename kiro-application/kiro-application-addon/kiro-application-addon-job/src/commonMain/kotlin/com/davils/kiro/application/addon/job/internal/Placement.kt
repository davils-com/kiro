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

package com.davils.kiro.application.addon.job.internal

import com.davils.kron.core.ScheduledJob
import kotlinx.coroutines.Job

internal class Placement(
    val job: ScheduledJob,
    val ticket: RunTicket,
    val override: JobOverride,
    private val follower: Job,
) {
    fun overriddenBy(next: JobOverride): Placement =
        Placement(job = job, ticket = ticket, override = next, follower = follower)

    fun detach() {
        follower.cancel()
    }
}
