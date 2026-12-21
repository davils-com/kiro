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

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.job.JobsConfiguration
import com.davils.kiro.application.addon.system.SystemSession
import com.davils.kron.core.JobId
import com.davils.kron.core.JobStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.datetime.TimeZone

internal class SessionState(
    val context: AddonContext,
    val configuration: JobsConfiguration,
    val telemetry: JobTelemetry,
    val system: () -> SystemSession?,
) {
    val awake: KeptAwake = KeptAwake(context.id, system, telemetry)

    val guard: Mutex = Mutex()

    val entries: MutableStateFlow<List<JobEntry>> = MutableStateFlow(emptyList())

    val exclusive: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val probe: MutableStateFlow<Lane?> = MutableStateFlow(null)

    val volatileLane: MutableStateFlow<Lane?> = MutableStateFlow(null)

    val exclusiveLane: MutableStateFlow<Lane?> = MutableStateFlow(null)

    var overrides: Overrides = Overrides.None

    var zone: TimeZone = TimeZone.UTC

    var isClosed: Boolean = false

    val isZoneFollowed: Boolean get() = overrides.zone == null && configuration.zone == null

    fun entryOf(id: JobId): JobEntry? = entries.value.firstOrNull { entry -> entry.id == id }

    fun opened(name: String, store: JobStore): Lane = Lane.open(
        context = context,
        configuration = configuration,
        zone = zone,
        name = name,
        store = store,
        onRun = { run -> entryOf(run.id)?.ran(run) },
    )

    override fun toString(): String =
        "SessionState(jobs=${entries.value.size}, isExclusive=${exclusive.value}, isClosed=$isClosed)"
}
