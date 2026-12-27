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

package com.davils.kiro.ui.ai.picker

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.ai.conversation.isComposing
import com.davils.kiro.ui.components.primitive.interaction.isChord

private val confirmKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter)

private val steps: Map<Key, Int> = mapOf(Key.DirectionDown to 1, Key.DirectionUp to -1)

internal class PickerKeys(
    private val state: PickerState,
    private val entries: () -> List<PickerEntry>,
    private val onChoose: (String) -> Unit,
) {
    fun handle(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || event.isChord || isComposing(event)) return false
        return steps[event.key]?.let { step -> move(delta = step) } ?: (event.key in confirmKeys && choose())
    }

    private fun move(delta: Int): Boolean {
        state.move(delta = delta, size = entries().size)
        return true
    }

    private fun choose(): Boolean {
        val entry = entries().getOrNull(state.highlighted) ?: return false
        onChoose(entry.key)
        return true
    }
}
