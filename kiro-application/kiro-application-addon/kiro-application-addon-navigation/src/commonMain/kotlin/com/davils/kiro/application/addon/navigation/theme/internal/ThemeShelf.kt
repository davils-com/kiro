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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.theme.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeStore
import com.davils.kiro.application.core.addon.KeptExtension
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

internal class ThemeShelf(stores: Extensions<ThemeStore>, private val given: Extensions<ThemeEntry>) {
    private val kept: KeptExtension<ThemeStore> = KeptExtension(extensions = stores, own = VolatileThemes())

    val store: ThemeStore get() = kept.current

    fun read(appearance: Appearance): List<ThemeEntry> = ThemeLists.merged(
        given = given.values.value.map(Extension<ThemeEntry>::value),
        kept = store.all.value,
        areOwnAllowed = appearance.areOwnThemesAllowed,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    fun changes(appearance: Flow<Appearance>): Flow<List<ThemeEntry>> {
        val stored = kept.values.flatMapLatest { store -> store.all }
        return combine(flow = stored, flow2 = given.values, flow3 = appearance) { _, _, shown -> read(shown) }
    }

    @Composable
    fun shown(appearance: Appearance): List<ThemeEntry> {
        val store by kept.values.collectAsState(initial = kept.current)
        val stored by store.all.collectAsState()
        val contributed by given.values.collectAsState()
        return remember(store, stored, contributed, appearance) { read(appearance) }
    }
}
