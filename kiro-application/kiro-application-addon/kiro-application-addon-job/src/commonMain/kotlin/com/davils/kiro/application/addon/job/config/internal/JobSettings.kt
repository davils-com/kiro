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

package com.davils.kiro.application.addon.job.config.internal

import com.davils.kiro.application.addon.job.Limits
import com.davils.kiro.application.addon.job.ViolationCodes
import com.davils.kiro.application.addon.job.internal.JobOverride
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kore.serialization.DurationSerializer
import com.davils.kron.core.cron.CronExpression
import com.davils.kron.core.cron.CronParsing
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Duration

private const val NONE: String = "none"

@Serializable
internal class JobSettings(
    @SerialName("enabled")
    val isEnabled: Boolean = true,
    val cron: String? = null,
    @Serializable(with = DurationSerializer::class)
    val timeout: Duration? = null,
) : Validatable {
    private val facts: List<Any?> get() = listOf(isEnabled, cron, timeout)

    override fun ValidationScope.validate() {
        val text = cron
        if (text != null && expressionOf(text) == null) {
            fail(::cron, "must be a cron expression", ViolationCodes.INVALID_CRON)
        }
        val limit = timeout
        if (limit != null && limit !in Limits.MIN_TIMEOUT..Limits.MAX_TIMEOUT) {
            val message = "must be from ${Limits.MIN_TIMEOUT} to ${Limits.MAX_TIMEOUT}"
            fail(::timeout, message, ViolationCodes.INVALID_TIMEOUT)
        }
    }

    fun toOverride(): JobOverride =
        JobOverride(isEnabled = isEnabled, cron = cron?.let(::expressionOf), timeout = timeout)

    override fun equals(other: Any?): Boolean = other is JobSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "JobSettings(isEnabled=$isEnabled, hasCron=${cron != null}, timeout=${timeout ?: NONE})"

    private fun expressionOf(text: String): CronExpression? {
        val parsed = CronExpression.parse(text) as? CronParsing.Parsed
        return parsed?.expression
    }
}
