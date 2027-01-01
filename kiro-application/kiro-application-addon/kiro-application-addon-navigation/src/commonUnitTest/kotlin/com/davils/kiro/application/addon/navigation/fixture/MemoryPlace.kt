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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class MemoryPlace(kept: WindowGeometry? = null) : WindowStore {
    val saves: MutableStateFlow<List<WindowGeometry>> = MutableStateFlow(emptyList())
    val failure: MutableStateFlow<Throwable?> = MutableStateFlow(null)
    private val current: MutableStateFlow<WindowGeometry?> = MutableStateFlow(kept)

    override suspend fun load(): WindowGeometry? {
        failure.value?.let { cause -> throw cause }
        return current.value
    }

    override suspend fun save(geometry: WindowGeometry) {
        failure.value?.let { cause -> throw cause }
        current.value = geometry
        saves.update { found -> found + geometry }
    }
}
