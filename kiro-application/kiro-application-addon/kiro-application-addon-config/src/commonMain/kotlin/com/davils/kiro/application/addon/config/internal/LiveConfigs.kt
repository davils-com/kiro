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

import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.config.items.ConfigItems
import com.davils.kiro.application.addon.config.items.internal.OpenItems
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.Config
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.flow.StateFlow

internal class LiveConfigs(
    private val opened: OpenConfigs,
    private val items: OpenItems,
    private val policyFirst: PolicyFirst,
    found: ConfigFaults,
) : Configs {
    override val profiles: List<String> get() = opened.profiles

    override val faults: StateFlow<List<ConfigFault>> = found.all

    override fun <T> find(definition: ConfigDefinition<T>): Config<T>? = opened.find(definition)

    override fun <T> items(definition: ConfigDefinition<T>): ConfigItems<T>? = items.find(definition)

    override suspend fun <T> await(definition: ConfigDefinition<T>): Config<T> = opened.await(definition)

    suspend fun reload() {
        opened.all.forEach { config -> val _ = attempted { policyFirst.renew(config) } }
    }

    override fun toString(): String = "$opened"
}
