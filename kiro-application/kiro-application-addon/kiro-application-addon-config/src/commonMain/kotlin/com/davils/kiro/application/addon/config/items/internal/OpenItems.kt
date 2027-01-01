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

import com.davils.kiro.application.addon.config.items.ConfigItemOrigin
import com.davils.kiro.application.addon.config.items.ConfigItems
import com.davils.kiro.application.addon.config.items.ConfigItemsDeclaration
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.ConfigCollection
import com.davils.konfig.store.ConfigStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class OpenItems(private val shelves: Map<ConfigItemOrigin, Shelf>) {
    private val opened: MutableStateFlow<Map<String, LiveItems<*>>> = MutableStateFlow(emptyMap())

    val all: List<LiveItems<*>> get() = opened.value.values.toList()

    fun of(id: String): LiveItems<*>? = opened.value[id]

    @Suppress("UNCHECKED_CAST")
    fun <T> find(definition: ConfigDefinition<T>): ConfigItems<T>? {
        val items = opened.value[definition.id] as LiveItems<T>?
        return items?.takeIf { found -> found.definition === definition }
    }

    suspend fun <T> open(declaration: ConfigItemsDeclaration<T>) {
        val items = LiveItems(
            definition = declaration.declaration.definition,
            directory = declaration.directory,
            kept = shelves.mapValues { [_, shelf] ->
                KeptItems(collection = shelf.store.collectionOf(declaration), texts = shelf.texts)
            },
        )
        opened.update { current -> current + (items.definition.id to items) }
    }

    suspend fun close() {
        shelves.values.forEach { shelf -> shelf.store.close() }
    }

    private suspend fun <T> ConfigStore.collectionOf(declaration: ConfigItemsDeclaration<T>): ConfigCollection<T> =
        collection(
            definition = declaration.declaration.definition,
            directory = declaration.directory,
            defaults = declaration.declaration.defaults,
        ) {
            onNewer = declaration.declaration.onNewer
        }
}
