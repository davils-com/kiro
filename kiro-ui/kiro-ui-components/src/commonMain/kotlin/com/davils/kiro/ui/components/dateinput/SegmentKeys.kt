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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint

private val digitRow: List<Key> = listOf(
    Key.Zero,
    Key.One,
    Key.Two,
    Key.Three,
    Key.Four,
    Key.Five,
    Key.Six,
    Key.Seven,
    Key.Eight,
    Key.Nine,
)

private val digitPad: List<Key> = listOf(
    Key.NumPad0,
    Key.NumPad1,
    Key.NumPad2,
    Key.NumPad3,
    Key.NumPad4,
    Key.NumPad5,
    Key.NumPad6,
    Key.NumPad7,
    Key.NumPad8,
    Key.NumPad9,
)

private val digitKeys: Map<Key, Int> = digitsOf(digitRow) + digitsOf(digitPad)

private fun digitsOf(keys: List<Key>): Map<Key, Int> = keys.mapIndexed { digit, key -> key to digit }.toMap()

internal class SegmentKeys(
    private val segment: DateSegment,
    private val entry: DateEntry,
    private val focus: SegmentFocus,
    isReversed: Boolean,
) {
    private val forward: Key = Key.DirectionLeft.takeIf { isReversed } ?: Key.DirectionRight
    private val backward: Key = Key.DirectionRight.takeIf { isReversed } ?: Key.DirectionLeft

    private val actions: Map<Key, () -> Unit> = mapOf(
        Key.DirectionUp to { entry.step(segment = segment, count = 1) },
        Key.DirectionDown to { entry.step(segment = segment, count = -1) },
        forward to { move(count = 1) },
        backward to { move(count = -1) },
        Key.Backspace to ::erase,
        Key.Delete to ::erase,
    )

    fun handle(event: KeyEvent): Boolean {
        val action = actionOf(event).takeIf { event.type == KeyEventType.KeyDown }
        action?.invoke()
        return action != null
    }

    private fun actionOf(event: KeyEvent): (() -> Unit)? {
        val digit = digitKeys[event.key] ?: event.utf16CodePoint.toChar().digitToIntOrNull()
        return digit?.let { number -> { type(number) } } ?: actions[event.key]
    }

    private fun type(digit: Int) {
        if (entry.type(segment = segment, digit = digit)) move(count = 1)
    }

    private fun erase() {
        if (!entry.clear(segment)) move(count = -1)
    }

    private fun move(count: Int) {
        val _ = focus.move(from = segment, count = count)
    }
}
