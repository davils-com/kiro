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

package com.davils.kiro.application.addon.navigation.theme.internal

import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.addon.navigation.theme.ThemeStore
import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class VolatileThemes : ThemeStore {
    private val current: MutableStateFlow<List<ThemeEntry>> = MutableStateFlow(emptyList())

    override val all: StateFlow<List<ThemeEntry>> = current.asStateFlow()

    override suspend fun put(id: String, scheme: ColorScheme): Boolean {
        val entry = ThemeEntry(id = id, scheme = scheme, origin = ThemeOrigin.User)
        current.update { known -> known.filter { other -> other.id != id } + entry }
        return true
    }

    override suspend fun remove(id: String): Boolean {
        current.update { known -> known.filter { other -> other.id != id } }
        return true
    }

    override fun toString(): String = "ThemeStore(themes=${current.value.size})"
}
