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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemConfiguration
import com.davils.kiro.application.addon.system.SystemEventKind
import kotlin.time.Duration

internal class Effective(
    val inhibitions: Set<Inhibition>,
    val maxInhibition: Duration,
    val detectorInterval: Duration,
    val detectorTolerance: Duration,
    val ignored: Set<SystemEventKind>,
) {
    fun isOn(kind: SystemEventKind): Boolean = kind !in ignored

    override fun toString(): String =
        "Effective(inhibitions=$inhibitions, maxInhibition=$maxInhibition, ignored=$ignored)"

    companion object {
        fun of(configuration: SystemConfiguration, policy: Policy): Effective {
            val switchedOn = policy.events.filterValues { isOn -> isOn }.keys
            val switchedOff = policy.events.filterValues { isOn -> !isOn }.keys
            val limits = listOfNotNull(configuration.maxInhibition, policy.maxInhibition, Limits.MAX_INHIBITION)
            return Effective(
                inhibitions = policy.inhibitions ?: configuration.inhibitions,
                maxInhibition = limits.min(),
                detectorInterval = policy.detectorInterval ?: configuration.detectorInterval,
                detectorTolerance = policy.detectorTolerance ?: configuration.detectorTolerance,
                ignored = configuration.ignored - switchedOn + switchedOff,
            )
        }
    }
}
