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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.internal.KeyNames
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.keymap.KeymapImpl
import com.davils.kiro.ui.core.focus.HostKey
import com.davils.kiro.ui.core.focus.HostKeys
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

internal class PreemptiveKeys(private val dispatcher: KeyDispatcher, private val level: ShortcutLevel) : HostKeys {
    private val keymap: KeymapImpl = dispatcher.keymap

    override val keys: Flow<Set<HostKey>> =
        combine(keymap.revision, keymap.paused) { _, isPaused -> keysNow(isPaused) }.distinctUntilChanged()

    override fun press(key: HostKey): Boolean {
        val name = KeyNames.nameOf(key.key) ?: return false
        return dispatcher.press(stroke = Stroke(key = name, modifiers = heldOf(key)), level = level.layerPath.last())
    }

    override fun toString(): String = "PreemptiveKeys(${level.context?.id.orEmpty()})"

    private fun keysNow(isPaused: Boolean): Set<HostKey> {
        if (isPaused) return emptySet()
        val resolved = keymap.resolved
        val actions = resolved.actions.filter { action -> action.isPreemptive && action.context == null }
        val sequences = actions.flatMap { action -> resolved.bindingsOf(action.id) }
        val strokes = sequences.mapNotNull { sequence -> Stroke.of(sequence, keymap.platform).singleOrNull() }
        return strokes.flatMapTo(mutableSetOf(), ::keysOf)
    }

    private fun keysOf(stroke: Stroke): List<HostKey> = KeyNames.keysOf(stroke.key).map { key ->
        HostKey(
            key = key,
            isControlHeld = KeyModifier.Control in stroke.modifiers,
            isAltHeld = KeyModifier.Alt in stroke.modifiers,
            isShiftHeld = KeyModifier.Shift in stroke.modifiers,
            isMetaHeld = KeyModifier.Meta in stroke.modifiers,
        )
    }

    private fun heldOf(key: HostKey): Set<KeyModifier> = setOfNotNull(
        KeyModifier.Control.takeIf { key.isControlHeld },
        KeyModifier.Alt.takeIf { key.isAltHeld },
        KeyModifier.Shift.takeIf { key.isShiftHeld },
        KeyModifier.Meta.takeIf { key.isMetaHeld },
    )
}
