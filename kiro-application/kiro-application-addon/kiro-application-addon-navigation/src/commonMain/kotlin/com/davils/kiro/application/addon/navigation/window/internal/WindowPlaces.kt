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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class WindowPlaces(private val environment: WindowEnvironment) {
    private val places: MutableStateFlow<Map<String, WindowGeometry>> = MutableStateFlow(emptyMap())

    fun record(kind: String, geometry: WindowGeometry) {
        places.update { found -> bounded(found - kind + (kind to geometry)) }
    }

    fun placeOf(kind: WindowKind<*>, open: List<WindowHandleImpl>): WindowGeometry? {
        val isFree = kind.memory == WindowMemory.Size || open.none { window -> window.kind === kind }
        return places.value[kind.id].takeIf { isFree && environment.isKept(kind) }
    }

    fun kept(kinds: List<WindowKind<*>>): Map<String, WindowGeometry> {
        val forgotten = kinds.filterNot(environment::isKept)
        return places.value - forgotten.map { kind -> kind.id }.toSet()
    }

    override fun toString(): String = "WindowPlaces(${places.value.size})"

    private fun bounded(found: Map<String, WindowGeometry>): Map<String, WindowGeometry> {
        val surplus = found.keys.take((found.size - Limits.MAX_PLACES).coerceAtLeast(0))
        return found - surplus.toSet()
    }
}
