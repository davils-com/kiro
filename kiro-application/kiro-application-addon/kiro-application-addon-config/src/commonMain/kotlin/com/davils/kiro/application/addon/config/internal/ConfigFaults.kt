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

package com.davils.kiro.application.addon.config.internal

import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.config.fault.ConfigFaultReason
import com.davils.kiro.application.addon.config.items.internal.LiveItems
import com.davils.kiro.application.addon.config.items.internal.OpenItems
import com.davils.konfetti.core.EventBus
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigEvent
import com.davils.konfig.store.InspectedResource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class ConfigFaults(
    private val configs: OpenConfigs,
    private val items: OpenItems,
    private val texts: PolicyFirst,
) {
    private val found: MutableStateFlow<List<ConfigFault>> = MutableStateFlow(emptyList())

    val all: StateFlow<List<ConfigFault>> = found.asStateFlow()

    fun check(id: String) {
        val reason = configs.openOf(id)?.let(::reasonOf)
        val fault = reason?.let { why -> ConfigFault(configuration = id, reason = why) }
        found.update { known ->
            val others = known.filter { other -> other.configuration != id }
            known.takeIf { fault in known } ?: (others + listOfNotNull(fault))
        }
    }

    fun check(changed: LiveItems<*>) {
        val folder = "${changed.directory}/"
        found.update { known ->
            val [former, others] = known.partition { fault -> fault.configuration.startsWith(folder) }
            val faults = changed.faults
            known.takeIf { former.toSet() == faults.toSet() } ?: (others + faults)
        }
    }

    suspend fun follow(events: EventBus) {
        events[ConfigEvent.TOPIC].events().collect { envelope ->
            val id = envelope.payload.definition
            check(id)
            items.of(id)?.let(::check)
        }
    }

    private fun reasonOf(config: Config<*>): ConfigFaultReason? {
        val inspection = config.inspect()
        val isInvalid = config.isDegraded || texts.isHolding(config.definition.id)
        val isReadOnly = inspection.resources.any(InspectedResource::isNewer)
        val isNewer = isReadOnly || (isInvalid && texts.isNewer(config))
        return ConfigFaultReason.Newer.takeIf { isNewer } ?: ConfigFaultReason.Invalid.takeIf { isInvalid }
    }
}
