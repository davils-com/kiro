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

package com.davils.kiro.application.addon.navigation.outlet.internal

import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

internal class ParkedGuards {
    private val handles: MutableStateFlow<List<DisposableHandle>> = MutableStateFlow(emptyList())

    fun park(handle: DisposableHandle) {
        handles.update { found -> found + handle }
    }

    fun take(): List<DisposableHandle> = handles.getAndUpdate { emptyList() }

    suspend fun release() {
        handles.collect { take().forEach(DisposableHandle::dispose) }
    }

    override fun toString(): String = "ParkedGuards(${handles.value.size})"
}
