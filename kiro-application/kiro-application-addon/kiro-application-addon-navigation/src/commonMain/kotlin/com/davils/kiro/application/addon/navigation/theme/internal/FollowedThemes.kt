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

import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.theme.ThemeCatalog
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class FollowedThemes(private val shelf: ThemeShelf, private val appearance: AppearanceState) : ThemeCatalog {
    private val current: MutableStateFlow<List<ThemeEntry>> = MutableStateFlow(read())

    override val all: StateFlow<List<ThemeEntry>> = current.asStateFlow()

    override fun find(id: String): ThemeEntry? = current.value.firstOrNull { entry -> entry.id == id }

    override fun freeId(name: String): String {
        val store = shelf.store
        val taken = (current.value + store.all.value).map(ThemeEntry::id) + store.refused
        return ThemeIds.free(name = name, taken = taken.toSet())
    }

    override suspend fun put(id: String, scheme: ColorScheme): Boolean {
        if (!isFree(id) || !appearance.value.value.areOwnThemesAllowed) return false
        val isKept = shelf.store.put(id = id, scheme = scheme)
        current.update { _ -> read() }
        return isKept
    }

    override suspend fun remove(id: String): Boolean {
        if (!isFree(id)) return false
        val isGone = shelf.store.remove(id)
        current.update { _ -> read() }
        return isGone
    }

    suspend fun follow() {
        shelf.changes(appearance.value).collect { _ -> current.update { _ -> read() } }
    }

    override fun toString(): String = "ThemeCatalog(themes=${current.value.size})"

    private fun isFree(id: String): Boolean = ThemeIds.isOwn(id) && find(id)?.isOwn != false

    private fun read(): List<ThemeEntry> = shelf.read(appearance.value.value)
}
