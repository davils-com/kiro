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

package com.davils.kiro.ui.components.primitive.item

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

internal class ItemStates<V : Any>(private val create: () -> V) {
    private val held = mutableMapOf<ItemKey, V>()

    fun of(keys: List<ItemKey>): List<V> {
        held.keys.retainAll(keys.toSet())
        return keys.map { key -> held.getOrPut(key = key, defaultValue = create) }
    }
}

@Composable
internal fun <V : Any> rememberPerItem(keys: List<ItemKey>, create: () -> V): List<V> {
    val states = remember { ItemStates(create) }
    return remember(states, keys) { states.of(keys) }
}
