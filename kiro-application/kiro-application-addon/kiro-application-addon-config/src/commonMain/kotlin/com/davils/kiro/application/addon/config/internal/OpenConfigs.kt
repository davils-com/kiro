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
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.Config
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update

internal class OpenConfigs(override val profiles: List<String>) : Configs {
    private val opened: MutableStateFlow<Map<String, Result<Config<*>>>> = MutableStateFlow(emptyMap())

    val all: List<Config<*>> get() = opened.value.values.mapNotNull { result -> result.getOrNull() }

    val hasFailed: Boolean get() = opened.value.values.any { result -> result.isFailure }

    fun put(id: String, result: Result<Config<*>>) {
        opened.update { current -> current + (id to result) }
    }

    fun remove(id: String): Config<*>? {
        val found = opened.value[id]
        opened.update { current -> current - id }
        return found?.getOrNull()
    }

    fun openOf(id: String): Config<*>? = opened.value[id]?.getOrNull()

    fun isFailing(resource: String): Boolean {
        val failing = all.filter { config -> config.isDegraded }
        val ids = failing.map { config -> config.definition.id }
        return ids.any { id -> resource.startsWith("$id.") || resource.startsWith("$id/") }
    }

    override fun <T> find(definition: ConfigDefinition<T>): Config<T>? {
        val config = opened.value[definition.id]?.getOrNull() ?: return null
        return typed(config, definition)
    }

    override suspend fun <T> await(definition: ConfigDefinition<T>): Config<T> {
        val result = opened.mapNotNull { current -> current[definition.id] }.first()
        val config = typed(result.getOrThrow(), definition)
        return checkNotNull(config) { "The configuration ${definition.id} is open with another definition" }
    }

    override fun toString(): String = "Configs(open=${all.size}, profiles=$profiles)"

    @Suppress("UNCHECKED_CAST")
    private fun <T> typed(config: Config<*>, definition: ConfigDefinition<T>): Config<T>? =
        (config as Config<T>).takeIf { config.definition === definition }
}
