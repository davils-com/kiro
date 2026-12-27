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

package com.davils.kiro.application.addon.shortcut.key.internal

import androidx.compose.ui.input.key.Key

internal object KeyNames {
    const val TAB: String = "Tab"

    const val ESCAPE: String = "Escape"

    private const val FIRST_EXTENDED: Int = 13

    private const val LAST_FUNCTION: Int = 24

    private val letters: List<Key> = listOf(
        Key.A, Key.B, Key.C, Key.D, Key.E, Key.F, Key.G, Key.H, Key.I, Key.J, Key.K, Key.L, Key.M,
        Key.N, Key.O, Key.P, Key.Q, Key.R, Key.S, Key.T, Key.U, Key.V, Key.W, Key.X, Key.Y, Key.Z,
    )

    private val digits: List<Key> = listOf(
        Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine,
    )

    private val pad: List<Key> = listOf(
        Key.NumPad0, Key.NumPad1, Key.NumPad2, Key.NumPad3, Key.NumPad4,
        Key.NumPad5, Key.NumPad6, Key.NumPad7, Key.NumPad8, Key.NumPad9,
    )

    private val functions: List<Key> = listOf(
        Key.F1, Key.F2, Key.F3, Key.F4, Key.F5, Key.F6, Key.F7, Key.F8, Key.F9, Key.F10, Key.F11, Key.F12,
    )

    private val commands: Map<String, List<Key>> = mapOf(
        "Enter" to listOf(Key.Enter, Key.NumPadEnter),
        ESCAPE to listOf(Key.Escape),
        TAB to listOf(Key.Tab),
        "Backspace" to listOf(Key.Backspace),
        "Delete" to listOf(Key.Delete),
        "Insert" to listOf(Key.Insert),
        "Home" to listOf(Key.MoveHome),
        "End" to listOf(Key.MoveEnd),
        "PageUp" to listOf(Key.PageUp),
        "PageDown" to listOf(Key.PageDown),
        "Up" to listOf(Key.DirectionUp),
        "Down" to listOf(Key.DirectionDown),
        "Left" to listOf(Key.DirectionLeft),
        "Right" to listOf(Key.DirectionRight),
    )

    private val signs: Map<String, List<Key>> = mapOf(
        "Space" to listOf(Key.Spacebar),
        "Comma" to listOf(Key.Comma),
        "Period" to listOf(Key.Period),
        "Slash" to listOf(Key.Slash, Key.NumPadDivide),
        "Minus" to listOf(Key.Minus, Key.NumPadSubtract),
        "Plus" to listOf(Key.Plus, Key.NumPadAdd),
        "Equals" to listOf(Key.Equals, Key.NumPadEquals),
        "Semicolon" to listOf(Key.Semicolon),
        "Apostrophe" to listOf(Key.Apostrophe),
        "Grave" to listOf(Key.Grave),
        "Backslash" to listOf(Key.Backslash),
        "LeftBracket" to listOf(Key.LeftBracket),
        "RightBracket" to listOf(Key.RightBracket),
    )

    private val characters: Map<Char, String> = mapOf(
        ',' to "Comma",
        '.' to "Period",
        '/' to "Slash",
        '-' to "Minus",
        '+' to "Plus",
        '=' to "Equals",
        ';' to "Semicolon",
        '\'' to "Apostrophe",
        '`' to "Grave",
        '\\' to "Backslash",
        '[' to "LeftBracket",
        ']' to "RightBracket",
    )

    private val extended: List<String> = (FIRST_EXTENDED..LAST_FUNCTION).map { number -> "F$number" }

    private val functionNames: List<String> = (1..LAST_FUNCTION).map { number -> "F$number" }

    private val singles: Set<String> = (('A'..'Z') + ('0'..'9')).map(Char::toString).toSet()

    val NAMED: Set<String> = commands.keys + signs.keys + functionNames

    private val names: Set<String> = singles + NAMED

    private val canonical: Map<String, String> = names.associateBy { name -> name.lowercase() }

    private val keys: Map<Key, String> = buildMap {
        letters.forEachIndexed { index, key -> put(key, ('A' + index).toString()) }
        digits.forEachIndexed { index, key -> put(key, index.toString()) }
        pad.forEachIndexed { index, key -> put(key, index.toString()) }
        functions.forEachIndexed { index, key -> put(key, "F${index + 1}") }
        extendedFunctionKeys().forEachIndexed { index, key -> put(key, extended[index]) }
        (commands + signs).forEach { [name, found] -> found.forEach { key -> put(key, name) } }
    }

    fun isKnown(name: String): Boolean = name in names

    fun isPrintable(name: String): Boolean = name in singles || name in signs

    fun isFunction(name: String): Boolean = name in functionNames

    fun isExtended(name: String): Boolean = name in extended

    fun canonicalOf(text: String): String? = canonical[text.lowercase()]

    fun nameOf(key: Key): String? = keys[key]

    fun keysOf(name: String): List<Key> = keys.filterValues { found -> found == name }.keys.toList()

    fun nameOf(character: Char): String? {
        val upper = character.uppercaseChar().toString()
        return upper.takeIf { text -> text in singles } ?: characters[character]
    }
}
