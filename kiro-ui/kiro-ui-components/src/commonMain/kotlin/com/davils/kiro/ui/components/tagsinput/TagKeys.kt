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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.item.KeyPress

private val changingKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.Backspace, Key.Delete)

internal class TagKeys(private val session: TagSession, isReversed: Boolean) {
    private val forward: Key = Key.DirectionLeft.takeIf { isReversed } ?: Key.DirectionRight
    private val backward: Key = Key.DirectionRight.takeIf { isReversed } ?: Key.DirectionLeft
    private val handlers: Map<Key, () -> Boolean> = mapOf(
        Key.Enter to session::submit,
        Key.NumPadEnter to session::submit,
        Key.Backspace to session::erase,
        Key.Delete to session::delete,
        Key.Escape to session::release,
        forward to { session.step(isForward = true) },
        backward to { session.step(isForward = false) },
    )

    val press = KeyPress()

    fun handle(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyUp) press.release(event.key)
        if (event.type != KeyEventType.KeyDown || event.isChord) return false
        val isRepeated = !press.press(key = event.key, target = null) && event.key in changingKeys
        return (isRepeated && session.text.isEmpty()) || (!isRepeated && handlers[event.key]?.invoke() == true)
    }
}
