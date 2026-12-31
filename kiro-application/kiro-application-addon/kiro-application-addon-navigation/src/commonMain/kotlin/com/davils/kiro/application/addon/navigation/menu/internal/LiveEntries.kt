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

package com.davils.kiro.application.addon.navigation.menu.internal

import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.flow.MutableStateFlow

internal class LiveEntries<T>(
    val items: LiveValue<List<T>>,
    private val limit: Int,
    private val describe: (T) -> List<MenuEntry>,
) {
    private val known: MutableStateFlow<Map<T, List<MenuEntry>>> = MutableStateFlow(emptyMap())

    fun current(onFailure: (Throwable) -> Unit): List<MenuEntry> {
        val elements = items.current()
        val shown = elements.distinct().take(limit)
        val before = known.value
        val described = shown.associateWith { item ->
            before[item] ?: describedOf(item = item, onFailure = onFailure)
        }
        known.value = described
        return described.values.flatten()
    }

    override fun toString(): String = "LiveEntries(limit=$limit)"

    private fun describedOf(item: T, onFailure: (Throwable) -> Unit): List<MenuEntry> {
        val described = isolated { describe(item) }
        described.onFailure(onFailure)
        return described.getOrDefault(emptyList())
    }
}
