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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowStore
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class GeometryKeeper(
    private val memory: WindowMemory,
    private val timeout: Duration,
    private val observer: WindowObserver,
) {
    private val used: MutableStateFlow<WindowStore?> = MutableStateFlow(null)
    private val reported: MutableStateFlow<WindowGeometry?> = MutableStateFlow(null)
    private val saved: MutableStateFlow<WindowGeometry?> = MutableStateFlow(null)
    private val saving: Mutex = Mutex()
    private val patience: Patience = Patience()

    suspend fun load(store: WindowStore): WindowGeometry? {
        val loaded = patience.wait(timeout) { store.load() }
        if (loaded?.isSuccess != true) {
            observer.storeFailed(operation = LOAD, cause = loaded?.exceptionOrNull())
            return null
        }
        used.value = store
        return loaded.getOrNull()
    }

    fun start(scope: CoroutineScope) {
        val _ = scope.launch {
            reported.collectLatest { _ ->
                delay(QUIET)
                save()
            }
        }
    }

    fun report(geometry: WindowGeometry) {
        val _ = saved.compareAndSet(expect = null, update = geometry)
        reported.value = geometry
    }

    suspend fun finish() {
        save()
        used.value = null
    }

    override fun toString(): String = "GeometryKeeper(isKept=${used.value != null})"

    private suspend fun save() {
        val store = used.value ?: return
        saving.withLock {
            val geometry = reported.value?.takeUnless(::isSaved) ?: return
            val kept = patience.wait(timeout) { store.save(geometry) }
            if (kept?.isSuccess == true) saved.value = geometry
            if (kept?.isSuccess != true) observer.storeFailed(operation = SAVE, cause = kept?.exceptionOrNull())
        }
    }

    private fun isSaved(geometry: WindowGeometry): Boolean {
        val before = saved.value ?: return false
        val isPlaceKept = memory != WindowMemory.Size
        val compared = before.takeIf { isPlaceKept } ?: before.copy(x = geometry.x, y = geometry.y)
        return compared == geometry
    }

    private companion object {
        const val LOAD: String = "window-load"
        const val SAVE: String = "window-save"
        val QUIET: Duration = 500.milliseconds
    }
}
