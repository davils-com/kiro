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

package com.davils.kiro.application.addon.config.items.internal

import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.config.fault.ConfigFaultReason
import com.davils.kiro.application.addon.config.internal.LastGoodStorage
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigCollection
import com.davils.konfig.store.InspectedResource

internal class KeptItems<T>(val collection: ConfigCollection<T>, private val texts: LastGoodStorage) {
    val faults: List<ConfigFault>
        get() {
            val names = collection.refused.value.keys
            val refused = names.map { name -> faultOf(name = name, isNewer = isNewer(name)) }
            val degraded = collection.items.value.mapNotNull { [name, config] -> faultOf(name, config) }
            return refused + degraded
        }

    private fun faultOf(name: String, config: Config<T>): ConfigFault? {
        val inspection = config.inspect()
        val isReadOnly = inspection.resources.any(InspectedResource::isNewer)
        val isFaulty = isReadOnly || config.isDegraded
        return faultOf(name = name, isNewer = isReadOnly || isNewer(name)).takeIf { isFaulty }
    }

    private fun faultOf(name: String, isNewer: Boolean): ConfigFault {
        val reason = ConfigFaultReason.Newer.takeIf { isNewer } ?: ConfigFaultReason.Invalid
        return ConfigFault(configuration = "${collection.directory}/$name", reason = reason)
    }

    private fun isNewer(name: String): Boolean =
        texts.isNewer(names = setOf("${collection.directory}/$name.yaml"), version = collection.definition.version)
}
