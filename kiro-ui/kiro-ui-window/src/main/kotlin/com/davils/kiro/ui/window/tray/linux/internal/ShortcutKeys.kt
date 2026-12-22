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

package com.davils.kiro.ui.window.tray.linux.internal

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut

private val letters: List<Key> = listOf(
    Key.A, Key.B, Key.C, Key.D, Key.E, Key.F, Key.G, Key.H, Key.I, Key.J, Key.K, Key.L, Key.M,
    Key.N, Key.O, Key.P, Key.Q, Key.R, Key.S, Key.T, Key.U, Key.V, Key.W, Key.X, Key.Y, Key.Z,
)

private val digits: List<Key> = listOf(
    Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine,
)

private val named: Map<Key, String> = mapOf(
    Key.DirectionLeft to "Left",
    Key.DirectionRight to "Right",
    Key.DirectionUp to "Up",
    Key.DirectionDown to "Down",
    Key.Comma to "comma",
    Key.Period to "period",
)

private val keys: Map<Key, String> = named +
    letters.zip(('a'..'z').map(Char::toString)) +
    digits.zip(('0'..'9').map(Char::toString))

private val modifiers: List<String> = listOf("Control", "Super", "Alt", "Shift")

private const val COMBINATIONS: Int = 16

internal object ShortcutKeys {
    private val known: Map<KeyShortcut, List<String>> by lazy {
        val pairs = keys.flatMap { [key, name] -> List(COMBINATIONS) { mask -> combined(key, name, mask) } }
        pairs.toMap()
    }

    fun of(shortcut: KeyShortcut): List<String>? = known[shortcut]

    private fun combined(key: Key, name: String, mask: Int): Pair<KeyShortcut, List<String>> {
        val pressed = modifiers.filterIndexed { index, _ -> mask shr index and 1 == 1 }
        val shortcut = KeyShortcut(
            key = key,
            ctrl = "Control" in pressed,
            meta = "Super" in pressed,
            alt = "Alt" in pressed,
            shift = "Shift" in pressed,
        )
        return shortcut to pressed + name
    }
}
