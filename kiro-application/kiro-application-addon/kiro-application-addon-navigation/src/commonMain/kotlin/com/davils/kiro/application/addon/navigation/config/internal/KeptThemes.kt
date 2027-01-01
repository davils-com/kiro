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

package com.davils.kiro.application.addon.navigation.config.internal

import com.davils.kiro.application.addon.config.items.ConfigItem
import com.davils.kiro.application.addon.config.items.ConfigItemOrigin
import com.davils.kiro.application.addon.config.items.ConfigItems
import com.davils.kiro.application.addon.navigation.config.ThemeSettings
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.addon.navigation.theme.ThemeStore
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.konfig.store.ConfigResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class KeptThemes : ThemeStore {
    private val current: MutableStateFlow<List<ThemeEntry>> = MutableStateFlow(emptyList())
    private val kept: MutableStateFlow<ConfigItems<ThemeSettings>?> = MutableStateFlow(null)

    override val all: StateFlow<List<ThemeEntry>> = current.asStateFlow()

    fun keep(items: ConfigItems<ThemeSettings>, scope: CoroutineScope) {
        kept.value = items
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { items.all.collect { _ -> renew(items) } }
    }

    override suspend fun put(id: String, scheme: ColorScheme): Boolean =
        changed { items -> items.put(name = id, value = ThemeSettings.of(scheme)) }

    override suspend fun remove(id: String): Boolean = changed { items -> items.remove(id) }

    override fun toString(): String = "ThemeStore(themes=${current.value.size})"

    private suspend fun changed(change: suspend (ConfigItems<ThemeSettings>) -> ConfigResult): Boolean {
        val items = kept.value ?: return false
        val result = change(items)
        renew(items)
        return result is ConfigResult.Applied || result == ConfigResult.Unchanged
    }

    private fun renew(items: ConfigItems<ThemeSettings>) {
        current.update { _ -> items.all.value.map(::entryOf) }
    }

    private fun entryOf(item: ConfigItem<ThemeSettings>): ThemeEntry = ThemeEntry(
        id = item.name,
        scheme = item.value.scheme(fallback = item.name),
        origin = when (item.origin) {
            ConfigItemOrigin.System -> ThemeOrigin.System
            ConfigItemOrigin.User -> ThemeOrigin.User
            ConfigItemOrigin.Policy -> ThemeOrigin.Policy
        },
    )
}
