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

import com.davils.kiro.application.addon.system.SystemEventKind
import com.davils.kiro.application.addon.system.ViolationCodes
import com.davils.kiro.application.addon.system.internal.Policy
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlinx.serialization.Serializable

@Serializable
internal class SystemSettings(
    val inhibit: InhibitSettings = InhibitSettings(),
    val detector: DetectorSettings = DetectorSettings(),
    val events: Map<String, Boolean> = emptyMap(),
) : Validatable {
    private val facts: List<Any?> get() = listOf(inhibit, detector, events)

    override fun ValidationScope.validate() {
        within(::inhibit) { with(inhibit) { validate() } }
        within(::detector) { with(detector) { validate() } }
        if (events.keys.any { key -> kindOf(key) == null }) {
            fail(::events, "must name only known kinds of events", ViolationCodes.UNKNOWN_NAME)
        }
    }

    fun toPolicy(): Policy = Policy(
        inhibitions = inhibit.toInhibitions(),
        maxInhibition = inhibit.maxDuration,
        detectorInterval = detector.interval,
        detectorTolerance = detector.tolerance,
        events = events.mapNotNull { [key, isOn] -> kindOf(key)?.let { kind -> kind to isOn } }.toMap(),
    )

    override fun equals(other: Any?): Boolean = other is SystemSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String = "SystemSettings(inhibit=$inhibit, detector=$detector, events=${events.size})"

    private fun kindOf(key: String): SystemEventKind? =
        SystemEventKind.entries.firstOrNull { kind -> kind.name.replaceFirstChar(Char::lowercaseChar) == key }
}
