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

package com.davils.kiro.application.addon.shortcut.keymap.internal

import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class VolatileStore : ShortcutStore {
    private val current: MutableStateFlow<ShortcutOverrides> = MutableStateFlow(ShortcutOverrides())

    override val overrides: StateFlow<ShortcutOverrides> = current.asStateFlow()

    override suspend fun change(action: String, bindings: List<String>?): Boolean {
        current.update { held -> held.with(action = action, texts = bindings) }
        return true
    }

    override fun toString(): String = "VolatileStore(${current.value})"
}

internal fun ShortcutOverrides.with(action: String, texts: List<String>?): ShortcutOverrides {
    val others = bindings - action
    val changed = texts?.let { found -> others + (action to found) } ?: others
    return ShortcutOverrides(bindings = changed, enforced = enforced, sequenceTimeout = sequenceTimeout)
}
