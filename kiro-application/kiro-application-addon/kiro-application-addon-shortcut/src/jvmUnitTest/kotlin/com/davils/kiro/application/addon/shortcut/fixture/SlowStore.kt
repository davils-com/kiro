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

package com.davils.kiro.application.addon.shortcut.fixture

import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class SlowStore : ShortcutStore {
    private val held: MutableStateFlow<ShortcutOverrides> = MutableStateFlow(ShortcutOverrides())
    private val slow: SlowFlow = SlowFlow(held)

    override val overrides: StateFlow<ShortcutOverrides> = slow

    override suspend fun change(action: String, bindings: List<String>?): Boolean {
        slow.read.await()
        held.value = ShortcutOverrides(bindings = mapOf(action to bindings.orEmpty()))
        return true
    }

    suspend fun deliver() {
        slow.released.complete(Unit)
        slow.delivered.await()
    }

    @OptIn(ExperimentalForInheritanceCoroutinesApi::class)
    private class SlowFlow(private val held: StateFlow<ShortcutOverrides>) : StateFlow<ShortcutOverrides> by held {
        val read: CompletableDeferred<Unit> = CompletableDeferred()
        val released: CompletableDeferred<Unit> = CompletableDeferred()
        val delivered: CompletableDeferred<Unit> = CompletableDeferred()

        override suspend fun collect(collector: FlowCollector<ShortcutOverrides>): Nothing {
            val early = held.value
            read.complete(Unit)
            released.await()
            collector.emit(early)
            delivered.complete(Unit)
            awaitCancellation()
        }
    }
}
