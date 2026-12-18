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

package com.davils.kiro.application.addon.navigation.input.internal

import androidx.compose.ui.input.key.Key

private val letters: List<Key> = listOf(
    Key.A, Key.B, Key.C, Key.D, Key.E, Key.F, Key.G, Key.H, Key.I, Key.J, Key.K, Key.L, Key.M,
    Key.N, Key.O, Key.P, Key.Q, Key.R, Key.S, Key.T, Key.U, Key.V, Key.W, Key.X, Key.Y, Key.Z,
)

private val digits: List<Key> = listOf(
    Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine,
)

private val functions: List<Key> = listOf(
    Key.F1, Key.F2, Key.F3, Key.F4, Key.F5, Key.F6, Key.F7, Key.F8, Key.F9, Key.F10, Key.F11, Key.F12,
)

private val named: Map<String, Key> = mapOf(
    "Enter" to Key.Enter,
    "Escape" to Key.Escape,
    "Tab" to Key.Tab,
    "Space" to Key.Spacebar,
    "Backspace" to Key.Backspace,
    "Delete" to Key.Delete,
    "Insert" to Key.Insert,
    "Home" to Key.MoveHome,
    "End" to Key.MoveEnd,
    "PageUp" to Key.PageUp,
    "PageDown" to Key.PageDown,
    "Up" to Key.DirectionUp,
    "Down" to Key.DirectionDown,
    "Left" to Key.DirectionLeft,
    "Right" to Key.DirectionRight,
    "Comma" to Key.Comma,
    "Period" to Key.Period,
    "Slash" to Key.Slash,
    "Minus" to Key.Minus,
    "Plus" to Key.Plus,
)

private const val FIRST_EXTENDED: Int = 13

private val keys: Map<String, Key> = buildMap {
    putAll(namesOf(first = 'A', keys = letters))
    putAll(namesOf(first = '0', keys = digits))
    functions.forEachIndexed { index, key -> put("F${index + 1}", key) }
    extendedFunctionKeys().forEachIndexed { index, key -> put("F${index + FIRST_EXTENDED}", key) }
    putAll(named)
}

private fun namesOf(first: Char, keys: List<Key>): Map<String, Key> {
    val names = keys.indices.map { index -> (first + index).toString() }
    return names.zip(keys).toMap()
}

internal fun keyOf(name: String): Key? = keys[name]
