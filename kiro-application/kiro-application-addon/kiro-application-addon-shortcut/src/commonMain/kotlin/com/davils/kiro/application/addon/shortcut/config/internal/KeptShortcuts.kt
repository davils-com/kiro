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

package com.davils.kiro.application.addon.shortcut.config.internal

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kiro.application.addon.config.follow
import com.davils.kiro.application.addon.shortcut.config.ShortcutSettings
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutStore
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigResult
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val BINDINGS: String = "bindings"

internal class KeptShortcuts : ShortcutStore {
    private val current: MutableStateFlow<ShortcutOverrides> = MutableStateFlow(ShortcutOverrides())
    private val kept: MutableStateFlow<Config<ShortcutSettings>?> = MutableStateFlow(null)

    override val overrides: StateFlow<ShortcutOverrides> = current.asStateFlow()

    fun keep(config: Config<ShortcutSettings>, scope: CoroutineScope) {
        val opened = overridesOf(config = config, settings = config.value.value)
        val broken = opened.enforced.filterNot { action -> isReadable(opened.bindings[action].orEmpty()) }
        check(broken.isEmpty()) { "The policy binds ${broken.size} shortcuts to keys that cannot be read" }
        kept.value = config
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            config.follow { _ -> refresh(config) }
        }
    }

    override suspend fun change(action: String, bindings: List<String>?): Boolean {
        val config = kept.value ?: return false
        val result = config.update { settings ->
            val others = settings.bindings - action
            val changed = bindings?.let { texts -> others + (action to texts) } ?: others
            ShortcutSettings(bindings = changed, sequenceTimeoutMillis = settings.sequenceTimeoutMillis)
        }
        val isKept = result is ConfigResult.Applied || result == ConfigResult.Unchanged
        if (isKept) refresh(config)
        return isKept
    }

    override fun toString(): String = "KeptShortcuts(${current.value})"

    private fun refresh(config: Config<ShortcutSettings>) {
        current.update { _ -> overridesOf(config = config, settings = config.value.value) }
    }

    private fun overridesOf(config: Config<ShortcutSettings>, settings: ShortcutSettings): ShortcutOverrides {
        val enforced = settings.bindings.keys.filter { action -> config.isEnforced(JsonPointer.of(BINDINGS, action)) }
        return ShortcutOverrides(
            bindings = settings.bindings,
            enforced = enforced.toSet(),
            sequenceTimeout = settings.sequenceTimeoutMillis.milliseconds,
        )
    }

    private fun isReadable(texts: List<String>): Boolean = texts.all { text -> KeySequence.parse(text) != null }
}
