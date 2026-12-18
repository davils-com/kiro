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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import com.davils.kiro.application.testing.internal.Script
import com.davils.kiro.application.testing.internal.Step
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * A [SnapshotStore] that keeps the snapshot in memory.
 *
 * It counts its loads and saves, and [failNext] makes the next load or save throw, to show how the router copes with
 * a store that fails.
 *
 * Thread-safe.
 *
 * @param text the snapshot the store holds at first, or `null` for none.
 * @since 1.0.0
 */
public class MemorySnapshotStore(text: String? = null) : SnapshotStore {
    private val held: MutableStateFlow<String?> = MutableStateFlow(text)
    private val loadCount: MutableStateFlow<Int> = MutableStateFlow(0)
    private val saveCount: MutableStateFlow<Int> = MutableStateFlow(0)
    private val failures: Script<Unit> = Script(Unit)

    /**
     * The snapshot the store holds, or `null` for none.
     *
     * @since 1.0.0
     */
    public val text: StateFlow<String?> = held.asStateFlow()

    /**
     * How often the snapshot was loaded.
     *
     * @since 1.0.0
     */
    public val loads: StateFlow<Int> = loadCount.asStateFlow()

    /**
     * How often a snapshot was saved.
     *
     * @since 1.0.0
     */
    public val saves: StateFlow<Int> = saveCount.asStateFlow()

    /**
     * Makes the next load or save throw [cause], without counting it.
     *
     * @param cause the failure.
     * @since 1.0.0
     */
    public fun failNext(cause: Throwable) {
        failures.add(Step.Fail(cause))
    }

    override suspend fun load(): String? {
        failures.next()
        loadCount.update { count -> count + 1 }
        return held.value
    }

    override suspend fun save(text: String) {
        failures.next()
        saveCount.update { count -> count + 1 }
        held.value = text
    }

    override fun toString(): String = "MemorySnapshotStore(loads=${loads.value}, saves=${saves.value})"
}
