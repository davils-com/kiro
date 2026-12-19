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

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.locale.TextDirection

private const val FIRST_STRONG_ISOLATE: String = "\u2068"

private const val END_OF_ISOLATE: String = "\u2069"

private val RIGHT_TO_LEFT: List<CharRange> = listOf(
    '\u0590'..'\u08FF',
    '\uFB1D'..'\uFDFF',
    '\uFE70'..'\uFEFC',
    '\uD802'..'\uD803',
    '\uD83A'..'\uD83B',
)

private val CONTROLS: Set<Char> =
    ('\u202A'..'\u202E').toSet() + ('\u2066'..'\u2069').toSet() + setOf('\u200E', '\u200F', '\u061C')

internal class Isolation(private val direction: TextDirection) {
    fun isolated(value: String): String {
        val isForeign = when (direction) {
            TextDirection.LeftToRight -> value.any(::mayTurn)
            TextDirection.RightToLeft -> value.isNotEmpty()
        }
        if (!isForeign) return value
        return FIRST_STRONG_ISOLATE + balanced(value) + END_OF_ISOLATE
    }

    private fun mayTurn(character: Char): Boolean =
        character in CONTROLS || RIGHT_TO_LEFT.any { range -> character in range }

    private fun balanced(value: String): String = value.filterNot { character -> character in CONTROLS }
}
