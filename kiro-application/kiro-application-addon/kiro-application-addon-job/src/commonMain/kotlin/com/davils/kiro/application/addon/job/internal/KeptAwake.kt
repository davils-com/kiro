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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.InhibitResult
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemSession
import kotlin.time.Duration

private const val UNSUPPORTED: String = "Unsupported"

private val Reason: InhibitReason = InhibitReason("kiro.jobs.run")

internal class KeptAwake(
    private val holder: AddonId,
    private val system: () -> SystemSession?,
    private val telemetry: JobTelemetry,
) {
    suspend fun around(definition: JobDefinition, timeout: Duration, action: suspend () -> Unit) {
        if (!definition.keepsAwake) return action()
        val result = system()?.inhibit(
            holder = holder,
            kind = Inhibition.Sleep,
            reason = Reason,
            timeout = minOf(a = timeout, b = Limits.MAX_INHIBITION),
        )
        val handle = (result as? InhibitResult.Granted)?.handle
        if (handle == null) {
            val refusal = (result as? InhibitResult.Refused)?.refusal
            telemetry.notKeptAwake(definition.id, refusal?.name ?: UNSUPPORTED)
        }
        try {
            action()
        } finally {
            handle?.close()
        }
    }

    override fun toString(): String = "KeptAwake"
}
