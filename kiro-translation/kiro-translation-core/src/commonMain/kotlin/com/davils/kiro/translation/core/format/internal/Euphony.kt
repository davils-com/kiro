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

private const val SPANISH: String = "es"

private const val HEBREW: String = "he"

private const val HEBREW_AND: String = " \u05D5{1}"

private const val HEBREW_AND_DASH: String = " \u05D5-{1}"

private val HEBREW_LETTERS: CharRange = '\u05D0'..'\u05EA'

private val DIRECTIONS: Set<Char> =
    ('\u202A'..'\u202E').toSet() + ('\u2066'..'\u2069').toSet() + setOf('\u200E', '\u200F', '\u061C')

internal object Euphony {
    private val adaptations: Map<String, (pattern: String, next: String) -> String> =
        mapOf(SPANISH to ::spanish, HEBREW to ::hebrew)

    fun adapted(pattern: String, language: String, next: String): String {
        val word = next.filterNot { character -> character in DIRECTIONS }
        return adaptations[language]?.invoke(pattern, word) ?: pattern
    }

    private fun spanish(pattern: String, next: String): String {
        val word = next.lowercase()
        val isLikeI = word.startsWith('i') || isSpokenLikeI(word)
        val isLikeO = word.startsWith('o') || word.startsWith("ho") || isSpokenLikeO(word)
        val and = pattern.replace(oldValue = " y {1}", newValue = " e {1}").takeIf { isLikeI } ?: pattern
        return and.replace(oldValue = " o {1}", newValue = " u {1}").takeIf { isLikeO } ?: and
    }

    private fun isSpokenLikeI(next: String): Boolean = next.startsWith("hi") && !startsLikeYe(next)

    private fun isSpokenLikeO(next: String): Boolean = next.startsWith('8') || next.substringBefore(' ') == "11"

    private fun startsLikeYe(next: String): Boolean = next.startsWith("hia") || next.startsWith("hie")

    private fun hebrew(pattern: String, next: String): String {
        val isForeign = next.firstOrNull()?.let { letter -> letter !in HEBREW_LETTERS } ?: false
        return pattern.replace(oldValue = HEBREW_AND, newValue = HEBREW_AND_DASH).takeIf { isForeign } ?: pattern
    }
}
