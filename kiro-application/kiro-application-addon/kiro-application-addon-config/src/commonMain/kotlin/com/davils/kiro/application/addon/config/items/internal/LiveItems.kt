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
import com.davils.kiro.application.addon.config.items.ConfigItem
import com.davils.kiro.application.addon.config.items.ConfigItemOrigin
import com.davils.kiro.application.addon.config.items.ConfigItems
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.ConfigCollection
import com.davils.konfig.store.ConfigResult
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val ATTEMPTS: Int = 5

internal class LiveItems<T>(
    val definition: ConfigDefinition<T>,
    override val directory: String,
    private val kept: Map<ConfigItemOrigin, KeptItems<T>>,
) : ConfigItems<T> {
    private val writing: Mutex = Mutex()

    private val own: ConfigCollection<T> = kept.getValue(ConfigItemOrigin.User).collection

    private val current: MutableStateFlow<List<ConfigItem<T>>> = MutableStateFlow(read())

    override val all: StateFlow<List<ConfigItem<T>>> = current.asStateFlow()

    override val refused: Set<String>
        get() = kept.values.flatMapTo(mutableSetOf()) { items -> items.collection.refused.value.keys }

    val faults: List<ConfigFault>
        get() {
            val all = kept.values.flatMap { items -> items.faults }
            return all.distinct()
        }

    override suspend fun put(name: String, value: T): ConfigResult = writing.withLock {
        val result = written(name, value)
        if (result is ConfigResult.Applied) {
            val _ = own.refresh()
        }
        result.also { current.update { _ -> read() } }
    }

    override suspend fun remove(name: String): ConfigResult = writing.withLock {
        val result = own.remove(name)
        result.also { current.update { _ -> read() } }
    }

    suspend fun follow(changed: () -> Unit) {
        coroutineScope {
            kept.values.forEach { items ->
                val _ = launch { follow(collection = items.collection, changed = changed) }
            }
        }
    }

    override fun toString(): String = "ConfigItems($directory, items=${all.value.size})"

    private suspend fun follow(collection: ConfigCollection<T>, changed: () -> Unit) {
        val opened = collection.items.combine(collection.refused) { items, _ -> items.values.toList() }
        opened.collectLatest { configs ->
            renew(changed)
            coroutineScope {
                configs.forEach { config -> val _ = launch { config.value.collect { _ -> renew(changed) } } }
            }
        }
    }

    private suspend fun written(name: String, value: T): ConfigResult {
        repeat(ATTEMPTS) {
            val result = own.put(name, value)
            if (result != ConfigResult.Closed || own.isClosed) return result
        }
        return own.put(name, value)
    }

    private fun renew(changed: () -> Unit) {
        current.update { _ -> read() }
        changed()
    }

    private fun read(): List<ConfigItem<T>> {
        val ranked = kept.entries.sortedBy { [origin, _] -> origin }
        val items = ranked.flatMap { [origin, shelf] ->
            shelf.collection.items.value.map { [name, config] ->
                ConfigItem(name = name, value = config.value.value, origin = origin)
            }
        }
        val counting = items.associateBy(ConfigItem<T>::name)
        return counting.values.sortedBy(ConfigItem<T>::name)
    }
}
