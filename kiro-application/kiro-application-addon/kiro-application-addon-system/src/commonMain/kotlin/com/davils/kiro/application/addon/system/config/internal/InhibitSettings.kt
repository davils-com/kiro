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

import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.ViolationCodes
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kore.serialization.DurationSerializer
import kotlinx.serialization.Serializable
import kotlin.time.Duration

private const val NONE: String = "none"

@Serializable
internal class InhibitSettings(
    val allowed: List<String>? = null,
    @Serializable(with = DurationSerializer::class)
    val maxDuration: Duration? = null,
) : Validatable {
    private val facts: List<Any?> get() = listOf(allowed, maxDuration)

    override fun ValidationScope.validate() {
        if (allowed.orEmpty().any { name -> kindOf(name) == null }) {
            fail(::allowed, "must name only known inhibitors", ViolationCodes.UNKNOWN_NAME)
        }
        val limit = maxDuration
        if (limit != null && (!limit.isPositive() || limit > Limits.MAX_INHIBITION)) {
            val message = "must be more than zero and at most ${Limits.MAX_INHIBITION}"
            fail(::maxDuration, message, ViolationCodes.INVALID_MAX_INHIBITION)
        }
    }

    fun toInhibitions(): Set<Inhibition>? = allowed?.run { mapNotNull(::kindOf).toSet() }

    override fun equals(other: Any?): Boolean = other is InhibitSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "InhibitSettings(allowed=${allowed?.size ?: NONE}, maxDuration=${maxDuration ?: NONE})"

    private fun kindOf(name: String): Inhibition? =
        Inhibition.entries.firstOrNull { kind -> kind.name.lowercase() == name }
}
