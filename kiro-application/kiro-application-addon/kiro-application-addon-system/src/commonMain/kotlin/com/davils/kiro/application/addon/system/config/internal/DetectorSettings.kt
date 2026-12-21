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

package com.davils.kiro.application.addon.system.config.internal

import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.ViolationCodes
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kore.serialization.DurationSerializer
import kotlinx.serialization.Serializable
import kotlin.time.Duration

private const val NONE: String = "none"

@Serializable
internal class DetectorSettings(
    @Serializable(with = DurationSerializer::class)
    val interval: Duration? = null,
    @Serializable(with = DurationSerializer::class)
    val tolerance: Duration? = null,
) : Validatable {
    private val facts: List<Any?> get() = listOf(interval, tolerance)

    override fun ValidationScope.validate() {
        val every = interval
        if (every != null && every !in Limits.MIN_DETECTOR_INTERVAL..Limits.MAX_DETECTOR_INTERVAL) {
            val message = "must be from ${Limits.MIN_DETECTOR_INTERVAL} to ${Limits.MAX_DETECTOR_INTERVAL}"
            fail(::interval, message, ViolationCodes.INVALID_DETECTOR_INTERVAL)
        }
        val tolerated = tolerance
        if (tolerated != null && tolerated !in Limits.MIN_DETECTOR_TOLERANCE..Limits.MAX_DETECTOR_TOLERANCE) {
            val message = "must be from ${Limits.MIN_DETECTOR_TOLERANCE} to ${Limits.MAX_DETECTOR_TOLERANCE}"
            fail(::tolerance, message, ViolationCodes.INVALID_DETECTOR_TOLERANCE)
        }
    }

    override fun equals(other: Any?): Boolean = other is DetectorSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String = "DetectorSettings(interval=${interval ?: NONE}, tolerance=${tolerance ?: NONE})"
}
