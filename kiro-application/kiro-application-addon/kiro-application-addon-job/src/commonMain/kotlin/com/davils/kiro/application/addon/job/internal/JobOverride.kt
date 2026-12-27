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

import com.davils.kron.core.cron.CronExpression
import kotlin.time.Duration

internal class JobOverride(val isEnabled: Boolean, val cron: CronExpression?, val timeout: Duration?) {
    private val parts: List<Any?> get() = listOf(isEnabled, cron?.text, timeout)

    fun isPlacedLike(other: JobOverride): Boolean = isTriggeredLike(other) && timeout == other.timeout

    fun isTriggeredLike(other: JobOverride): Boolean = cron?.text == other.cron?.text

    override fun equals(other: Any?): Boolean = other is JobOverride && other.parts == parts

    override fun hashCode(): Int = parts.hashCode()

    override fun toString(): String =
        "JobOverride(isEnabled=$isEnabled, hasCron=${cron != null}, timeout=${timeout ?: "none"})"

    companion object {
        val None: JobOverride = JobOverride(isEnabled = true, cron = null, timeout = null)
    }
}
