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

package com.davils.kiro.application.addon.config.text

import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.store.ConfigStore
import com.davils.konfig.store.Opening
import com.davils.konfig.store.StoreLimits
import com.davils.konfig.store.configStore
import com.davils.konfig.store.storage.ConfigStorage
import com.davils.konfig.store.storage.Resource
import com.davils.konfig.store.storage.ResourceArea
import com.davils.konfig.store.storage.ResourceRead
import com.davils.konfig.store.storage.memoryStorage
import kotlinx.coroutines.coroutineScope

private const val NAME: String = "text"

private val RESOURCE: Resource = Resource(ResourceArea.Config, "$NAME.yaml")

/**
 * Returns the text a value is kept in, with its version, such as for a file somebody passes on. The text holds what
 * differs from the defaults, as the texts of the application do.
 *
 * @param T the type of the model.
 * @param value the value.
 * @return the text, or `null` when the value is not valid.
 * @since 1.0.0
 */
public suspend fun <T> ConfigDefinition<T>.textOf(value: T): String? {
    val definition = this
    val storage = memoryStorage()
    reading(storage) { store ->
        val items = store.collection(definition = definition, directory = "")
        val _ = items.put(NAME, value)
    }
    val read = storage.read(resource = RESOURCE, maxSize = StoreLimits.MAX_RESOURCE_SIZE)
    return (read as? ResourceRead.Present)?.text
}

/**
 * Reads a text somebody passed on, and migrates it when an earlier version of the application wrote it.
 *
 * @param T the type of the model.
 * @param text the text.
 * @return the value, or why there is none.
 * @since 1.0.0
 */
public suspend fun <T> ConfigDefinition<T>.valueOf(text: String): ConfigTextReading<T> {
    val definition = this
    val storage = memoryStorage()
    val _ = storage.write(resource = RESOURCE, text = text, ifUnchanged = null, isPrivate = false)
    return reading(storage) { store ->
        when (val opening = store.open(definition) { scope(ConfigScope.User, RESOURCE.name) }) {
            is Opening.Opened -> ConfigTextReading.Read(opening.config.value.value)
            is Opening.TooNew -> ConfigTextReading.Newer
            is Opening.Invalid, is Opening.Corrupt, is Opening.Unavailable -> ConfigTextReading.Invalid
        }
    }
}

private suspend fun <R> reading(kept: ConfigStorage, read: suspend (ConfigStore) -> R): R = coroutineScope {
    val store = configStore(this) {
        storage = kept
        isWatching = false
    }
    val result = read(store)
    store.close()
    result
}
