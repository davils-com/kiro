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

package com.davils.kiro.ui.components.resizable.junction

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.primitive.interaction.isChord

private val directions: Map<Key, Offset> = mapOf(
    Key.DirectionRight to Offset(x = 1f, y = 0f),
    Key.DirectionLeft to Offset(x = -1f, y = 0f),
    Key.DirectionDown to Offset(x = 0f, y = 1f),
    Key.DirectionUp to Offset(x = 0f, y = -1f),
)
private val toggleKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.Spacebar)

@Stable
internal class JunctionKeys(private val mover: JunctionMover) {
    private var pressed: Key? = null

    fun handle(event: KeyEvent, junction: Junction): Boolean {
        if (event.isChord) return false
        return toggle(event = event, junction = junction) || nudge(event = event, junction = junction)
    }

    fun clear() {
        pressed = null
    }

    private fun nudge(event: KeyEvent, junction: Junction): Boolean {
        val direction = directions[event.key]?.takeIf { event.type == KeyEventType.KeyDown } ?: return false
        mover.nudge(junction = junction, direction = direction)
        return true
    }

    private fun toggle(event: KeyEvent, junction: Junction): Boolean {
        if (event.type == KeyEventType.KeyDown && event.key in toggleKeys) {
            pressed = event.key
            return true
        }
        val isReleased = event.type == KeyEventType.KeyUp && pressed == event.key
        if (isReleased) {
            clear()
            mover.toggle(junction)
        }
        return isReleased
    }
}
